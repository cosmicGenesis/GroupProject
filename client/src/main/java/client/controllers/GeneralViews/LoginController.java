package client.controllers.GeneralViews;

import client.controllers.RequestScreenController;
import client.main.CurrentUser;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.LoginRequest;
import entities.utils.communication.payloads.responses.UserInfo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class LoginController extends RequestScreenController {
    @FXML
    private Pane form;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    @FXML
    void login(ActionEvent event) {
        // the registration rules aren't checked here, they may change after an account was created
        if (usernameField.getText().trim().isEmpty() || passwordField.getText().isEmpty()) {
            showMessage("Username and password are required");
            return;
        }
        LoginRequest request = new LoginRequest(usernameField.getText(), passwordField.getText());
        passwordField.clear();
        send(RequestType.LOGIN, request);
    }

    @FXML
    void goBack(ActionEvent event) {
        goTo("/GeneralViews/mainScreen");
    }

    @Override
    protected void setBusy(boolean busy) {
        form.setDisable(busy);
    }

    @Override
    protected void onSuccess(RequestType operation, Object data) {
        CurrentUser.set((UserInfo) data);
        goTo("/GeneralViews/mainScreen");
    }
}
