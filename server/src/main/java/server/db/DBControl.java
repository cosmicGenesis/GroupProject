package server.db;

import entities.data.users.*;
import entities.data.events.*;
import entities.data.events.Order; // explicit, javax.persistence.criteria also has an Order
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

import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import javax.persistence.criteria.*;
import java.io.Serializable;
import java.util.*;
import java.util.function.Function;

public class DBControl {

    private static DBControl instance;
    private static boolean isDebugMode;
    private static String username; // null if not set explicitly
    private static String password; // null if not set explicitly
    private final SessionFactory sf;

    //ctor
    private DBControl() {
        Configuration config = new Configuration();

        // addEntities
        setupEntities(config);

        // credentials: setParams, then the environment, then hibernate.properties (loaded automatically)
        String dbUser = username == null || username.isBlank()
                ? System.getenv("EVENTPLANNER_DB_USER")
                : username;
        if (dbUser != null && !dbUser.isBlank()) {
            config.setProperty("hibernate.connection.username", dbUser);
        }
        String dbPassword = password == null ? System.getenv("EVENTPLANNER_DB_PASSWORD") : password;
        if (dbPassword != null) {
            config.setProperty("hibernate.connection.password", dbPassword);
        }
        String debugModeString = Boolean.toString(isDebugMode);
        config.setProperty("hibernate.show_sql",debugModeString);
        config.setProperty("hibernate.format_sql",debugModeString);

        //Service registry
        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(config.getProperties())
                .build();

        sf = config.buildSessionFactory(serviceRegistry);
    }

    //CRUD FUNCS
    public boolean create(Object entry){
        return executeInTransaction("create", entry, session -> {
            session.persist(entry);
            return true;
        });
    }

