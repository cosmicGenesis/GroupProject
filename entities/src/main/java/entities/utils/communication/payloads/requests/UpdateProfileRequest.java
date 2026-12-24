package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

// the supplier is identified by its connection, so there is no id here
public class UpdateProfileRequest extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final String fullName;
    private final String details;

    //ctor
    public UpdateProfileRequest(String fullName, String details) {
        this.fullName = fullName;
        this.details = details;
    }

    //getters
    public String getFullName() {
        return fullName;
    }

    public String getDetails() {
        return details;
    }
}
