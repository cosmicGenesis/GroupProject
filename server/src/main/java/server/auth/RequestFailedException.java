package server.auth;

// a request that can't be fulfilled, the message is safe to show to the user
public class RequestFailedException extends Exception {
    private static final long serialVersionUID = 1L;

    public RequestFailedException(String message) {
        super(message);
    }
}
