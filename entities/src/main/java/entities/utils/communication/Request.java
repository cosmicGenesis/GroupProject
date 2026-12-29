package entities.utils.communication;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    // Enum: request types
    public enum RequestType {
        CREATE,
        REQUEST,
        UPDATE,
        DELETE,
        LOGIN,
        CROSSMATCH,
        AI_CHAT,
        GENERATE_REPORT,
        REGISTER,
        LOGOUT,
        GET_PROFILE,
        UPDATE_PROFILE,
        GET_COMPLAINTS,
        PROPOSE_RESOLUTION,
        GET_PROPOSALS,
        DECIDE_PROPOSAL
    }

    //Fields
    private RequestType operation;
    private boolean success;
    private Object data;
    private String errorMessage;

    //constructor - success and error message filled only by server
    public Request(Object data, RequestType operation) {
        this.data = data;
        this.operation = operation;
    }

    //getters
    public RequestType getOperation() {
        return operation;
    }

    public boolean isSuccess() {
        return success;
    }

    public Object getData() {
        return data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    //setters
    public void setOperation(RequestType operation) {
        this.operation = operation;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
