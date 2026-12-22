package entities.utils.communication;

import java.io.Serializable;

public class SqlFilter implements Serializable {
    private static final long serialVersionUID = 1L;

    // Enum - signs
    public enum Sign {
        LT,LE,EQ,GE,GT,NE, // size/value checks
        LIKE, // string/pattern matching
        NOT_NULL,IS_NULL, // empty/not empty checks
        IN // check for list of values
    }

    //fields
    private String field;
    private Sign sign;
    private Object value;

    //constructor
    public SqlFilter(String field, Sign sign, Object value) {
        this.field = field;
        this.sign = sign;
        this.value = value;
    }

    // for NOT_NULL/IS_NULL
    public SqlFilter(String field, Sign sign) {
        this.field = field;
        this.sign = sign;
        this.value = null;
    }

    //getters
    public String getField() {
        return field;
    }

    public Sign getSign() {
        return sign;
    }

    public Object getValue() {
        return value;
    }
}
