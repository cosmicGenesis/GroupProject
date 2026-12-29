package client.controllers.GeneralViews;

import client.utils.ScreenManager;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;

import java.io.IOException;

public class MainScreenController {
    @FXML
    void gotoCatalogue(ActionEvent event) throws IOException {
        ScreenManager.goToScreen("/GeneralViews/supplierCatalogue","Catalogue");
    }

    @FXML
    void gotoLogin(ActionEvent event) {

    }

    @FXML
    void gotoSignup(ActionEvent event) {

    }
}
