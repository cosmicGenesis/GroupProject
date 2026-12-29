package server.control.general;

import entities.data.users.Supplier;
import entities.utils.communication.Request;
import entities.utils.communication.Response;
import entities.utils.communication.payloads.requests.DataRequest;

public class RequestNavigation {
    public static Response routeCommand(Request req) {
        if (req == null || req.getOperation() == null) {
            return Response.badReq(req, "Missing request or operation");
        }

        return switch (req.getOperation()) {
            case CREATE -> Response.badReq(req,"NOT IMPLEMENTED");
            case REQUEST -> routeRequests(req);
            case UPDATE -> Response.badReq(req,"NOT IMPLEMENTED");
            case DELETE -> Response.badReq(req,"NOT IMPLEMENTED");
            case LOGIN -> Response.badReq(req,"NOT IMPLEMENTED");
            case CROSSMATCH -> Response.badReq(req,"NOT IMPLEMENTED");
            case GENERATE_REPORT -> Response.badReq(req,"NOT IMPLEMENTED");
            case AI_CHAT -> Response.badReq(req,"NOT IMPLEMENTED");
            default -> Response.badReq(req,"Invalid Operation");
        };
    }

    private static Response routeRequests(Request req) {
        if (!(req.getData() instanceof DataRequest)) {
            return Response.badReq(req, "Expected a DataRequest payload");
        }

        DataRequest dataRequest = (DataRequest) req.getData();
        if(dataRequest.getDatatype() == Supplier.class) {
            return SupplierListHandling.getSuppliers(req);
        }
        return Response.badReq(req,"NOT IMPLEMENTED");
    }
}
