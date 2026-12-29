package client.controllers.ServiceRepViews;

import client.controllers.RequestScreenController;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.ProposeResolutionRequest;
import entities.utils.communication.payloads.responses.ComplaintInfo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

// shown in a popup window, opened by ComplaintsController
public class ProposeResolutionController extends RequestScreenController {
    @FXML
    private Pane form;
    @FXML
    private Label complaintLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private CheckBox warnBox;
    @FXML
    private TextArea warningArea;
    @FXML
    private CheckBox discountBox;
    @FXML
    private TextField discountField;

    private ComplaintInfo complaint;
    private boolean submitted = false;

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        // each field is enabled only when its checkbox is selected
        warningArea.disableProperty().bind(warnBox.selectedProperty().not());
        discountField.disableProperty().bind(discountBox.selectedProperty().not());
    }

    public void setComplaint(ComplaintInfo complaint) {
        this.complaint = complaint;
        complaintLabel.setText("Complaint " + complaint.getId() + ": " + complaint.getClientName()
                + " about " + complaint.getSupplierName());
        descriptionLabel.setText(complaint.getDescription());
    }

    // true once a request was sent, even if the window was closed before the answer
    public boolean isSubmitted() {
        return submitted;
    }

    @FXML
    void submit(ActionEvent event) {
        if (!warnBox.isSelected() && !discountBox.isSelected()) {
            showMessage("Choose at least one resolution");
            return;
        }
        String warning = warningArea.getText().trim();
        if (warnBox.isSelected() && (warning.isEmpty() || warning.length() > 1000)) {
            showMessage("The warning must be 1-1000 characters long");
            return;
        }
        double percent = 0;
        if (discountBox.isSelected()) {
            try {
                percent = Double.parseDouble(discountField.getText().trim());
            } catch (NumberFormatException e) {
                showMessage("The discount must be a number");
                return;
            }
            if (!(percent >= 1 && percent <= 100)) {
                showMessage("The discount must be between 1 and 100 percent");
                return;
            }
        }
        submitted = true;
        send(RequestType.PROPOSE_RESOLUTION, new ProposeResolutionRequest(complaint.getId(),
                warnBox.isSelected(), warning, discountBox.isSelected(), percent));
    }

    @FXML
    void cancel(ActionEvent event) {
        close();
    }

    @Override
    protected void setBusy(boolean busy) {
        form.setDisable(busy);
    }

    @Override
    protected void onSuccess(RequestType operation, Object data) {
        close();
    }

    //helper funcs
    private void close() {
        ((Stage) form.getScene().getWindow()).close();
    }
}
