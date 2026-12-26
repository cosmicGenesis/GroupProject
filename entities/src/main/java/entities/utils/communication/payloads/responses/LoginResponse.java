package entities.utils.communication.payloads.responses;

import entities.data.users.User;
import entities.utils.communication.payloads.Payload;

public class LoginResponse extends Payload {
    public static final int BLOCK_SECONDS = 100;

    public enum Status {
        SUCCESS,
        INVALID_CREDENTIALS,
        LOCKED_OUT,
        BLOCKED
    }

    private final Status status;
    private final String message;
    private final int lockoutSeconds;
    private final User user;

    //ctors
    private LoginResponse(Status status, String message, int lockoutSeconds, User user) {
        this.status = status;
        this.message = message;
        this.lockoutSeconds = lockoutSeconds;
        this.user = user;
    }

    //getters
    public Status getStatus() {
        return status;
    }

    public int getLockoutSeconds() {
        return lockoutSeconds;
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    //helpers
    public static LoginResponse genSuccess(User user) {
        return new LoginResponse(Status.SUCCESS,"",0,user);
    }

    public static LoginResponse genInvalid(String message) {
        return new LoginResponse(Status.INVALID_CREDENTIALS,message,0,null);
    }

    public static LoginResponse getLockOut(String message) {
        return new LoginResponse(Status.LOCKED_OUT,message,BLOCK_SECONDS,null);
    }

    public static LoginResponse genBlocked(String message) {
        return new LoginResponse(Status.BLOCKED,message,0,null);
    }
}
