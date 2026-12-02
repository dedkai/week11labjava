package ca.campusbank.atm;

import ca.campusbank.atm.controller.LoginController;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        LoginController loginController = new LoginController(primaryStage);
        primaryStage.setTitle("Campus Bank ATM Simulator");
        primaryStage.setScene(new Scene((Parent) loginController.getView(), 520, 420));
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
