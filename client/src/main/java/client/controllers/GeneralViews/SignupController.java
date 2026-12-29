package client.controllers.GeneralViews;

import client.controllers.RequestScreenController;
import client.main.CurrentUser;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.RegisterClientRequest;
import entities.utils.communication.payloads.requests.RegisterRequest;
import entities.utils.communication.payloads.requests.RegisterSupplierRequest;
import entities.utils.communication.payloads.responses.UserInfo;
import entities.utils.validation.RegistrationValidator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class SignupController extends RequestScreenController {
    @FXML
    private Pane form;
    @FXML
    private RadioButton supplierRadio;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private TextField fullNameField;
    @FXML
    private Pane supplierBox;
    @FXML
    private TextArea detailsArea;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        supplierBox.visibleProperty().bind(supplierRadio.selectedProperty());
        supplierBox.managedProperty().bind(supplierRadio.selectedProperty());
    }

    @FXML
    void signup(ActionEvent event) {
        RegisterRequest request = supplierRadio.isSelected()
                ? new RegisterSupplierRequest(usernameField.getText(), passwordField.getText(),
                        fullNameField.getText(), detailsArea.getText())
                : new RegisterClientRequest(usernameField.getText(), passwordField.getText(),
                        fullNameField.getText());
        String error = RegistrationValidator.validate(request);
        if (error == null && !passwordField.getText().equals(confirmField.getText())) {
            error = "The passwords don't match";
        }
        if (error != null) {
            showMessage(error);
            return;
        }
        send(RequestType.REGISTER, request);
    }

    @FXML
    void goBack(ActionEvent event) {
        goToPrevious();
    }

    @Override
    protected void setBusy(boolean busy) {
        form.setDisable(busy);
    }

    // registering also logs in
    @Override
    protected void onSuccess(RequestType operation, Object data) {
        UserInfo user = (UserInfo) data;
        CurrentUser.set(user);
        if (user.getRole() == UserInfo.UserRole.SUPPLIER) {
            resetTo("/SupplierViews/supplierProfile", "My Profile");
        } else {
            resetTo("/GeneralViews/mainScreen", "Main Screen");
        }
    }
}
