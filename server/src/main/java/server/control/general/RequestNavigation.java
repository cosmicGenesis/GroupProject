package server.control.general;

import entities.data.users.Supplier;
import entities.utils.communication.Request;
import entities.utils.communication.payloads.requests.DataRequest;

public class RequestNavigation {
    public static Object routeCommand(Request req) {
        switch (req.getOperation()) {
            case REQUEST:
                routeRequests(req);
        }
        return null;
    }

    public static Object routeRequests(Request req) {
        DataRequest dataRequest = (DataRequest) req.getData();
        if(dataRequest.getDatatype() == Supplier.class) {
            SupplierListHandling.getSuppliers(dataRequest);
        }
        return null;
    }
}
