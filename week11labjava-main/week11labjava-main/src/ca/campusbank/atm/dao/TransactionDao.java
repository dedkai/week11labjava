package ca.campusbank.atm.dao;

import ca.campusbank.atm.model.BankTransaction;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {
    public List<BankTransaction> findNewestFirst(int accountId)
            throws SQLException {
        String sql = "SELECT transaction_id, transaction_type, amount, "
                + "balance_after, transaction_time FROM transactions "
                + "WHERE account_id = ? "
                + "ORDER BY transaction_time DESC, transaction_id DESC";

        List<BankTransaction> transactions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    LocalDateTime time = result
                            .getTimestamp("transaction_time")
                            .toLocalDateTime();

                    transactions.add(new BankTransaction(
                            result.getLong("transaction_id"),
                            result.getString("transaction_type"),
                            result.getBigDecimal("amount"),
                            result.getBigDecimal("balance_after"),
                            time));
                }
            }
        }
        return transactions;
    }
}
