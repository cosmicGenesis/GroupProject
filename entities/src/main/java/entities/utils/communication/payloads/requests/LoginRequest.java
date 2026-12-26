package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

public class LoginRequest extends Payload {
    //fields
    private String username;
    private String password;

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
