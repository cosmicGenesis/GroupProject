package client.controllers.GeneralViews;

import client.controllers.RequestScreenController;
import client.main.CurrentUser;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.responses.UserInfo;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class MainScreenController extends RequestScreenController {
    @FXML
    private Pane buttons;
    @FXML
    private Label userLabel;
    @FXML
    private Button loginButton;
    @FXML
    private Button signupButton;
    @FXML
    private Button profileButton;
    @FXML
    private Button complaintsButton;
    @FXML
    private Button proposalsButton;
    @FXML
    private Button logoutButton;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        showUser();
    }

    private void showUser() {
        UserInfo user = CurrentUser.get();
        userLabel.setText(user == null ? "" : "Logged in as " + user.getUsername());
        setShown(userLabel, user != null);
        setShown(loginButton, user == null);
        setShown(signupButton, user == null);
        setShown(profileButton, user != null && user.getRole() == UserInfo.UserRole.SUPPLIER);
        setShown(complaintsButton, user != null && user.getRole() == UserInfo.UserRole.CUSTOMER_SERVICE_REP);
        setShown(proposalsButton, user != null && user.getRole() == UserInfo.UserRole.SYSTEM_ADMIN);
        setShown(logoutButton, user != null);
    }

    @FXML
    void gotoCatalogue(ActionEvent event) {
        System.out.print("test");
    }

    @FXML
    void gotoLogin(ActionEvent event) {
        goTo("/GeneralViews/login", "Login");
    }

    @FXML
    void gotoSignup(ActionEvent event) {
        goTo("/GeneralViews/signup", "Signup");
    }

    @FXML
    void gotoProfile(ActionEvent event) {
        goTo("/SupplierViews/supplierProfile", "My Profile");
    }

    @FXML
    void gotoComplaints(ActionEvent event) {
        goTo("/ServiceRepViews/complaints", "Complaints");
    }

    @FXML
    void gotoProposals(ActionEvent event) {
        goTo("/AdminViews/proposals", "Proposals");
    }

    @FXML
    void logout(ActionEvent event) {
        send(RequestType.LOGOUT, null);
    }

    @Override
    protected void setBusy(boolean busy) {
        buttons.setDisable(busy);
    }

    // logout is the only request sent from this screen
    @Override
    protected void onSuccess(RequestType operation, Object data) {
        CurrentUser.set(null);
        showUser();
    }

    //helper funcs
    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