    // ================ Request funcs ================
    //shallow sel
    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters) {
        return read(session -> request(session,entityClass,filters,null));
    }

    //extended sel (includes list of paths to JOIN)
    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters,List<String> fetchPaths) {
        return read(session -> request(session,entityClass,filters,fetchPaths));
    }

    //generic select
    public <T> List<T> request(Session session,Class<T> entityClass,
                               List<SqlFilter> filters,List<String> fetchPaths) {
        //handling empty entity class
        if(entityClass == null) {
            throw new IllegalArgumentException("entity class cannot be null");
        }

        // build base criteria
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(entityClass);
        Root<T> root = cq.from(entityClass);
        cq.select(root);

        //add requested extended fetches
        if (fetchPaths != null && !fetchPaths.isEmpty()) {
            applyFetches(root, fetchPaths);
            cq.distinct(true); // avoids duplicate parent rows when fetching collections
        }

        // add requested filters
        if(filters != null && !filters.isEmpty()) {
            List<Predicate> predicates = new ArrayList<>();
            // for all filters: build and add their predicates
            for(SqlFilter filter : filters) {
                if(filter == null) continue;
                //build predicate and add it if it's not null
                predicates.add(buildPredicate(cb,root,filter));
            }
            // add predicates to query
            if (!predicates.isEmpty()) {
                cq.where(cb.and(predicates.toArray(new Predicate[0])));
            }
        }

        //preform query
        return session.createQuery(cq).getResultList();
    }
    // ===============================================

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

    // saves the proposal and updates its complaint together, returns false if the complaint isn't pending
    public boolean saveProposal(ComplaintHandlingProposal proposal) {
        return executeInTransaction("saveProposal", proposal, session -> {
            Complaint complaint = session.get(Complaint.class, proposal.getComplaint().getId());
            if (complaint == null || complaint.getStatus() != Complaint.ComplaintStatus.PENDING) {
                return false;
            }
            complaint.setStatus(Complaint.ComplaintStatus.IN_PROCESSING);
            proposal.setComplaint(complaint);
            session.persist(proposal);
            return true;
        });
    }

    // updates the proposal and its complaint together, returns false if the proposal isn't pending
    public boolean decideProposal(int proposalId, SystemAdmin decisionMaker, boolean approved) {
        return executeInTransaction("decideProposal", decisionMaker, session -> {
            ComplaintHandlingProposal proposal = session.get(ComplaintHandlingProposal.class, proposalId);
            if (proposal == null || proposal.getStatus() != ComplaintHandlingProposal.ProposalStatus.PENDING) {
                return false;
            }
            Complaint complaint = proposal.getComplaint();
            if (complaint == null) {
                return false;
            }
            proposal.setDecisionMaker(decisionMaker);
            if (approved) {
                proposal.setStatus(ComplaintHandlingProposal.ProposalStatus.APPROVED);
                complaint.setStatus(Complaint.ComplaintStatus.PROCESSED);
            } else {
                // the rejected proposal is kept, and the complaint can get a new one
                proposal.setStatus(ComplaintHandlingProposal.ProposalStatus.REJECTED);
                complaint.setStatus(Complaint.ComplaintStatus.PENDING);
            }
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
    private boolean executeInTransaction(String opName, Object entry, Function<Session, Boolean> work) {
        if (entry == null) {
            System.err.println("DB " + opName + " failed: entry is null");
            return false;
        }
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                boolean success = work.apply(session);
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

    // Function for building predicates for selection based on filter
    private Predicate buildPredicate(CriteriaBuilder cb,Root<?> root,SqlFilter filter){
      //null protection
        SqlFilter.Sign sign = filter.getSign();
        if (sign == null) {
            throw new IllegalArgumentException(
                    "Filter sign cannot be null for field '" + filter.getField() + "'");
        }

        Path<?> path = resolvePath(root, filter.getField());
        Object value = filter.getValue();

        switch (sign) {
            case EQ:
                return (value == null) ? cb.isNull(path) : cb.equal(path,value);
            case NE:
                return (value == null) ? cb.isNotNull(path) : cb.notEqual(path,value);
            case IS_NULL:
                return cb.isNull(path);
            case NOT_NULL:
                return cb.isNotNull(path);
            case LIKE:
                if (value == null) {
                    throw new IllegalArgumentException(
                            "LIKE value cannot be null for field '" + filter.getField() + "'");
                }
                return cb.like(path.as(String.class), value.toString());
            case IN:
                if (!(value instanceof Collection)) {
                    throw new IllegalArgumentException(
                            "IN value must be a Collection for field '" + filter.getField() + "'");
                }

                Collection<?> items = (Collection<?>) value;
                if (items.isEmpty()) {
                    // Return 0 rows instead of generating invalid SQL "IN ()"
                    return cb.disjunction();
                }
                return path.in(items);
            case LT:
            case LE:
            case GT:
            case GE:
                return buildComparison(cb,path,filter);
            default:
                throw new IllegalArgumentException("Unsupported sign: " + sign);
        }
    }

    // build a size comparison predicate (GT,GE,LT,LE)
    @SuppressWarnings({"unchecked","rawtypes"})
    private Predicate buildComparison(CriteriaBuilder cb, Path<?> path, SqlFilter filter) {
        Object value = filter.getValue();

        // validate comparability
        if (!(value instanceof Comparable)) {
            throw new IllegalArgumentException(
                    "Value must be Comparable for sign " + filter.getSign()
                            + " on field '" + filter.getField() + "'");
        }


        Expression<Comparable> expr = (Expression<Comparable>) path;
        Comparable compVal = (Comparable) value;

        //build final predicate
        return switch (filter.getSign()) {
            case LT -> cb.lessThan(expr, compVal);
            case LE -> cb.lessThanOrEqualTo(expr, compVal);
            case GT -> cb.greaterThan(expr, compVal);
            case GE -> cb.greaterThanOrEqualTo(expr, compVal);
            default -> throw new IllegalArgumentException("Not a comparison sign: " + filter.getSign());
        };
    }

    // build paths
    private Path<?> resolvePath(Root<?> root,String fieldPath){
        if (fieldPath == null || fieldPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Filter field name cannot be blank");
        }
        Path<?> path = root;
        for (String part : fieldPath.split("\\.")) {
            path = path.get(part);
        }
        return path;
    }

    //build and apply fetches
    private void applyFetches(Root<?> root, List<String> fetchPaths) {
        Map<String, Fetch<?, ?>> cache = new HashMap<>();

        // for each fetch path
        for (String fetchPath : fetchPaths) {
            //null blocker
            if (fetchPath == null || fetchPath.trim().isEmpty()) {
                throw new IllegalArgumentException("Fetch path cannot be blank");
            }

            FetchParent<?, ?> current = root;
            StringBuilder keyBuilder = new StringBuilder();

            // for each requested sub-fetch
            for (String part : fetchPath.split("\\.")) {
                //validity check
                if (part.isEmpty()) {
                    throw new IllegalArgumentException("Invalid fetch path: '" + fetchPath + "'");
                }
                //
                if (!keyBuilder.isEmpty()) {
                    keyBuilder.append('.');
                }
                keyBuilder.append(part);
                String key = keyBuilder.toString();

                Fetch<?, ?> existing = cache.get(key);
                if (existing == null) {
                    existing = current.fetch(part, JoinType.LEFT);
                    cache.put(key, existing);
                }
                current = existing;
            }
        }
    }

    //setters for initial setup

    public static void setIsDebugMode(boolean isDebugMode) {
        DBControl.isDebugMode = isDebugMode;
    }

    public static void setUsername(String username) {
        DBControl.username = username;
    }

    public static void setPassword(String password) {
        DBControl.password = password;
    }

    public static void setParams(String dbUsername,String dbPassword,boolean debugMode) {
        setUsername(dbUsername);
        setPassword(dbPassword);
        setIsDebugMode(debugMode);
    }
}
