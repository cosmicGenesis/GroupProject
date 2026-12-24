package entities.utils.communication.payloads.requests;

public class RegisterSupplierRequest extends RegisterRequest {
    private static final long serialVersionUID = 1L;

    //fields
    private final String details;

    //ctor
    public RegisterSupplierRequest(String username, String password, String fullName, String details) {
        super(username, password, fullName);
        this.details = details;
    }

    //getters
    public String getDetails() {
        return details;
    }
}
