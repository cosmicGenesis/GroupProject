package client.threads;

import client.controllers.GeneralViews.LoginController;
import javafx.application.Platform;

public class CountdownTask implements Runnable{
    private LoginController controller;
    private int blockTime;

    public CountdownTask(LoginController controller,int blockTime) {
        this.controller = controller;
        this.blockTime = blockTime;
    }

    @Override
    public void run() {
        int secondsRemaining = this.blockTime;
        while (secondsRemaining > 0) {
            final int currCount = secondsRemaining;
            Platform.runLater(()-> {
                controller.updateBlockTime(currCount);
            });

            try {
                Thread.sleep(1000);
                secondsRemaining--;
            } catch (InterruptedException e) {
                break;
            }
        }

        Platform.runLater(()->{
            controller.releaseBlock();
        });
    }
}
