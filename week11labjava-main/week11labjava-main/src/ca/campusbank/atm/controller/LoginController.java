package ca.campusbank.atm.controller;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.AtmService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Optional;

public class LoginController {
    private final Stage stage;
    private final AtmService atmService = new AtmService();
    private final TextField accountNumberField = new TextField();
    private final PasswordField pinField = new PasswordField();
    private final Button loginButton = new Button("Login");
    private final Label statusLabel = new Label();
    private final ProgressIndicator progress = new ProgressIndicator();
    private final BorderPane root = new BorderPane();

    public LoginController(Stage stage) {
        this.stage = stage;
        buildView();
    }

    public Node getView() { return root; }

    private void buildView() {
        Label title = new Label("Campus Bank ATM");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(12);
        fields.setAlignment(Pos.CENTER);
        fields.add(new Label("Account number:"), 0, 0);
        fields.add(accountNumberField, 1, 0);
        fields.add(new Label("PIN:"), 0, 1);
        fields.add(pinField, 1, 1);

        accountNumberField.setPrefWidth(220);
        pinField.setPrefWidth(220);
        loginButton.setDefaultButton(true);

        progress.setVisible(false);
        progress.setPrefSize(24, 24);

        HBox actionRow = new HBox(12, loginButton, progress);
        actionRow.setAlignment(Pos.CENTER);

        statusLabel.setWrapText(true);
        statusLabel.setAlignment(Pos.CENTER);

        VBox content = new VBox(20, title, fields, actionRow, statusLabel);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));
        root.setCenter(content);

        loginButton.setOnAction(event -> authenticate());
    }

    private void authenticate() {
        String accountNumber = accountNumberField.getText().trim();
        String pin = pinField.getText();

        if (accountNumber.isEmpty()) {
            statusLabel.setText("Enter an account number.");
            return;
        }
        if (pin.isEmpty()) {
            statusLabel.setText("Enter a PIN.");
            return;
        }

        loginButton.setDisable(true);
        progress.setVisible(true);
        statusLabel.setText("Processing login...");

        Task<Optional<Account>> loginTask = new Task<>() {
            @Override
            protected Optional<Account> call() throws Exception {
                return atmService.login(accountNumber, pin);
            }
        };

        loginTask.setOnSucceeded(event -> {
            loginButton.setDisable(false);
            progress.setVisible(false);

            Optional<Account> result = loginTask.getValue();
            if (result.isPresent()) {
                statusLabel.setText("Login successful.");
                Platform.runLater(() -> openDashboard(result.get()));
            } else {
                statusLabel.setText("Invalid account number or PIN.");
            }
        });

        loginTask.setOnFailed(event -> {
            loginButton.setDisable(false);
            progress.setVisible(false);
            Throwable exception = loginTask.getException();
            statusLabel.setText(exception == null
                    ? "Login failed. Check the database connection."
                    : "Login failed: " + exception.getMessage());
        });

        Thread thread = new Thread(loginTask, "campus-atm-login");
        thread.setDaemon(true);
        thread.start();
    }

    private void openDashboard(Account account) {
        DashboardController dashboard =
                new DashboardController(stage, account);
        stage.setScene(new javafx.scene.Scene((Parent) dashboard.getView(), 760, 620));
        stage.setTitle("Campus Bank ATM - " + account.getMaskedAccountNumber());
    }
}
