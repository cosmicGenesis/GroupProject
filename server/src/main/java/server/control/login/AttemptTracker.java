package server.control.login;

import javax.print.DocFlavor;
import java.util.concurrent.ConcurrentHashMap;

public class AttemptTracker {
    public static final int ATTEMPTS_PERMITTED = 5;
    private static AttemptTracker instance;
    ConcurrentHashMap<String,Integer> states;

    private AttemptTracker() {
        this.states = new ConcurrentHashMap<>();
    }

    private void addUser(String username) {
        this.states.put(username,0);
    }

    public boolean increaseFailedAttempts(String username) {
        // handle first add
        if(!this.states.containsKey(username)) {
            this.addUser(username);
        }

        int failedAttempts = this.states.getOrDefault(username,0) + 1;
        boolean wasBlocked = false;
        if (failedAttempts >= ATTEMPTS_PERMITTED) {
            failedAttempts = ATTEMPTS_PERMITTED;
            wasBlocked = true;
        }
        this.states.replace(username,failedAttempts);
        return wasBlocked;
    }

    public void resetFailedAttempts(String username) {
        // handle first add
        if(!this.states.containsKey(username)) {
            this.addUser(username);
        }
        this.states.replace(username,0);
    }

    public int getFailedAttempts(String username) {
        return this.states.getOrDefault(username,0);
    }

    //singleton
    public static AttemptTracker getInstance() {
        if(instance == null) {
            instance = new AttemptTracker();
        }
        return instance;
    }
}
