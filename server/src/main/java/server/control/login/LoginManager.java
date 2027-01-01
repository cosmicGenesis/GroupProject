package server.control.login;

import entities.data.users.User;
import entities.utils.communication.SqlFilter;
import entities.utils.communication.payloads.requests.LoginRequest;
import entities.utils.communication.payloads.responses.LoginResponse;
import server.db.DBControl;

import java.util.Arrays;
import java.util.List;

public class LoginManager {
    public static LoginResponse attemptLogin(LoginRequest req) {
        List<User> results = DBControl.getInstance().request(
                User.class,
                List.of(new SqlFilter("username", SqlFilter.Sign.EQ, req.getUsername()))
        );

        //check username validity
        if(results==null || results.isEmpty()) {
            return LoginResponse.genInvalid("Invalid Credentials");
        }

        // check if user is blocked
        User u = results.get(0);

        if(u.getStatus() == User.UserStatus.BLOCKED) {
            return LoginResponse.genBlocked("User is blocked from logging in");
        }

        // check password
        AttemptTracker tracker = AttemptTracker.getInstance();
        if(u.getPassword().equals(req.getPassword())) {
            //correct login, reset failed attempts and send the user
            tracker.resetFailedAttempts(u.getUsername());
            return LoginResponse.genSuccess(u);
        } else {
            //invalid login
            if(tracker.increaseFailedAttempts(req.getUsername())){
                u.setStatus(User.UserStatus.BLOCKED);
                if (!DBControl.getInstance().update(u)) {
                    System.err.println("Failed to persist BLOCKED status for user: " + u.getUsername());
                }
                return LoginResponse.getLockOut("Too many invalid attempts");
            } else {
                int remainingAttempts = AttemptTracker.ATTEMPTS_PERMITTED -
                        tracker.getFailedAttempts(req.getUsername());
                return LoginResponse.genInvalid("Invalid Credentials, " +
                        remainingAttempts +
                        " attempts remaining");
            }
        }
    }
}
