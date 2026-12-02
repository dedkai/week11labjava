package ca.campusbank.atm.service;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.dao.TransactionDao;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class AtmService {
    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public Optional<Account> login(String accountNumber, String pin)
            throws SQLException {
        return accountDao.authenticate(accountNumber, pin);
    }

    public Optional<Account> getAccount(int accountId) throws SQLException {
        return accountDao.findById(accountId);
    }

    public BigDecimal processTransaction(int accountId, BigDecimal amount,
                                         String transactionType)
            throws SQLException {
        return accountDao.processTransaction(accountId, amount, transactionType);
    }

    public List<BankTransaction> getHistory(int accountId)
            throws SQLException {
        return transactionDao.findNewestFirst(accountId);
    }
}
