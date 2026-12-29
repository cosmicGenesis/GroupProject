package server;

import server.auth.AuthService;
import server.complaints.ComplaintService;
import server.db.DBControl;
import server.handlers.RequestHandler;
import server.ocsf.AbstractServer;
import server.ocsf.ConnectionToClient;

import java.io.IOException;

import entities.utils.communication.Request;
import entities.utils.notifs.Warning;

public class SimpleServer extends AbstractServer {

	private final RequestHandler requestHandler;

	// fails if the DB is unavailable, before the server starts listening
	public SimpleServer(int port) {
		super(port);
		requestHandler = new RequestHandler(new AuthService(DBControl.getInstance()),
				new ComplaintService(DBControl.getInstance()));
		
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (msg instanceof Request) {
			try {
				client.sendToClient(requestHandler.handle((Request) msg, client));
			} catch (IOException e) {
				e.printStackTrace();
			}
			return;
		}
		String msgString = msg.toString();
		if (msgString.startsWith("#warning")) {
			Warning warning = new Warning("Warning from server!");
			try {
				client.sendToClient(warning);
				System.out.format("Sent warning to client %s\n", client.getInetAddress().getHostAddress());
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}

}
