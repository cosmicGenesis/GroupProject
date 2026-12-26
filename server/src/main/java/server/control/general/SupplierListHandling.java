package server.control.general;

import entities.data.users.Supplier;
import entities.utils.communication.payloads.requests.DataRequest;
import server.db.DBControl;

import java.util.List;

public class SupplierListHandling {

    public static void getSuppliers(DataRequest request) {
        List<Supplier> results = DBControl.getInstance()
                .request(Supplier.class,request.getFilters());

        //setup response

    }
}
