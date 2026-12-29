package server.db;

import entities.data.events.Event;
import entities.data.events.Order;
import entities.data.feedback.complaints.Complaint;
import entities.data.users.*;
import server.auth.PasswordHasher;

import java.time.LocalDateTime;

/**
 * Accounts and complaints for the demo. Employees can't sign up, so they are created here.
 */
public class DemoData {
    private static final String PASSWORD = "demo1234";

    public static void addIfMissing(DBControl db) {
        if (db.findUserByUsername("rep1") != null) {
            return;
        }
        Client client = new Client("client1", PasswordHasher.hash(PASSWORD), "Dana Cohen", 0);
        Supplier supplier = new Supplier("supplier1", PasswordHasher.hash(PASSWORD), "DJ Yossi",
                "Music for weddings and parties", null, 0.0, null, null, null, null);
        supplier.setSupplierStatus(Supplier.SupplierStatus.APPROVED);
        User admin = new SystemAdmin("admin1", PasswordHasher.hash(PASSWORD), "System Admin");
        User rep = new CustomerServiceRep("rep1", PasswordHasher.hash(PASSWORD), "Service Rep");

        // rep1 is saved last, so if it exists then all the demo data exists
        boolean saved = db.create(client) && db.create(supplier)
                && addComplaint(db, client, supplier, 3000, LocalDateTime.of(2027, 3, 10, 19, 0),
                        "The supplier did not answer my messages for two weeks")
                && addComplaint(db, client, supplier, 4500, LocalDateTime.of(2027, 5, 20, 20, 0),
                        "The supplier raised the price after we agreed on it")
                && db.create(admin) && db.create(rep);
        System.out.println(saved ? "Demo data was added" : "Demo data could not be fully added");
    }

    // a complaint can be submitted only on a canceled order
    private static boolean addComplaint(DBControl db, Client client, Supplier supplier, double price,
                                        LocalDateTime date, String description) {
        Event event = new Event(date, date.plusHours(5), "Haifa", 150, 50000, client);
        Order order = new Order(price, date, 0.1, event, supplier);
        order.setStatus(Order.OrderStatus.CANCELED);
        return db.create(event) && db.create(order) && db.create(new Complaint(description, order));
    }
}
