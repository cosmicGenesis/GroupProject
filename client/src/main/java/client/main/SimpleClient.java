package client.main;

import client.events.ConnectionClosedEvent;
import client.events.ResponseEvent;
import client.events.WarningEvent;
import org.greenrobot.eventbus.EventBus;

import client.ocsf.AbstractClient;
import entities.utils.communication.Request;
import entities.utils.notifs.Warning;

public class SimpleClient extends AbstractClient {
	
	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg.getClass().equals(Warning.class)) {
			EventBus.getDefault().post(new WarningEvent((Warning) msg));
		} else if (msg instanceof Request) {
			EventBus.getDefault().post(new ResponseEvent((Request) msg));
		}

	}

	@Override
	protected void connectionClosed() {
		EventBus.getDefault().post(new ConnectionClosedEvent());
	}

	//singleton, no client should create two connections
	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}

}
