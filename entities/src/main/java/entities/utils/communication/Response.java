package entities.utils.communication;

import entities.utils.communication.payloads.requests.DataRequest;

import java.io.Serializable;
import java.util.Objects;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ResponseCode {
        OK,
        INTERNAL_ERROR,
        BAD_REQUEST,
        NOT_FOUND
    }

    private final ResponseCode status;
    private final Request.RequestType requestType; // the request type being responded to
    private final Class<?> entityClass; // optional: set for DataRequest replies
    private final Object payload; //data being sent back (eg login/request)
    private final String message; //

    private Response(ResponseCode status, Request.RequestType requestType, Class<?> entityClass, Object payload, String message) {
        this.status = status;
        this.requestType = requestType;
        this.entityClass = entityClass;
        this.payload = payload;
        this.message = message;
    }

    //getters
    public ResponseCode getStatus() {
        return status;
    }

    public Request.RequestType getRequestType() {
        return requestType;
    }

    public Object getPayload() {
        return payload;
    }

    public Class<?> getEntityClass() {
        return entityClass;
    }

    public String getMessage() {
        return message;
    }

    //computed properties
    public boolean isOk() {
        return status == ResponseCode.OK;
    }

    public boolean isFor(Request.RequestType type) {
        return type == this.requestType;
    }

    public boolean isFor(Request.RequestType type,Class<?> entity) {
        return isFor(type) && Objects.equals(entity,entityClass);
    }

    //helper funcs

    private static Request.RequestType extractOperation(Request ogReq) {
        return (ogReq == null) ? null : ogReq.getOperation();
    }

    private static Class<?> extractEntityClass(Request ogReq) {
        if (ogReq == null) {
            return null;
        }
        Object data = ogReq.getData();
        return (data instanceof DataRequest) ? ((DataRequest) data).getDatatype() : null;
    }

    // internal factories
    public static Response ok(Request ogReq,Object payload) {
        return new Response(
                ResponseCode.OK,
                extractOperation(ogReq),
                extractEntityClass(ogReq),
                payload,
                null
        );
    }

    public static Response internalError(Request ogReq,String message) {
        return new Response(
                ResponseCode.INTERNAL_ERROR,
                extractOperation(ogReq),
                extractEntityClass(ogReq),
                null,
                message
        );
    }

    public static Response badReq(Request ogReq,String message) {
       return new Response(
               ResponseCode.BAD_REQUEST,
               extractOperation(ogReq),
               extractEntityClass(ogReq),
               null,
               message
        );
    }

    public static Response notFound(Request ogReq) {
        return new Response(
                ResponseCode.NOT_FOUND,
                extractOperation(ogReq),
                extractEntityClass(ogReq),
                null,
                null
        );
    }
}
