package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

public class LoginRequest extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final String username;
    private final String password;

    //ctor
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    //getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
