package client.events;

import entities.utils.communication.payloads.responses.LoginResponse;

public class LoginResponseEvent {
    private final LoginResponse response;

    //ctor
    public LoginResponseEvent(LoginResponse response) {
        this.response = response;
    }

    //getter
    public LoginResponse getResponse() {
        return response;
    }
}
