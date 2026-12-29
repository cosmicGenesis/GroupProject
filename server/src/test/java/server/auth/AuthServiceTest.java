package server.auth;

import entities.data.supplier.services.DjService;
import entities.data.users.*;
import entities.data.users.Supplier.SupplierStatus;
import entities.utils.communication.payloads.requests.*;
import entities.utils.communication.payloads.responses.UserInfo;
import entities.utils.communication.payloads.responses.UserInfo.UserRole;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import server.db.DBControl;
import server.db.MySqlTestSupport;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AuthServiceTest {
    private static final String PASSWORD = "password1";
    private static final AtomicInteger counter = new AtomicInteger();

    private static Connection jdbc;
    private static DBControl db;
    private static AuthService auth;

    @BeforeClass
    public static void connect() throws Exception {
        jdbc = MySqlTestSupport.connect();
        db = DBControl.getInstance();
        auth = new AuthService(db);
    }

    @AfterClass
    public static void disconnect() throws SQLException {
        if (jdbc != null) {
            jdbc.close();
        }
    }

    //registration
    @Test
    public void registersClient() throws Exception {
        String username = newUsername();
        UserInfo info = auth.register(new RegisterClientRequest("  " + username + " ", PASSWORD, " דנה כהן "));

        assertEquals(UserRole.CLIENT, info.getRole());
        assertEquals(username, info.getUsername());
        assertNull(info.getSupplierStatus());
        assertEquals(1, count("SELECT COUNT(*) FROM users u JOIN clients c ON c.user_id = u.id"
                + " WHERE u.id = ? AND u.username = ? AND u.full_name = ? AND c.balance = 0",
                info.getId(), username, "דנה כהן"));
        // the password itself is never stored
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE id = ? AND password LIKE 'pbkdf2-sha512$%'"
                + " AND password NOT LIKE ?", info.getId(), "%" + PASSWORD + "%"));
    }

    @Test
    public void registersSupplierAsPending() throws Exception {
        UserInfo info = registerSupplier();
        assertEquals(UserRole.SUPPLIER, info.getRole());
        assertEquals(SupplierStatus.PENDING, info.getSupplierStatus());
        assertEquals("details", info.getDetails());
        assertEquals(1, count("SELECT COUNT(*) FROM suppliers WHERE user_id = ? AND supplier_status = 'PENDING'"
                + " AND details = 'details'", info.getId()));
    }

    @Test
    public void rejectsTakenUsernameInAnyCase() throws Exception {
        String username = registerSupplier().getUsername();
        assertFails("Username is already taken",
                () -> auth.register(new RegisterClientRequest(username, PASSWORD, "Other")));
        assertFails("Username is already taken",
                () -> auth.register(new RegisterClientRequest(username.toUpperCase(Locale.ROOT), PASSWORD, "Other")));
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = ?", username));
    }

    @Test
    public void rejectsInvalidRegistration() throws Exception {
        String username = newUsername();
        assertThrows(RequestFailedException.class,
                () -> auth.register(new RegisterClientRequest(username, "short", "Dana")));
        assertThrows(RequestFailedException.class,
                () -> auth.register(new RegisterSupplierRequest(username, PASSWORD, "Dana", " ")));
        assertThrows(RequestFailedException.class, () -> auth.register(null));
        assertEquals(0, count("SELECT COUNT(*) FROM users WHERE username = ?", username));
    }

    @Test
    public void concurrentRegistrationsOfSameUsernameSaveOne() throws Exception {
        String username = newUsername();
        int threads = 4;
        CyclicBarrier barrier = new CyclicBarrier(threads);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                tasks.add(() -> {
                    barrier.await();
                    try {
                        auth.register(new RegisterClientRequest(username, PASSWORD, "Dana"));
                        return "saved";
                    } catch (RequestFailedException e) {
                        return e.getMessage();
                    }
                });
            }
            List<String> results = new ArrayList<>();
            for (Future<String> result : pool.invokeAll(tasks)) {
                results.add(result.get());
            }
            assertEquals(results.toString(), 1, Collections.frequency(results, "saved"));
            assertEquals(results.toString(), threads - 1, Collections.frequency(results, "Username is already taken"));
        } finally {
            pool.shutdown();
        }
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = ?", username));
    }

    //login
    @Test
    public void loginAcceptsOnlyCorrectCredentials() throws Exception {
        UserInfo registered = registerSupplier();
        UserInfo info = auth.login(new LoginRequest(" " + registered.getUsername() + " ", PASSWORD));
        assertEquals(registered.getId(), info.getId());
        assertEquals(SupplierStatus.PENDING, info.getSupplierStatus());

        String error = "Wrong username or password";
        assertFails(error, () -> auth.login(new LoginRequest(registered.getUsername(), "password2")));
        assertFails(error, () -> auth.login(new LoginRequest(registered.getUsername(), null)));
        assertFails(error, () -> auth.login(new LoginRequest("no_such_user", PASSWORD)));
        assertFails(error, () -> auth.login(new LoginRequest(null, null)));
    }

    @Test
    public void loginReturnsRoleOfCompanyEmployees() throws Exception {
        // these accounts are created outside the registration
        User admin = new SystemAdmin(newUsername(), PasswordHasher.hash(PASSWORD), "Admin");
        User rep = new CustomerServiceRep(newUsername(), PasswordHasher.hash(PASSWORD), "Rep");
        assertTrue(db.create(admin));
        assertTrue(db.create(rep));
        assertEquals(UserRole.SYSTEM_ADMIN, auth.login(new LoginRequest(admin.getUsername(), PASSWORD)).getRole());
        assertEquals(UserRole.CUSTOMER_SERVICE_REP, auth.login(new LoginRequest(rep.getUsername(), PASSWORD)).getRole());
    }

    @Test
    public void loginRejectsBlockedUserOnlyAfterCorrectPassword() throws Exception {
        String username = auth.register(new RegisterClientRequest(newUsername(), PASSWORD, "Dana")).getUsername();
        User user = db.findUserByUsername(username);
        user.setStatus(User.UserStatus.BLOCKED);
        assertTrue(db.update(user));

        assertFails("This account is blocked", () -> auth.login(new LoginRequest(username, PASSWORD)));
        // same message as for an account that doesn't exist
        assertFails("Wrong username or password", () -> auth.login(new LoginRequest(username, "password2")));
    }

    @Test
    public void loginAcceptsSupplierWithBlockedSupplierStatus() throws Exception {
        String username = registerSupplier().getUsername();
        Supplier supplier = (Supplier) db.findUserByUsername(username);
        supplier.setSupplierStatus(SupplierStatus.BLOCKED);
        assertTrue(db.update(supplier));

        assertEquals(User.UserStatus.OK, db.findUserByUsername(username).getStatus());
        assertEquals(SupplierStatus.BLOCKED, auth.login(new LoginRequest(username, PASSWORD)).getSupplierStatus());
    }

    //profile
    @Test
    public void updateProfileKeepsStatusAndServices() throws Exception {
        Supplier supplier = new Supplier(newUsername(), PasswordHasher.hash(PASSWORD), "DJ", "old",
                4.5, 70.0, null, null, null, null);
        DjService service = new DjService("DJ", new HashSet<>(), new HashSet<>(), supplier);
        supplier.addService(service);
        supplier.getPriceTable().put(service, 1500.0);
        supplier.setSupplierStatus(SupplierStatus.APPROVED);
        assertTrue(db.create(supplier));
        int id = supplier.getId();

        UserInfo info = auth.updateProfile(id, new UpdateProfileRequest(" New name ", "new details"));
        assertEquals("New name", info.getFullName());
        assertEquals("new details", auth.getProfile(id).getDetails());
        assertEquals(1, count("SELECT COUNT(*) FROM suppliers WHERE user_id = ? AND supplier_status = 'APPROVED'"
                + " AND rating = 4.5 AND balance = 70", id));
        assertEquals(1, count("SELECT COUNT(*) FROM services WHERE supplier_id = ?", id));
        assertEquals(1, count("SELECT COUNT(*) FROM supplier_price_table WHERE supplier_id = ?", id));
        // the password still works
        assertEquals(id, auth.login(new LoginRequest(info.getUsername(), PASSWORD)).getId());
    }

    @Test
    public void updateProfileRejectsClientsAndInvalidInput() throws Exception {
        UserInfo client = auth.register(new RegisterClientRequest(newUsername(), PASSWORD, "Dana"));
        assertFails("Only suppliers have an editable profile",
                () -> auth.updateProfile(client.getId(), new UpdateProfileRequest("Dana", "details")));

        int supplierId = registerSupplier().getId();
        assertThrows(RequestFailedException.class,
                () -> auth.updateProfile(supplierId, new UpdateProfileRequest("", "details")));
        assertEquals("details", auth.getProfile(supplierId).getDetails());

        assertFails("The account no longer exists", () -> auth.getProfile(-1));
    }

    //helper funcs
    private static String newUsername() {
        return "auth_user" + counter.incrementAndGet();
    }

    private static UserInfo registerSupplier() throws RequestFailedException {
        return auth.register(new RegisterSupplierRequest(newUsername(), PASSWORD, "Supplier", "details"));
    }

    private static void assertFails(String message, ThrowingRunnable action) {
        assertEquals(message, assertThrows(RequestFailedException.class, action).getMessage());
    }

    private static int count(String sql, Object... params) throws SQLException {
        return MySqlTestSupport.count(jdbc, sql, params);
    }
}
