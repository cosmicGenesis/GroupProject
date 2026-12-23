package server.db;

import entities.data.users.*;
import entities.data.events.*;
import entities.utils.communication.SqlFilter;
import org.hibernate.SessionFactory;

import org.hibernate.cfg.Configuration;
import java.util.List;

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

    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters) {
        return null;
    }

    public boolean update(Object entry){
        return false;
    }

    public boolean destroy(Object entry){
        return false;
    }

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

    }
}
