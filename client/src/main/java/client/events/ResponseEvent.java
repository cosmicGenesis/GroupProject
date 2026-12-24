package client.events;

import entities.utils.communication.Request;

// a response from the server to a previous request
public class ResponseEvent {
    private final Request response;

    public ResponseEvent(Request response) {
        this.response = response;
    }

    public Request getResponse() {
        return response;
    }
}
