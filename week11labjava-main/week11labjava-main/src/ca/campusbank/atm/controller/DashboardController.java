package ca.campusbank.atm.controller;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import ca.campusbank.atm.service.AtmService;
import ca.campusbank.atm.util.AmountValidator;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class DashboardController {
    private final Stage stage;
    private Account account;
    private final AtmService atmService = new AtmService();

    private final Label welcomeLabel = new Label();
    private final Label accountLabel = new Label();
    private final Label balanceLabel = new Label();
    private final Label statusLabel = new Label();
    private final TextField amountField = new TextField();
    private final Button withdrawButton = new Button("Withdraw");
    private final Button depositButton = new Button("Deposit");
    private final Button refreshButton = new Button("Refresh Balance");
    private final Button historyButton = new Button("Transaction History");
    private final Button logoutButton = new Button("Logout");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final TableView<BankTransaction> transactionTable = new TableView<>();
    private final BorderPane root = new BorderPane();

    public DashboardController(Stage stage, Account account) {
        this.stage = stage;
        this.account = account;
        buildView();
        loadHistory();
    }

    public Node getView() { return root; }

    private void buildView() {
        welcomeLabel.setText("Welcome, " + account.getCustomerName());
        welcomeLabel.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");
        accountLabel.setText("Account: " + account.getMaskedAccountNumber());
        updateBalanceDisplay();

        VBox accountInfo = new VBox(8, welcomeLabel, accountLabel, balanceLabel);
        accountInfo.setPadding(new Insets(15));

        VBox topRight = new VBox(10, statusLabel, progress, logoutButton);
        topRight.setAlignment(Pos.TOP_RIGHT);
        topRight.setPadding(new Insets(15));

        progress.setPrefSize(24, 24);
        progress.setVisible(false);

        BorderPane top = new BorderPane();
        top.setLeft(accountInfo);
        top.setRight(topRight);
        root.setTop(top);

        amountField.setPromptText("Amount, for example 50.00");

        HBox actions = new HBox(10,
                new Label("Amount:"), amountField,
                withdrawButton, depositButton,
                refreshButton, historyButton);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10));

        transactionTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<BankTransaction, Long> idColumn =
                new TableColumn<>("Transaction ID");
        idColumn.setCellValueFactory(data ->
                data.getValue().transactionIdProperty().asObject());

        TableColumn<BankTransaction, String> typeColumn =
                new TableColumn<>("Type");
        typeColumn.setCellValueFactory(data ->
                data.getValue().transactionTypeProperty());

        TableColumn<BankTransaction, BigDecimal> amountColumn =
                new TableColumn<>("Amount");
        amountColumn.setCellValueFactory(data ->
                data.getValue().amountProperty());
        amountColumn.setCellFactory(column -> moneyCell());

        TableColumn<BankTransaction, BigDecimal> balanceColumn =
                new TableColumn<>("Balance After");
        balanceColumn.setCellValueFactory(data ->
                data.getValue().balanceAfterProperty());
        balanceColumn.setCellFactory(column -> moneyCell());

        TableColumn<BankTransaction, java.time.LocalDateTime> timeColumn =
                new TableColumn<>("Date / Time");
        timeColumn.setCellValueFactory(data ->
                data.getValue().transactionTimeProperty());
        timeColumn.setCellFactory(column ->
                new TableCell<>() {
                    @Override
                    protected void updateItem(java.time.LocalDateTime value, boolean empty) {
                        super.updateItem(value, empty);
                        setText(empty || value == null
                                ? null
                                : value.format(DateTimeFormatter
                                        .ofPattern("yyyy-MM-dd HH:mm:ss")));
                    }
                });

        transactionTable.getColumns().setAll(
                idColumn, timeColumn, typeColumn, amountColumn, balanceColumn);

        VBox center = new VBox(10, actions, transactionTable);
        center.setPadding(new Insets(15));
        root.setCenter(center);

        withdrawButton.setOnAction(event -> processTransaction("WITHDRAWAL"));
        depositButton.setOnAction(event -> processTransaction("DEPOSIT"));
        refreshButton.setOnAction(event -> refreshBalance());
        historyButton.setOnAction(event -> loadHistory());
        logoutButton.setOnAction(event -> logout());
    }

    private TableCell<BankTransaction, BigDecimal> moneyCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : formatMoney(value));
            }
        };
    }

    private void processTransaction(String transactionType) {
        BigDecimal amount;
        try {
            amount = AmountValidator.parse(amountField.getText());
        } catch (IllegalArgumentException exception) {
            statusLabel.setText("Failed: " + exception.getMessage());
            return;
        }

        setActionsDisabled(true);
        progress.setVisible(true);
        statusLabel.setText("Processing " + transactionType.toLowerCase() + "...");

        Task<BigDecimal> task = new Task<>() {
            @Override
            protected BigDecimal call() throws Exception {
                return atmService.processTransaction(
                        account.getAccountId(), amount, transactionType);
            }
        };

        task.setOnSucceeded(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);

            BigDecimal newBalance = task.getValue();
            account = new Account(account.getAccountId(),
                    account.getAccountNumber(), account.getCustomerName(),
                    newBalance);

            updateBalanceDisplay();
            amountField.clear();
            statusLabel.setText("Successful: " + transactionType + " completed.");
            loadHistory();
        });

        task.setOnFailed(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);
            Throwable exception = task.getException();
            String message = exception == null
                    ? "Unknown database error"
                    : exception.getMessage();
            statusLabel.setText("Failed: " + message);
        });

        startTask(task, "campus-atm-transaction");
    }

    private void refreshBalance() {
        setActionsDisabled(true);
        progress.setVisible(true);
        statusLabel.setText("Processing balance refresh...");

        Task<Optional<Account>> task = new Task<>() {
            @Override
            protected Optional<Account> call() throws Exception {
                return atmService.getAccount(account.getAccountId());
            }
        };

        task.setOnSucceeded(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);

            Optional<Account> result = task.getValue();
            if (result.isPresent()) {
                account = result.get();
                updateBalanceDisplay();
                statusLabel.setText("Successful: balance refreshed.");
            } else {
                statusLabel.setText("Failed: account was not found.");
            }
        });

        task.setOnFailed(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);
            statusLabel.setText("Failed to refresh balance.");
        });

        startTask(task, "campus-atm-refresh");
    }

    private void loadHistory() {
        setActionsDisabled(true);
        progress.setVisible(true);
        statusLabel.setText("Processing transaction history...");

        Task<List<BankTransaction>> task = new Task<>() {
            @Override
            protected List<BankTransaction> call() throws Exception {
                return atmService.getHistory(account.getAccountId());
            }
        };

        task.setOnSucceeded(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);
            transactionTable.setItems(FXCollections.observableArrayList(task.getValue()));
            statusLabel.setText("Successful: transaction history loaded.");
        });

        task.setOnFailed(event -> {
            setActionsDisabled(false);
            progress.setVisible(false);
            statusLabel.setText("Failed: unable to load transaction history.");
        });

        startTask(task, "campus-atm-history");
    }

    private void logout() {
        LoginController loginController = new LoginController(stage);
        stage.setScene(new javafx.scene.Scene((Parent) loginController.getView(), 520, 420));
        stage.setTitle("Campus Bank ATM Simulator");
        stage.setResizable(false);
    }

    private void setActionsDisabled(boolean disabled) {
        withdrawButton.setDisable(disabled);
        depositButton.setDisable(disabled);
        refreshButton.setDisable(disabled);
        historyButton.setDisable(disabled);
        amountField.setDisable(disabled);
    }

    private void updateBalanceDisplay() {
        balanceLabel.setText("Current balance: " + formatMoney(account.getBalance()));
    }

    private String formatMoney(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.CANADA).format(amount);
    }

    private void startTask(Task<?> task, String threadName) {
        Thread thread = new Thread(task, threadName);
        thread.setDaemon(true);
        thread.start();
    }
}
