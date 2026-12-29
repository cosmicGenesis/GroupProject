package server.control.general;

import entities.data.users.Supplier;
import entities.utils.communication.Request;
import entities.utils.communication.Response;
import entities.utils.communication.payloads.requests.DataRequest;
import server.db.DBControl;

import java.util.List;

public class SupplierListHandling {

    public static Response getSuppliers(Request request) {
        if(request == null || request.getData() == null) {
            return Response.badReq(request,"Missing parameters");
        } else {
            try {
                DataRequest dataRequest = (DataRequest) request.getData();
                List<Supplier> results = DBControl.getInstance()
                        .request(Supplier.class, dataRequest.getFilters(),List.of("services"));

                //clear secured fields
                for(Supplier s : results) {
                    s.setUsername(null);
                    s.setPassword(null);
                }
                return Response.ok(request, results);
            } catch (ClassCastException e) {
                return Response.badReq(request,"Invalid params");
            } catch (Exception e){
                return Response.internalError(request,e.getMessage());
            }
        }
    }
}
