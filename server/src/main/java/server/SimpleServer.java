package server;

import entities.utils.communication.Request;
import entities.utils.communication.Response;
import server.control.general.RequestNavigation;
import server.ocsf.AbstractServer;
import server.ocsf.ConnectionToClient;

import java.io.IOException;

public class SimpleServer extends AbstractServer {

	public SimpleServer(int port) {
		super(port);
		
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (msg instanceof Request) {
			Request req = (Request) msg;
			Response res;

			//attempt performing request
            try {
				res = RequestNavigation.routeCommand(req);
            } catch (Exception e) {
				e.printStackTrace();
                res =Response.internalError(req,"an internal error have occurred");
            }

			//handle sending response
			try {
				client.sendToClient(res);
			} catch (IOException e) {
                e.printStackTrace();
            }
        }
	}
}
