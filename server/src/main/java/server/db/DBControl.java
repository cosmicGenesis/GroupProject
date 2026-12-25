package server.db;

import entities.data.events.Order;
import entities.data.supplier.subentities.Discount;
import entities.data.users.*;
import entities.data.events.*;
import entities.utils.communication.SqlFilter;
import entities.utils.communication.payloads.Payload;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import org.hibernate.cfg.Configuration;

import javax.persistence.criteria.*;
import java.util.*;

public class DBControl {

    private static DBControl instance;
    private SessionFactory sf;

    //ctor
    private DBControl() {
        Configuration config = new Configuration();

    }

    //CRUD FUNCS
    public boolean create(Object entry){
        return false;
    }



    // ================ Request funcs ================
    //shallow sel
    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters) {
        try(Session session = sf.openSession()) {
            return request(session,entityClass,filters,null);
        }
    }

    //extended sel (includes list of paths to JOIN
    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters,List<String> fetchPaths) {
        try(Session session = sf.openSession()) {
            return request(session,entityClass,filters,fetchPaths);
        }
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

    public boolean update(Object entry){
        return false;
    }

    public boolean destroy(Object entry){
        return false;
    }

    // singleton instance returner
    public DBControl getInstance() {
        if(instance==null){
            instance=new DBControl();
        }
        return instance;
    }

    //helper funcs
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
}
