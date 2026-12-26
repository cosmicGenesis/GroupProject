package client.controllers.GeneralViews;

import client.main.App;
import client.utils.ScreenManager;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;

import java.io.IOException;

public class MainScreenController {
    @FXML
    void gotoCatalogue(ActionEvent event) {
        System.out.print("test");
    }

    @FXML
    void gotoLogin(ActionEvent event) throws IOException {
        ScreenManager.goToScreen("/GeneralViews/loginScreen","Login");
    }

    @FXML
    void gotoSignup(ActionEvent event) {

    }
}
