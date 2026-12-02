package ca.campusbank.atm.model;

import javafx.beans.property.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {
    private final LongProperty transactionId = new SimpleLongProperty();
    private final StringProperty transactionType = new SimpleStringProperty();
    private final ObjectProperty<BigDecimal> amount = new SimpleObjectProperty<>();
    private final ObjectProperty<BigDecimal> balanceAfter = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> transactionTime = new SimpleObjectProperty<>();

    public BankTransaction(long transactionId, String transactionType,
                           BigDecimal amount, BigDecimal balanceAfter,
                           LocalDateTime transactionTime) {
        setTransactionId(transactionId);
        setTransactionType(transactionType);
        setAmount(amount);
        setBalanceAfter(balanceAfter);
        setTransactionTime(transactionTime);
    }

    public long getTransactionId() { return transactionId.get(); }
    public void setTransactionId(long value) { transactionId.set(value); }
    public LongProperty transactionIdProperty() { return transactionId; }

    public String getTransactionType() { return transactionType.get(); }
    public void setTransactionType(String value) { transactionType.set(value); }
    public StringProperty transactionTypeProperty() { return transactionType; }

    public BigDecimal getAmount() { return amount.get(); }
    public void setAmount(BigDecimal value) { amount.set(value); }
    public ObjectProperty<BigDecimal> amountProperty() { return amount; }

    public BigDecimal getBalanceAfter() { return balanceAfter.get(); }
    public void setBalanceAfter(BigDecimal value) { balanceAfter.set(value); }
    public ObjectProperty<BigDecimal> balanceAfterProperty() { return balanceAfter; }

    public LocalDateTime getTransactionTime() { return transactionTime.get(); }
    public void setTransactionTime(LocalDateTime value) { transactionTime.set(value); }
    public ObjectProperty<LocalDateTime> transactionTimeProperty() { return transactionTime; }
}
