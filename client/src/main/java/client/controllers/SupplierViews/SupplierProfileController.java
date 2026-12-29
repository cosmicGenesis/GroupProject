package client.controllers.SupplierViews;

import client.controllers.RequestScreenController;
import client.main.CurrentUser;
import entities.data.users.Supplier.SupplierStatus;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.UpdateProfileRequest;
import entities.utils.communication.payloads.responses.UserInfo;
import entities.utils.validation.RegistrationValidator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class SupplierProfileController extends RequestScreenController {
    @FXML
    private Label statusLabel;
    @FXML
    private Pane content;
    @FXML
    private Pane previewBox;
    @FXML
    private Label nameLabel;
    @FXML
    private Label detailsLabel;
    @FXML
    private Pane editBox;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextArea detailsArea;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        showProfile(CurrentUser.get());
        // the status may have changed since the login
        send(RequestType.GET_PROFILE, null);
    }

    @FXML
    void edit(ActionEvent event) {
        UserInfo user = CurrentUser.get();
        fullNameField.setText(user.getFullName());
        detailsArea.setText(user.getDetails());
        showMessage("");
        setEditing(true);
    }

    @FXML
    void cancel(ActionEvent event) {
        showMessage("");
        setEditing(false);
    }

    @FXML
    void save(ActionEvent event) {
        UpdateProfileRequest request = new UpdateProfileRequest(fullNameField.getText(), detailsArea.getText());
        String error = RegistrationValidator.validate(request);
        if (error != null) {
            showMessage(error);
            return;
        }
        send(RequestType.UPDATE_PROFILE, request);
    }

    @FXML
    void goBack(ActionEvent event) {
        // the history is empty after a signup, so going back isn't always possible
        resetTo("/GeneralViews/mainScreen", "Main Screen");
    }

    @Override
    protected void setBusy(boolean busy) {
        content.setDisable(busy);
    }

    @Override
    protected void onSuccess(RequestType operation, Object data) {
        UserInfo user = (UserInfo) data;
        CurrentUser.set(user);
        showProfile(user);
        if (operation == RequestType.UPDATE_PROFILE) {
            showMessage("The profile was saved");
        }
    }

    //helper funcs
    private void showProfile(UserInfo user) {
        nameLabel.setText(user.getFullName());
        detailsLabel.setText(user.getDetails());
        statusLabel.setText(statusText(user.getSupplierStatus()));
        setEditing(false);
    }

    private void setEditing(boolean editing) {
        previewBox.setVisible(!editing);
        previewBox.setManaged(!editing);
        editBox.setVisible(editing);
        editBox.setManaged(editing);
    }

    private String statusText(SupplierStatus status) {
        if (status == SupplierStatus.APPROVED || status == SupplierStatus.PROMOTED) {
            return "Approved";
        }
        if (status == SupplierStatus.BLOCKED) {
            return "Blocked: you can't receive new orders";
        }
        return "Pending approval: this is a preview, customers can't see your profile yet";
    }
}
