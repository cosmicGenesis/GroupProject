package client.utils;

import client.main.App;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Stack;

public class ScreenManager {

    private static Stage stage;

    // Parallel stacks (LinkedList allows null titles/states; ArrayDeque does not)
    private static final Deque<String> prevFxmlStack = new LinkedList<>();
    private static final Deque<String> prevHeaderStack = new LinkedList<>();
    private static final Deque<Object> prevStateStack = new LinkedList<>();

    private static String currentFxml;
    private static Object currentController;
    private static Object currentState;

    public static void setStage(Stage newStage) {
        stage = newStage;
    }

    public static Object getCurrentState() {
        return currentState;
    }

    public static void setCurrentState(Object currentState) {
        ScreenManager.currentState = currentState;
    }

    //sets the current Scene as the previous scene
    public static void setAsPrev(Object prevState) {
        prevFxmlStack.push(currentFxml);
        prevHeaderStack.push(stage.getTitle());
        prevStateStack.push(prevState);
    }

    public static void goBack() throws IOException {
        if(!prevFxmlStack.isEmpty()) {
            String fxml = prevFxmlStack.peek();
            String title = prevHeaderStack.peek();
            Object state = prevStateStack.peek();

            //reload first, pop if success
            switchScreen(fxml, title, state, false,false);
            prevFxmlStack.pop();
            prevHeaderStack.pop();
            prevStateStack.pop();
        }
    }

    public static Object goToScreen(String fxmlSource, String title) throws IOException {
        return switchScreen(fxmlSource,title,null,true,false);
    }

    // Clears history before switching (use for Login -> Menu or Logout -> Login)
    public static Object resetTo(String fxmlSource, String title) throws IOException {
        return switchScreen(fxmlSource, title, null, false, true);
    }

    //general switch
    private static Object switchScreen(String fxmlSource, String title,
                                       Object incomingState, boolean pushCurrent,
                                       boolean clearHistory) throws IOException {
        Objects.requireNonNull(fxmlSource, "fxmlSource cannot be null");

        // save transmit data
        Object previousState = currentState;
        currentState = incomingState;

        Parent root = null;
        Object nextController = null;
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlSource + ".fxml"));
            root = loader.load();
            nextController = loader.getController();
        } catch (Exception e) {
            currentState = previousState;
            throw e;
        }

        if(pushCurrent && currentFxml != null) {
            setAsPrev(previousState);
        } else if (clearHistory) {
            clearHistory();
        }
        unregisterIfNeeded(currentController);

        //save current
        currentFxml = fxmlSource;
        currentController = nextController;
        stage.setTitle(title);

        //preform screen change
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root));
        } else {
            stage.getScene().setRoot(root);
        }
        stage.sizeToScene();

        return currentController;
    }

    //helpers
    public static void clearHistory() {
        prevFxmlStack.clear();
        prevHeaderStack.clear();
        prevStateStack.clear();
    }
    //unregisters a controller from the event bus
    private static void unregisterIfNeeded(Object controller) {
        if (controller != null && EventBus.getDefault().isRegistered(controller)) {
            EventBus.getDefault().unregister(controller);
        }
    }
}
