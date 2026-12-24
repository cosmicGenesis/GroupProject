package server.db;

import entities.data.events.Event;
import entities.data.events.Order;
import entities.data.supplier.services.DjService;
import entities.data.supplier.services.ServiceType;
import entities.data.supplier.subentities.AvailabilityWindow;
import entities.data.supplier.subentities.Discount;
import entities.data.users.Client;
import entities.data.users.Supplier;
import org.junit.AfterClass;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Integration tests for the write operations of DBControl.
 * They run against the eventplanner_test schema and are skipped if MySQL can't be reached.
 * Results are checked with plain JDBC, independently of Hibernate.
 */
public class DBControlTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2027, 6, 1, 19, 0);
    private static final AtomicInteger counter = new AtomicInteger();

    private static Connection jdbc;
    private static DBControl db;

    @BeforeClass
    public static void connect() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBControlTest.class.getResourceAsStream("/hibernate.properties")) {
            props.load(in);
        }
        String url = props.getProperty("hibernate.connection.url");
        // the tables are dropped on startup, never run on the real schema
        assertTrue("tests must use the test schema", url.contains("/eventplanner_test?"));

        String envUser = System.getenv("EVENTPLANNER_DB_USER");
        String user = envUser != null ? envUser : props.getProperty("hibernate.connection.username");
        try {
            jdbc = DriverManager.getConnection(url, user, System.getenv("EVENTPLANNER_DB_PASSWORD"));
        } catch (SQLException e) {
            System.err.println("DBControlTest skipped, no MySQL connection: " + e.getMessage());
            Assume.assumeNoException(e);
        }
        db = DBControl.getInstance();
    }

    @AfterClass
    public static void disconnect() throws SQLException {
        if (jdbc != null) {
            jdbc.close();
        }
    }

    //create
    @Test
    public void createSavesClientAndSetsId() throws SQLException {
        Client client = newClient();
        assertTrue(db.create(client));
        assertTrue(client.getId() > 0);
        assertEquals(1, count("SELECT COUNT(*) FROM users u JOIN clients c ON c.user_id = u.id"
                + " WHERE u.id = ? AND u.username = ?", client.getId(), client.getUsername()));
    }

    @Test
    public void createSavesSupplierWithChildren() throws SQLException {
        Supplier supplier = savedSupplier();
        int id = supplier.getId();
        assertEquals(1, count("SELECT COUNT(*) FROM services s JOIN dj_services d ON d.service_id = s.id"
                + " WHERE s.supplier_id = ?", id));
        assertEquals(1, count("SELECT COUNT(*) FROM supplier_price_table WHERE supplier_id = ? AND price = 1500", id));
        assertEquals(1, count("SELECT COUNT(*) FROM discounts WHERE supplier_id = ?", id));
        assertEquals(1, count("SELECT COUNT(*) FROM supplier_availability_windows WHERE supplier_id = ?", id));
    }

    @Test
    public void createRejectsDuplicateUsername() throws SQLException {
        Client client = savedClient();
        assertFalse(db.create(new Client(client.getUsername(), "other", "Other", 0)));
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = ?", client.getUsername()));
        // the failure must not affect later operations
        assertTrue(db.create(newClient()));
    }

    @Test
    public void createRejectsAlreadySavedEntry() throws SQLException {
        Client client = savedClient();
        assertFalse(db.create(client));
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = ?", client.getUsername()));
    }

    @Test
    public void failedCreateRollsBackEverything() throws SQLException {
        // the supplier row is inserted first, then the cascaded service fails (name is mandatory)
        Supplier supplier = newSupplier();
        supplier.addService(new DjService(null, new HashSet<>(), new HashSet<>(), supplier));
        assertFalse(db.create(supplier));
        assertEquals(0, count("SELECT COUNT(*) FROM users WHERE username = ?", supplier.getUsername()));
    }

    @Test
    public void invalidEntriesAreRejected() {
        assertFalse(db.create(null));
        assertFalse(db.update(null));
        assertFalse(db.destroy(null));
        assertFalse(db.create("not an entity"));
        assertFalse(db.update("not an entity"));
        assertFalse(db.destroy("not an entity"));
    }

    //update
    @Test
    public void updateSavesChangesOfDeserializedEntry() throws Exception {
        // entries reach the server serialized, through OCSF
        Supplier received = serializedCopy(savedSupplier());
        received.setStatus(Supplier.SupplierStatus.APPROVED);
        assertTrue(db.update(received));
        assertEquals(1, count("SELECT COUNT(*) FROM suppliers WHERE user_id = ? AND status = 'APPROVED'",
                received.getId()));
        assertEquals(1, count("SELECT COUNT(*) FROM services WHERE supplier_id = ?", received.getId()));
    }

    @Test
    public void updateSavesNewChild() throws SQLException {
        Event event = savedEvent();
        event.addOrder(new Order(1000, DATE, 0.1, event, savedSupplier()));
        assertTrue(db.update(event));
        assertEquals(1, count("SELECT COUNT(*) FROM orders WHERE event_id = ?", event.getId()));
    }

    @Test
    public void updateRejectsUnsavedEntry() throws SQLException {
        Client client = newClient();
        assertFalse(db.update(client));
        assertEquals(0, count("SELECT COUNT(*) FROM users WHERE username = ?", client.getUsername()));
    }

    @Test
    public void updateRemovesServiceAndItsPrice() throws SQLException {
        Supplier supplier = savedSupplier();
        ServiceType service = supplier.getServices().iterator().next();
        supplier.getPriceTable().remove(service);
        supplier.removeService(service);
        assertTrue(db.update(supplier));
        assertEquals(0, count("SELECT COUNT(*) FROM services WHERE supplier_id = ?", supplier.getId()));
        assertEquals(0, count("SELECT COUNT(*) FROM supplier_price_table WHERE supplier_id = ?", supplier.getId()));
        assertEquals(1, count("SELECT COUNT(*) FROM suppliers WHERE user_id = ?", supplier.getId()));
    }

    //destroy
    @Test
    public void destroyDeletesEventWithItsOrders() throws SQLException {
        Event event = savedEvent();
        Supplier supplier = savedSupplier();
        assertTrue(db.create(new Order(1000, DATE, 0.1, event, supplier)));

        assertTrue(db.destroy(event));
        assertEquals(0, count("SELECT COUNT(*) FROM events WHERE id = ?", event.getId()));
        assertEquals(0, count("SELECT COUNT(*) FROM orders WHERE event_id = ?", event.getId()));
        assertEquals(1, count("SELECT COUNT(*) FROM clients WHERE user_id = ?", event.getClient().getId()));
        // already deleted
        assertFalse(db.destroy(event));
    }

    @Test
    public void destroyDeletesSupplierWithoutOrders() throws SQLException {
        Supplier supplier = savedSupplier();
        assertTrue(db.destroy(supplier));
        assertEquals(0, count("SELECT COUNT(*) FROM users WHERE id = ?", supplier.getId()));
        assertEquals(0, count("SELECT COUNT(*) FROM services WHERE supplier_id = ?", supplier.getId()));
    }

    @Test
    public void destroyKeepsSupplierWithOrders() throws SQLException {
        Supplier supplier = savedSupplier();
        assertTrue(db.create(new Order(1000, DATE, 0.1, savedEvent(), supplier)));

        assertFalse(db.destroy(supplier));
        assertEquals(1, count("SELECT COUNT(*) FROM users WHERE id = ?", supplier.getId()));
        assertEquals(1, count("SELECT COUNT(*) FROM services WHERE supplier_id = ?", supplier.getId()));
        assertEquals(1, count("SELECT COUNT(*) FROM supplier_price_table WHERE supplier_id = ?", supplier.getId()));
    }

    //threads
    @Test
    public void concurrentCreatesAreAllSaved() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Client> clients = new ArrayList<>();
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                Client client = newClient();
                clients.add(client);
                tasks.add(() -> DBControl.getInstance().create(client));
            }
            for (Future<Boolean> result : pool.invokeAll(tasks)) {
                assertTrue(result.get());
            }
            for (Client client : clients) {
                assertEquals(1, count("SELECT COUNT(*) FROM clients WHERE user_id = ?", client.getId()));
            }
        } finally {
            pool.shutdown();
        }
    }

    //helper funcs
    private static Client newClient() {
        return new Client("client" + counter.incrementAndGet(), "pass", "Test Client", 100);
    }

    private static Client savedClient() {
        Client client = newClient();
        assertTrue(db.create(client));
        return client;
    }

    // a supplier with one service, its price, a discount on it and an availability window
    private static Supplier newSupplier() {
        Supplier supplier = new Supplier("supplier" + counter.incrementAndGet(), "pass", "Test Supplier",
                "details", null, 0.0, null, null, null, null);
        DjService service = new DjService("DJ", new HashSet<>(Arrays.asList("song")),
                new HashSet<>(Arrays.asList("rock")), supplier);
        supplier.addService(service);
        supplier.getPriceTable().put(service, 1500.0);
        supplier.addDiscount(new Discount(0.1, service, supplier));
        supplier.addAvailability(new AvailabilityWindow(DATE, DATE.plusHours(5)));
        return supplier;
    }

    private static Supplier savedSupplier() {
        Supplier supplier = newSupplier();
        assertTrue(db.create(supplier));
        return supplier;
    }

    private static Event savedEvent() {
        Event event = new Event(DATE, DATE.plusHours(5), "Haifa", 200, 50000, savedClient());
        assertTrue(db.create(event));
        return event;
    }

    @SuppressWarnings("unchecked")
    private static <T> T serializedCopy(T entry) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(entry);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }

    private static int count(String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = jdbc.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }
}
