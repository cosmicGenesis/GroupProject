package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

// common registration details, the server decides everything else (status, balance, etc)
public abstract class RegisterRequest extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final String username;
    private final String password;
    private final String fullName;

    //ctor
    protected RegisterRequest(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    //getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }
}
