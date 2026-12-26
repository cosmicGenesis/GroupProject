package server;

import entities.utils.communication.Request;
import entities.utils.communication.payloads.requests.DataRequest;
import server.control.general.RequestNavigation;
import server.ocsf.AbstractServer;
import server.ocsf.ConnectionToClient;

import java.io.IOException;

import entities.utils.notifs.Warning;

public class SimpleServer extends AbstractServer {

	public SimpleServer(int port) {
		super(port);
		
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		String msgString = msg.toString();
		if (msg instanceof Request) {
			Request req = (Request) msg;
            try {
                client.sendToClient(RequestNavigation.routeCommand(req));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
	}
}
