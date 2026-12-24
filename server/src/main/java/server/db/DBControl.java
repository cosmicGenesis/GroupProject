package server.db;

import entities.data.users.*;
import entities.data.events.*;
import entities.data.feedback.complaints.*;
import entities.data.feedback.complaints.resolutions.*;
import entities.data.feedback.reviews.*;
import entities.data.supplier.services.*;
import entities.data.supplier.services.venue.*;
import entities.data.supplier.subentities.Discount;
import entities.utils.communication.SqlFilter;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import org.hibernate.cfg.Configuration;
import java.io.Serializable;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class DBControl {

    private static DBControl instance;
    private SessionFactory sf;

    //ctor
    private DBControl() {
        Configuration config = new Configuration();

        // hibernate.properties is loaded automatically, credentials come from the environment
        String dbUser = System.getenv("EVENTPLANNER_DB_USER");
        if (dbUser != null) {
            config.setProperty("hibernate.connection.username", dbUser);
        }
        String dbPassword = System.getenv("EVENTPLANNER_DB_PASSWORD");
        if (dbPassword != null) {
            config.setProperty("hibernate.connection.password", dbPassword);
        }

        setupEntities(config);
        sf = config.buildSessionFactory();
    }

    //CRUD FUNCS
    public boolean create(Object entry){
        return executeInTransaction("create", entry, session -> {
            session.persist(entry);
            return true;
        });
    }

    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters) {
        return null;
    }

    // returns null if there is no such user, throws a RuntimeException if the DB fails
    public User findUserByUsername(String username) {
        return read(session -> session.createQuery("from User where username = :username", User.class)
                .setParameter("username", username)
                .uniqueResult());
    }

    // returns null if there is no such entry, throws a RuntimeException if the DB fails
    public <T> T findById(Class<T> entityClass, int id) {
        return read(session -> session.get(entityClass, id));
    }

    public boolean update(Object entry){
        return executeInTransaction("update", entry, session -> {
            // merge would insert a new row if the entry doesn't exist
            if (findExisting(session, entry) == null) {
                return false;
            }
            session.merge(entry);
            return true;
        });
    }

    public boolean destroy(Object entry){
        return executeInTransaction("destroy", entry, session -> {
            // delete a freshly loaded copy, the given entry may hold an outdated object graph
            Object existing = findExisting(session, entry);
            if (existing == null) {
                return false;
            }
            session.delete(existing);
            return true;
        });
    }

    public static synchronized DBControl getInstance() {
        if(instance==null){
            instance=new DBControl();
        }
        return instance;
    }

    //helper funcs

    // runs work in its own session and transaction, commits only if it returns true
    private boolean executeInTransaction(String opName, Object entry, Predicate<Session> work) {
        if (entry == null) {
            System.err.println("DB " + opName + " failed: entry is null");
            return false;
        }
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                boolean success = work.test(session);
                if (success) {
                    tx.commit();
                } else {
                    tx.rollback();
                }
                return success;
            } catch (RuntimeException e) {
                if (tx.getStatus().canRollback()) {
                    try {
                        tx.rollback();
                    } catch (RuntimeException rollbackError) {
                        e.addSuppressed(rollbackError);
                    }
                }
                throw e;
            }
        } catch (RuntimeException e) {
            System.err.println("DB " + opName + " failed for " + entry.getClass().getSimpleName());
            e.printStackTrace();
            return false;
        }
    }

    // reads also need a transaction, otherwise a pooled connection may keep returning old data
    private <T> T read(Function<Session, T> query) {
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T result = query.apply(session);
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.getStatus().canRollback()) {
                    try {
                        tx.rollback();
                    } catch (RuntimeException rollbackError) {
                        e.addSuppressed(rollbackError);
                    }
                }
                throw e;
            }
        }
    }

    // returns the stored version of entry, or null if it isn't in the DB
    private Object findExisting(Session session, Object entry) {
        Serializable id = (Serializable) sf.getPersistenceUnitUtil().getIdentifier(entry);
        return session.get(Hibernate.getClass(entry), id);
    }

    private void setupEntities(Configuration cnfg) {
        // user classes
        cnfg.addAnnotatedClass(User.class);
        cnfg.addAnnotatedClass(Client.class);
        cnfg.addAnnotatedClass(Supplier.class);
        cnfg.addAnnotatedClass(CustomerServiceRep.class);
        cnfg.addAnnotatedClass(SystemAdmin.class);
        // event and orders related classes
        cnfg.addAnnotatedClass(Event.class);
        cnfg.addAnnotatedClass(Order.class);

        //Supplier Specific classes
        cnfg.addAnnotatedClass(Discount.class);
        cnfg.addAnnotatedClass(ServiceType.class);
        cnfg.addAnnotatedClass(BarService.class);
        cnfg.addAnnotatedClass(CateringService.class);
        cnfg.addAnnotatedClass(DecorationService.class);
        cnfg.addAnnotatedClass(DjService.class);
        cnfg.addAnnotatedClass(PhotographyService.class);
        cnfg.addAnnotatedClass(VideographyService.class);
        cnfg.addAnnotatedClass(VenueService.class);
        cnfg.addAnnotatedClass(Site.class);
        cnfg.addAnnotatedClass(SiteDiagram.class);

        // feedback classes
        cnfg.addAnnotatedClass(Review.class);
        cnfg.addAnnotatedClass(ReviewImage.class);
        cnfg.addAnnotatedClass(Complaint.class);
        cnfg.addAnnotatedClass(ComplaintHandlingProposal.class);
        cnfg.addAnnotatedClass(ComplaintResolution.class);
        cnfg.addAnnotatedClass(DiscountResolution.class);
        cnfg.addAnnotatedClass(WarnSupplierResolution.class);

    }
}
