package server.db;

import entities.utils.communication.SqlFilter;

import java.util.List;

public class DbControl {
    public boolean create(Object entry){
        return false;
    }

    public <T> List<T> request(Class<T> entityClass, List<SqlFilter> filters) {
        return null;
    }

    public boolean update(Object entry){
        return false;
    }

    public boolean destory(Object entry){
        return false;
    }
}
