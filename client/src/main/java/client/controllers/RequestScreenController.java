package client.controllers;

import client.events.ConnectionClosedEvent;
import client.events.ResponseEvent;
import client.main.App;
import client.main.SimpleClient;
import entities.utils.communication.Request;
import entities.utils.communication.Request.RequestType;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

/**
 * Base for screens that send requests: one request at a time, the screen is busy until it is answered.
 */
public abstract class RequestScreenController {
    @FXML
    protected Label messageLabel;

    private RequestType pending;

    @FXML
    public void initialize() {
        EventBus.getDefault().register(this);
    }

    //for subclasses
    protected abstract void setBusy(boolean busy);

    protected abstract void onSuccess(RequestType operation, Object data);

    protected void send(RequestType operation, Object data) {
        if (pending != null) {
            return;
        }
        showMessage("");
        pending = operation;
        setBusy(true);
        try {
            SimpleClient.getClient().sendToServer(new Request(data, operation));
        } catch (IOException e) {
            e.printStackTrace();
            finish();
            showConnectionLost();
        }
    }

    protected void showMessage(String message) {
        messageLabel.setText(message);
    }

    protected void goTo(String fxml) {
        try {
            App.setRoot(fxml);
            EventBus.getDefault().unregister(this);
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("The screen could not be opened");
        }
    }

    //events, arrive on the network thread
    @Subscribe
    public void onResponse(ResponseEvent event) {
        Platform.runLater(() -> {
            Request response = event.getResponse();
            if (pending == null || response.getOperation() != pending) {
                return;
            }
            finish();
            if (response.isSuccess()) {
                onSuccess(response.getOperation(), response.getData());
            } else {
                showMessage(response.getErrorMessage());
            }
        });
    }

    @Subscribe
    public void onConnectionClosed(ConnectionClosedEvent event) {
        Platform.runLater(() -> {
            finish();
            showConnectionLost();
        });
    }

    //helper funcs
    private void finish() {
        pending = null;
        setBusy(false);
    }

    private void showConnectionLost() {
        showMessage("No connection to the server, please restart the application");
    }
}
