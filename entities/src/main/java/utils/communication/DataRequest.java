package utils.communication;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DataRequest implements Serializable {
    private static final long serialVersionUID = 1L;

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
