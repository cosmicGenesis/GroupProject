package entities.utils.communication.payloads.requests;

import entities.utils.communication.SqlFilter;
import entities.utils.communication.payloads.Payload;

import java.util.ArrayList;
import java.util.List;

public class DataRequest extends Payload {
    //fields
    private Class<?> datatype;
    private ArrayList<SqlFilter> filters;

    //Ctor
    public DataRequest(Class<?> datatype, List<SqlFilter> filters) {
        this.datatype = datatype;
        this.filters = (filters != null) ? new ArrayList<>(filters) : new ArrayList<>();
    }

    //getters
    public Class<?> getDatatype() {
        return datatype;
    }

    public ArrayList<SqlFilter> getFilters() {
        return filters;
    }
}
