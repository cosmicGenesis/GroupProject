package server.db;

import entities.data.events.Event;
import entities.data.events.Order;
import entities.data.supplier.services.DjService;
import entities.data.supplier.services.ServiceType;
import entities.data.supplier.subentities.AvailabilityWindow;
import entities.data.supplier.subentities.Discount;
import entities.data.users.Client;
import entities.data.users.Supplier;
import entities.utils.communication.SqlFilter;
import entities.utils.communication.SqlFilter.Sign;
import org.hibernate.Hibernate;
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
 * Integration tests for DBControl.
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

    //connection
    @Test
    public void getInstanceUsesEnvironmentPasswordWithoutSetParams() throws SQLException {
        // no test calls setParams, so the credentials can only come from the environment
        assertSame(db, DBControl.getInstance());
        Client client = savedClient();
        assertEquals(client.getId(), db.findById(Client.class, client.getId()).getId());
    }

    //request
    @Test
    public void requestAppliesFilters() {
        Client poor = savedClientWithBalance(10);
        Client middle = savedClientWithBalance(20);
        Client rich = savedClientWithBalance(30);
        SqlFilter mine = new SqlFilter("username", Sign.IN,
                Arrays.asList(poor.getUsername(), middle.getUsername(), rich.getUsername()));

        assertEquals(idsOf(poor, middle, rich), requestIds(mine));
        assertEquals(idsOf(poor), requestIds(new SqlFilter("username", Sign.EQ, poor.getUsername())));
        assertEquals(idsOf(poor, rich), requestIds(mine, new SqlFilter("balance", Sign.NE, 20.0)));
        assertEquals(idsOf(poor), requestIds(mine, new SqlFilter("balance", Sign.LT, 20.0)));
        assertEquals(idsOf(poor, middle), requestIds(mine, new SqlFilter("balance", Sign.LE, 20.0)));
        assertEquals(idsOf(rich), requestIds(mine, new SqlFilter("balance", Sign.GT, 20.0)));
        assertEquals(idsOf(middle, rich), requestIds(mine, new SqlFilter("balance", Sign.GE, 20.0)));
        assertEquals(idsOf(middle), requestIds(mine,
                new SqlFilter("username", Sign.LIKE, "%" + middle.getUsername())));
        assertEquals(idsOf(), requestIds(mine, new SqlFilter("fullName", Sign.IS_NULL)));
        assertEquals(idsOf(poor, middle, rich), requestIds(mine, new SqlFilter("fullName", Sign.NOT_NULL)));
        assertEquals(idsOf(), requestIds(new SqlFilter("username", Sign.IN, new ArrayList<>())));
    }

    @Test
    public void requestWithoutFiltersReturnsEverything() throws SQLException {
        savedClient();
        int expected = count("SELECT COUNT(*) FROM clients");
        assertEquals(expected, db.request(Client.class, null).size());
        assertEquals(expected, db.request(Client.class, new ArrayList<>()).size());
    }

    @Test
    public void requestLoadsOnlyTheRequestedPaths() {
        Supplier supplier = newSupplier();
        supplier.addService(new DjService("Second DJ", new HashSet<>(), new HashSet<>(), supplier));
        assertTrue(db.create(supplier));
        List<SqlFilter> byUsername = Arrays.asList(new SqlFilter("username", Sign.EQ, supplier.getUsername()));

        Supplier shallow = db.request(Supplier.class, byUsername).get(0);
        assertFalse(Hibernate.isInitialized(shallow.getServices()));

        // two services, but the supplier is returned once
        List<Supplier> extended = db.request(Supplier.class, byUsername, Arrays.asList("services"));
        assertEquals(1, extended.size());
        assertTrue(Hibernate.isInitialized(extended.get(0).getServices()));
        assertEquals(2, extended.get(0).getServices().size());
    }

    @Test
    public void requestSupportsNestedPaths() {
        Event event = savedEvent();
        Supplier supplier = savedSupplier();
        assertTrue(db.create(new Order(1000, DATE, 0.1, event, supplier)));

        List<Order> orders = db.request(Order.class,
                Arrays.asList(new SqlFilter("event.client.username", Sign.EQ, event.getClient().getUsername())),
                Arrays.asList("event.client", "supplier"));
        assertEquals(1, orders.size());
        // readable after the session was closed
        assertEquals(event.getClient().getUsername(), orders.get(0).getEvent().getClient().getUsername());
        assertEquals(supplier.getUsername(), orders.get(0).getSupplier().getUsername());
    }

    @Test
    public void requestSeesChangesMadeByOtherConnections() throws SQLException {
        Client client = savedClientWithBalance(10);
        SqlFilter byUsername = new SqlFilter("username", Sign.EQ, client.getUsername());
        // more requests than pooled connections, each of them could keep an old snapshot
        for (int balance = 11; balance < 41; balance++) {
            try (PreparedStatement update = jdbc.prepareStatement("UPDATE clients SET balance = ? WHERE user_id = ?")) {
                update.setInt(1, balance);
                update.setInt(2, client.getId());
                assertEquals(1, update.executeUpdate());
            }
            assertEquals(balance, db.request(Client.class, Arrays.asList(byUsername)).get(0).getBalance(), 0);
        }
    }

    @Test
    public void requestRejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> db.request(null, null));
        assertThrows(IllegalArgumentException.class, () -> requestIds(new SqlFilter("no_such_field", Sign.EQ, 1)));
        assertThrows(IllegalArgumentException.class, () -> requestIds(new SqlFilter("username", null, "x")));
        assertThrows(IllegalArgumentException.class, () -> requestIds(new SqlFilter("username", Sign.IN, "x")));
        // the failures must not affect later operations
        assertTrue(db.create(newClient()));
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
        received.setSupplierStatus(Supplier.SupplierStatus.APPROVED);
        assertTrue(db.update(received));
        assertEquals(1, count("SELECT COUNT(*) FROM suppliers WHERE user_id = ? AND supplier_status = 'APPROVED'",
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
        return new Client("db_client" + counter.incrementAndGet(), "pass", "Test Client", 100);
    }

    private static Client savedClient() {
        Client client = newClient();
        assertTrue(db.create(client));
        return client;
    }

    private static Client savedClientWithBalance(double balance) {
        Client client = newClient();
        client.setBalance(balance);
        assertTrue(db.create(client));
        return client;
    }

    private static Set<Integer> requestIds(SqlFilter... filters) {
        return idsOf(db.request(Client.class, Arrays.asList(filters)).toArray(new Client[0]));
    }

    private static Set<Integer> idsOf(Client... clients) {
        Set<Integer> ids = new HashSet<>();
        for (Client client : clients) {
            ids.add(client.getId());
        }
        return ids;
    }

    // a supplier with one service, its price, a discount on it and an availability window
    private static Supplier newSupplier() {
        Supplier supplier = new Supplier("db_supplier" + counter.incrementAndGet(), "pass", "Test Supplier",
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
