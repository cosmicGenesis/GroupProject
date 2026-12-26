package client.controllers.GeneralViews;

import client.events.LoginResponseEvent;
import client.main.SimpleClient;
import client.threads.CountdownTask;
import client.utils.ScreenManager;
import entities.data.users.User;
import entities.utils.communication.payloads.requests.LoginRequest;
import entities.utils.communication.payloads.responses.LoginResponse;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import entities.utils.communication.Request;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import javafx.scene.control.ProgressIndicator;

import java.io.IOException;

public class LoginController {

    @FXML
    private Label errorTextField;

    @FXML
    private Button loginBtn;

    @FXML
    private TextField passwordField;

    @FXML
    private TextField unameField;

    private ProgressIndicator spinner;
    private String defaultBtnText;

    // client events
    @FXML
    void goBack(ActionEvent event) throws IOException {
        ScreenManager.goBack();
    }

    @FXML
    void login(ActionEvent event) throws IOException {
        String uname = unameField.getText();
        String pass = passwordField.getText();

        //check fields not empty
        if(uname.isEmpty() || pass.isEmpty()) {
            errorTextField.setText("Please fill all fields");
        }

        //lock button
        startLoading();

        //prepare request for server
        LoginRequest loginData = new LoginRequest(uname,pass);
        Request loginReq = new Request(loginData,Request.RequestType.LOGIN);
        SimpleClient.getClient().sendRequest(loginReq);
    }

    //response event
    @Subscribe
    public void onLoginResponseEvent(LoginResponseEvent response) {
        Platform.runLater(() -> {
            LoginResponse res = response.getResponse();
            boolean releaseBtn = false;

            switch (res.getStatus()) {
                case SUCCESS:
                    errorTextField.setText("");
                    releaseBtn = true;
                    navigateToMenu(res.getUser());
                    break;
                case BLOCKED:
                case INVALID_CREDENTIALS:
                    releaseBtn = true;
                    errorTextField.setText(response.getResponse().getMessage());
                    break;
                case LOCKED_OUT:
                    runThread(new CountdownTask(this,res.getLockoutSeconds()));
                    break;
            }
            stopLoading();
            loginBtn.setDisable(!releaseBtn);
        });
    }

    public void navigateToMenu(User u) {

    }

    // helpers
    private void runThread(Runnable task) {
        Thread newThread = new Thread(task);
        newThread.setDaemon(true);
        newThread.start();
    }

    public void updateBlockTime(int seconds) {
        errorTextField.setText("User blocked, " + seconds + " seconds left");
    }

    public void releaseBlock() {
        errorTextField.setText("");
        loginBtn.setDisable(false);
    }

    private void startLoading() {
        errorTextField.setText("");
        loginBtn.setDisable(true);
        loginBtn.setGraphic(spinner);
        loginBtn.setText("Logging in..."); // use "" instead if your button is narrow
    }

    private void stopLoading() {
        loginBtn.setGraphic(null);
        loginBtn.setText(defaultBtnText);
    }

    // init
    @FXML
    void initialize() {
        EventBus.getDefault().register(this);
        defaultBtnText = loginBtn.getText();
        spinner = new ProgressIndicator(ProgressIndicator.INDETERMINATE_PROGRESS);
        spinner.setPrefSize(16, 16);
        spinner.setMaxSize(16, 16);
    }
}