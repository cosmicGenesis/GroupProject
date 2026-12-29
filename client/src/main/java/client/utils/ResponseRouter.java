package client.utils;

import client.events.SuppliersLoadedEvent;
import client.events.WarningEvent;
import entities.data.users.Supplier;
import entities.utils.communication.Response;
import entities.utils.notifs.Warning;
import org.greenrobot.eventbus.EventBus;

import java.util.List;
import java.util.Objects;

public class ResponseRouter {
    public static void routeResponse(Response response) {
        // handle null
        if(response == null) {
            //error
        } else if (response.getStatus() != Response.ResponseCode.OK){
            if(response.getStatus() == Response.ResponseCode.INTERNAL_ERROR) {
                EventBus.getDefault().post(new WarningEvent(
                        new Warning(response.getMessage())
                ));
            }
        } else {
            switch (response.getRequestType()) {
                case CREATE -> {}
                case REQUEST -> routeRequestResponse(response);
                case UPDATE -> {}
                case DELETE -> {}
                case LOGIN -> {}
                case CROSSMATCH -> {}
                case AI_CHAT -> {}
                case GENERATE_REPORT -> {}
            }
        }
    }

    private static void routeRequestResponse(Response response) {
        if(Objects.equals(response.getEntityClass(), Supplier.class)) {
            EventBus.getDefault().post(
                    new SuppliersLoadedEvent(
                            (List<Supplier>) response.getPayload()
                    )
            );
        }
    }
}
