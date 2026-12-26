package client.main;

import client.events.LoginResponseEvent;
import client.events.WarningEvent;
import entities.utils.communication.Request;
import entities.utils.communication.payloads.responses.LoginResponse;
import org.greenrobot.eventbus.EventBus;

import client.ocsf.AbstractClient;
import entities.utils.notifs.Warning;

import java.io.IOException;

public class SimpleClient extends AbstractClient {
	
	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg.getClass().equals(Warning.class)) {
			EventBus.getDefault().post(new WarningEvent((Warning) msg));
		} else {
			if(msg instanceof LoginResponse) {
				EventBus.getDefault().post(new LoginResponseEvent( (LoginResponse) msg));
			}
		}
	}

	public void sendRequest(Request request) throws IOException {
		sendToServer(request);
	}

	//singleton, no client should create two connections
	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}

}
