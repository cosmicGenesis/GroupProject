package server;

import entities.utils.communication.Request;
import entities.utils.communication.payloads.requests.LoginRequest;
import entities.utils.communication.payloads.responses.LoginResponse;
import server.control.login.LoginManager;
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
		if (msgString.startsWith("#warning")) {
			Warning warning = new Warning("Warning from server!");
			try {
				client.sendToClient(warning);
				System.out.format("Sent warning to client %s\n", client.getInetAddress().getHostAddress());
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else if (msg instanceof Request) {
			Request req = (Request) msg;
			try {
				switch (req.getOperation()){
					case LOGIN:
						LoginResponse res = LoginManager.attemptLogin( (LoginRequest) req.getData());
						client.sendToClient(res);
						break;
				}
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}

	}

}
