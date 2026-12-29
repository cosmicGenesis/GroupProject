package client.controllers.AdminViews;

import client.controllers.RequestScreenController;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.DecideProposalRequest;
import entities.utils.communication.payloads.responses.ProposalInfo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

// shown in a popup window, opened by ProposalsController
public class ReviewProposalController extends RequestScreenController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private Pane buttons;
    @FXML
    private Label titleLabel;
    @FXML
    private Label orderLabel;
    @FXML
    private Label proposerLabel;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private TextArea warningArea;
    @FXML
    private Label discountLabel;

    private ProposalInfo proposal;
    private boolean submitted = false;

    public void setProposal(ProposalInfo proposal) {
        this.proposal = proposal;
        titleLabel.setText("Complaint " + proposal.getComplaintId() + ": " + proposal.getClientName()
                + " about " + proposal.getSupplierName());
        orderLabel.setText("Service date: " + proposal.getServiceDate().format(DATE_FORMAT)
                + ", price: " + proposal.getPrice());
        proposerLabel.setText("Proposed by: " + proposal.getProposerName());
        descriptionArea.setText(proposal.getComplaintDescription());
        warningArea.setText(proposal.isHasWarning() ? proposal.getWarningText() : "No warning");
        discountLabel.setText("Discount for the client: " + (proposal.isHasDiscount()
                ? new DecimalFormat("0.##%").format(proposal.getDiscountFactor())
                : "none"));
    }

    // true once a request was sent, even if the window was closed before the answer
    public boolean isSubmitted() {
        return submitted;
    }

    @FXML
    void approve(ActionEvent event) {
        decide(true);
    }

    @FXML
    void reject(ActionEvent event) {
        decide(false);
    }

    @FXML
    void cancel(ActionEvent event) {
        close();
    }

    @Override
    protected void setBusy(boolean busy) {
        buttons.setDisable(busy);
    }

    @Override
    protected void onSuccess(RequestType operation, Object data) {
        close();
    }

    //helper funcs
    private void decide(boolean approved) {
        submitted = true;
        send(RequestType.DECIDE_PROPOSAL, new DecideProposalRequest(proposal.getId(), approved));
    }

    private void close() {
        ((Stage) buttons.getScene().getWindow()).close();
    }
}
