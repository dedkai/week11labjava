package ca.campusbank.atm.dao;

import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.PinHasher;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class AccountDao {
    public Optional<Account> authenticate(String accountNumber, String pin)
            throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, pin_hash, balance "
                + "FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();

                String storedHash = result.getString("pin_hash");
                String suppliedHash = PinHasher.hashPin(pin);

                if (!storedHash.equals(suppliedHash)) return Optional.empty();

                return Optional.of(new Account(
                        result.getInt("account_id"),
                        result.getString("account_number"),
                        result.getString("customer_name"),
                        result.getBigDecimal("balance")));
            }
        }
    }

    public Optional<Account> findById(int accountId) throws SQLException {
        String sql = "SELECT account_id, account_number, customer_name, balance "
                + "FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                return Optional.of(new Account(
                        result.getInt("account_id"),
                        result.getString("account_number"),
                        result.getString("customer_name"),
                        result.getBigDecimal("balance")));
            }
        }
    }

    public BigDecimal processTransaction(int accountId, BigDecimal amount,
                                         String transactionType)
            throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (!transactionType.equals("DEPOSIT")
                && !transactionType.equals("WITHDRAWAL")) {
            throw new IllegalArgumentException("Invalid transaction type.");
        }

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            String lockSql = "SELECT balance FROM accounts "
                    + "WHERE account_id = ? FOR UPDATE";
            BigDecimal currentBalance;

            try (PreparedStatement lockStatement =
                         connection.prepareStatement(lockSql)) {
                lockStatement.setInt(1, accountId);

                try (ResultSet result = lockStatement.executeQuery()) {
                    if (!result.next()) {
                        throw new IllegalArgumentException("Account was not found.");
                    }
                    currentBalance = result.getBigDecimal("balance");
                }
            }

            BigDecimal newBalance;
            if (transactionType.equals("DEPOSIT")) {
                newBalance = currentBalance.add(amount);
            } else {
                if (amount.compareTo(currentBalance) > 0) {
                    throw new IllegalArgumentException("Insufficient funds.");
                }
                newBalance = currentBalance.subtract(amount);
            }

            String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSql)) {
                updateStatement.setBigDecimal(1, newBalance);
                updateStatement.setInt(2, accountId);
                if (updateStatement.executeUpdate() != 1) {
                    throw new SQLException("Unable to update account balance.");
                }
            }

            String insertSql = "INSERT INTO transactions "
                    + "(account_id, transaction_type, amount, balance_after) "
                    + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStatement =
                         connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, accountId);
                insertStatement.setString(2, transactionType);
                insertStatement.setBigDecimal(3, amount);
                insertStatement.setBigDecimal(4, newBalance);
                if (insertStatement.executeUpdate() != 1) {
                    throw new SQLException("Unable to insert transaction history.");
                }
            }

            connection.commit();
            return newBalance;

        } catch (SQLException | RuntimeException exception) {
            if (connection != null) {
                try { connection.rollback(); }
                catch (SQLException rollbackException) {
                    rollbackException.addSuppressed(exception);
                }
            }
            throw exception;

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
