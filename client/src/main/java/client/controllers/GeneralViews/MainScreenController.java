package client.controllers.GeneralViews;

import client.main.App;
import client.main.CurrentUser;
import entities.utils.communication.payloads.responses.UserInfo;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class MainScreenController {
    @FXML
    private Label userLabel;
    @FXML
    private Button loginButton;
    @FXML
    private Button signupButton;
    @FXML
    private Button profileButton;

    @FXML
    public void initialize() {
        UserInfo user = CurrentUser.get();
        userLabel.setText(user == null ? "" : "Logged in as " + user.getUsername());
        setShown(userLabel, user != null);
        setShown(loginButton, user == null);
        setShown(signupButton, user == null);
        setShown(profileButton, user != null && user.getRole() == UserInfo.UserRole.SUPPLIER);
    }

    @FXML
    void gotoCatalogue(ActionEvent event) {
        System.out.print("test");
    }

    @FXML
    void gotoLogin(ActionEvent event) {

    }

    @FXML
    void gotoSignup(ActionEvent event) throws IOException {
        App.setRoot("/GeneralViews/signup");
    }

    @FXML
    void gotoProfile(ActionEvent event) throws IOException {
        App.setRoot("/SupplierViews/supplierProfile");
    }

    //helper funcs
    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
