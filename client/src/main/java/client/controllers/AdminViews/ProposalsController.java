package client.controllers.AdminViews;

import client.controllers.RequestScreenController;
import entities.data.feedback.complaints.ComplaintHandlingProposal.ProposalStatus;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.responses.ProposalInfo;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ProposalsController extends RequestScreenController {
    private static final String ALL = "All";

    @FXML
    private Pane content;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private TableView<ProposalInfo> table;
    @FXML
    private TableColumn<ProposalInfo, String> resolutionColumn;
    @FXML
    private Button reviewButton;

    private List<ProposalInfo> proposals = new ArrayList<>();

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        statusFilter.getItems().add(ALL);
        for (ProposalStatus status : ProposalStatus.values()) {
            statusFilter.getItems().add(status.name());
        }
        statusFilter.setValue(ALL);

        // the other columns are defined in the fxml
        resolutionColumn.setCellValueFactory(row -> new SimpleStringProperty(getSummary(row.getValue())));
        // only a pending proposal can be decided
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) ->
                reviewButton.setDisable(selected == null || selected.getStatus() != ProposalStatus.PENDING));
        loadProposals();
    }

    @FXML
    void refresh(ActionEvent event) {
        loadProposals();
    }

    @FXML
    void filter(ActionEvent event) {
        showProposals();
    }

    @FXML
    void goBack(ActionEvent event) {
        goToPrevious();
    }

    @FXML
    void review(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/AdminViews/reviewProposal.fxml"));
            Parent root = loader.load();
            ReviewProposalController controller = loader.getController();
            controller.setProposal(table.getSelectionModel().getSelectedItem());

            Stage popup = new Stage();
            popup.setTitle("Review Proposal");
            popup.initOwner(table.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setScene(new Scene(root));
            // called however the popup is closed, including the X button
            popup.setOnHidden(e -> EventBus.getDefault().unregister(controller));
            popup.showAndWait();

            if (controller.isSubmitted()) {
                loadProposals();
            }
        } catch (IOException e) {
            e.printStackTrace();
            showMessage("The window could not be opened");
        }
    }

    @Override
    protected void setBusy(boolean busy) {
        content.setDisable(busy);
    }

    // loading the proposals is the only request sent from this screen
    @Override
    @SuppressWarnings("unchecked")
    protected void onSuccess(RequestType operation, Object data) {
        proposals = (List<ProposalInfo>) data;
        showProposals();
    }

    //helper funcs
    private void loadProposals() {
        send(RequestType.GET_PROPOSALS, null);
    }

    private void showProposals() {
        String status = statusFilter.getValue();
        List<ProposalInfo> shown = new ArrayList<>();
        for (ProposalInfo proposal : proposals) {
            if (status.equals(ALL) || status.equals(proposal.getStatus().name())) {
                shown.add(proposal);
            }
        }
        table.getItems().setAll(shown);
    }

    // for example "Warning, 10% discount"
    private String getSummary(ProposalInfo proposal) {
        List<String> parts = new ArrayList<>();
        if (proposal.isHasWarning()) {
            parts.add("Warning");
        }
        if (proposal.isHasDiscount()) {
            parts.add(new DecimalFormat("0.##%").format(proposal.getDiscountFactor()) + " discount");
        }
        return String.join(", ", parts);
    }
}
