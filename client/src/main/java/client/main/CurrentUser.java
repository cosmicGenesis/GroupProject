package client.main;

import entities.utils.communication.payloads.responses.UserInfo;

// the logged-in user, or null. Use only from the JavaFX thread
public class CurrentUser {
    private static UserInfo user;

    private CurrentUser() {
    }

    public static UserInfo get() {
        return user;
    }

    public static void set(UserInfo user) {
        CurrentUser.user = user;
    }
}
