package entities.utils.communication.payloads.requests;

public class RegisterClientRequest extends RegisterRequest {
    private static final long serialVersionUID = 1L;

    //ctor
    public RegisterClientRequest(String username, String password, String fullName) {
        super(username, password, fullName);
    }
}
