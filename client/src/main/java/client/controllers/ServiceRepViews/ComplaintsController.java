package client.controllers.ServiceRepViews;

import client.controllers.RequestScreenController;
import entities.data.feedback.complaints.Complaint.ComplaintStatus;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.responses.ComplaintInfo;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ComplaintsController extends RequestScreenController {
    private static final String ALL = "All";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private Pane content;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private TableView<ComplaintInfo> table;
    @FXML
    private TableColumn<ComplaintInfo, String> dateColumn;
    @FXML
    private Button proposeButton;

    private List<ComplaintInfo> complaints = new ArrayList<>();

    @Override
    @FXML
    public void initialize() {
        super.initialize();
        statusFilter.getItems().add(ALL);
        for (ComplaintStatus status : ComplaintStatus.values()) {
            statusFilter.getItems().add(status.name());
        }
        statusFilter.setValue(ALL);

        // the other columns are defined in the fxml
        dateColumn.setCellValueFactory(row ->
                new SimpleStringProperty(row.getValue().getServiceDate().format(DATE_FORMAT)));
        // only a pending complaint can get a proposal
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) ->
                proposeButton.setDisable(selected == null || selected.getStatus() != ComplaintStatus.PENDING));
        loadComplaints();
    }

    @FXML
    void refresh(ActionEvent event) {
        loadComplaints();
    }

    @FXML
    void filter(ActionEvent event) {
        showComplaints();
    }

    @FXML
    void goBack(ActionEvent event) {
        goToPrevious();
    }

    @FXML
    void propose(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ServiceRepViews/proposeResolution.fxml"));
            Parent root = loader.load();
            ProposeResolutionController controller = loader.getController();
            controller.setComplaint(table.getSelectionModel().getSelectedItem());

            Stage popup = new Stage();
            popup.setTitle("Propose Resolution");
            popup.initOwner(table.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setScene(new Scene(root));
            // called however the popup is closed, including the X button
            popup.setOnHidden(e -> EventBus.getDefault().unregister(controller));
            popup.showAndWait();

            if (controller.isSubmitted()) {
                loadComplaints();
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

    // loading the complaints is the only request sent from this screen
    @Override
    @SuppressWarnings("unchecked")
    protected void onSuccess(RequestType operation, Object data) {
        complaints = (List<ComplaintInfo>) data;
        showComplaints();
    }

    //helper funcs
    private void loadComplaints() {
        send(RequestType.GET_COMPLAINTS, null);
    }

    private void showComplaints() {
        String status = statusFilter.getValue();
        List<ComplaintInfo> shown = new ArrayList<>();
        for (ComplaintInfo complaint : complaints) {
            if (status.equals(ALL) || status.equals(complaint.getStatus().name())) {
                shown.add(complaint);
            }
        }
        table.getItems().setAll(shown);
    }
}
