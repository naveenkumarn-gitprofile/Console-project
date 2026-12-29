package com.banking.service;

import com.banking.constants.AccountStatus;
import com.banking.constants.EntryType;
import com.banking.constants.TransactionStatus;
import com.banking.constants.TransactionType;
import com.banking.dao.AccountDao;
import com.banking.dao.BankTransactionDao;
import com.banking.dao.TransactionAuditDao;
import com.banking.dao.TransactionEntryDao;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidTransactionException;
import com.banking.model.Account;
import com.banking.model.BankTransaction;
import com.banking.model.TransactionAudit;
import com.banking.model.TransactionEntry;
import com.banking.util.DatabaseConnection;
import com.banking.util.ReferenceNumberUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TransactionService {

	private final AccountDao accountDao;
	private final BankTransactionDao bankTransactionDao;
	private final TransactionEntryDao transactionEntryDao;
	private final TransactionAuditDao transactionAuditDao;

	public TransactionService(AccountDao accountDao, BankTransactionDao bankTransactionDao,
			TransactionEntryDao transactionEntryDao, TransactionAuditDao transactionAuditDao) {

		this.accountDao = accountDao;
		this.bankTransactionDao = bankTransactionDao;
		this.transactionEntryDao = transactionEntryDao;
		this.transactionAuditDao = transactionAuditDao;
	}

	// Deposit money into an account
	public BankTransaction deposit(Long accountId, Long initiatedBy, BigDecimal amount) throws SQLException {

		validateTransaction(accountId, initiatedBy, amount);

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				Account account = getLockedAccount(connection, accountId);
				validateActiveAccount(account);

				BigDecimal updatedBalance = account.getBalance().add(amount);

				BankTransaction transaction = createTransaction(initiatedBy, TransactionType.DEPOSIT, amount, "Cash deposit");

				transaction = bankTransactionDao.save(connection, transaction);

				accountDao.updateBalance(connection, accountId, updatedBalance);

				saveEntry(connection, transaction.getTransactionId(), accountId, EntryType.CREDIT, amount);

				completeTransaction(connection, transaction, initiatedBy);

				connection.commit();

				return transaction;

			} catch (SQLException | RuntimeException exception) {
				connection.rollback();
				throw exception;
			}
		}
	}

	// Withdraw money from an account
	public BankTransaction withdraw(Long accountId, Long initiatedBy, BigDecimal amount) throws SQLException {

		validateTransaction(accountId, initiatedBy, amount);

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				Account account = getLockedAccount(connection, accountId);
				validateActiveAccount(account);
				validateSufficientBalance(account, amount);

				BigDecimal updatedBalance = account.getBalance().subtract(amount);

				BankTransaction transaction = createTransaction(initiatedBy, TransactionType.WITHDRAWAL, amount,
						"Cash withdrawal");

				transaction = bankTransactionDao.save(connection, transaction);

				accountDao.updateBalance(connection, accountId, updatedBalance);

				saveEntry(connection, transaction.getTransactionId(), accountId, EntryType.DEBIT, amount);

				completeTransaction(connection, transaction, initiatedBy);

				connection.commit();

				return transaction;

			} catch (SQLException | RuntimeException exception) {
				connection.rollback();
				throw exception;
			}
		}
	}

	// Transfer money between two accounts
	public BankTransaction transfer(Long sourceAccountId, Long destinationAccountId, Long initiatedBy, BigDecimal amount)
			throws SQLException {

		validateTransaction(sourceAccountId, initiatedBy, amount);

		if (destinationAccountId == null || destinationAccountId <= 0) {
			throw new InvalidTransactionException("Invalid destination account ID");
		}

		if (sourceAccountId.equals(destinationAccountId)) {
			throw new InvalidTransactionException("Source and destination accounts cannot be the same");
		}

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				// Lock accounts in ID order to reduce deadlock risk.
				Long firstId = Math.min(sourceAccountId, destinationAccountId);
				Long secondId = Math.max(sourceAccountId, destinationAccountId);

				Account firstAccount = getLockedAccount(connection, firstId);
				Account secondAccount = getLockedAccount(connection, secondId);

				Account sourceAccount = sourceAccountId.equals(firstId) ? firstAccount : secondAccount;

				Account destinationAccount = destinationAccountId.equals(firstId) ? firstAccount : secondAccount;

				validateActiveAccount(sourceAccount);
				validateActiveAccount(destinationAccount);
				validateSufficientBalance(sourceAccount, amount);

				BigDecimal sourceBalance = sourceAccount.getBalance().subtract(amount);

				BigDecimal destinationBalance = destinationAccount.getBalance().add(amount);

				BankTransaction transaction = createTransaction(initiatedBy, TransactionType.TRANSFER, amount, "Fund transfer");

				transaction = bankTransactionDao.save(connection, transaction);

				accountDao.updateBalance(connection, sourceAccountId, sourceBalance);

				accountDao.updateBalance(connection, destinationAccountId, destinationBalance);

				// Debit entry for source account.
				saveEntry(connection, transaction.getTransactionId(), sourceAccountId, EntryType.DEBIT, amount);

				// Credit entry for destination account.
				saveEntry(connection, transaction.getTransactionId(), destinationAccountId, EntryType.CREDIT, amount);

				completeTransaction(connection, transaction, initiatedBy);

				connection.commit();

				return transaction;

			} catch (SQLException | RuntimeException exception) {
				connection.rollback();
				throw exception;
			}
		}
	}

	private Account getLockedAccount(Connection connection, Long accountId) throws SQLException {

		Optional<Account> optionalAccount = accountDao.findByIdForUpdate(connection, accountId);

		return optionalAccount.orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
	}

	private void validateActiveAccount(Account account) {

		if (account.getStatus() != AccountStatus.ACTIVE) {
			throw new InvalidTransactionException("Account is not active: " + account.getAccountNumber());
		}
	}

	private void validateSufficientBalance(Account account, BigDecimal amount) {

		if (account.getBalance().compareTo(amount) < 0) {
			throw new InsufficientBalanceException("Insufficient balance in account: " + account.getAccountNumber());
		}
	}

	private void validateTransaction(Long accountId, Long initiatedBy, BigDecimal amount) {

		if (accountId == null || accountId <= 0) {
			throw new InvalidTransactionException("Invalid account ID");
		}

		if (initiatedBy == null || initiatedBy <= 0) {
			throw new InvalidTransactionException("Invalid initiating user ID");
		}

		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new InvalidTransactionException("Transaction amount must be greater than zero");
		}
	}

	private BankTransaction createTransaction(Long initiatedBy, TransactionType transactionType, BigDecimal amount,
			String description) {

		BankTransaction transaction = new BankTransaction();

		transaction.setInitiatedBy(initiatedBy);
		transaction.setReferenceNumber(ReferenceNumberUtil.generateTransactionReference());
		transaction.setTransactionType(transactionType);
		transaction.setAmount(amount);
		transaction.setStatus(TransactionStatus.PENDING);
		transaction.setDescription(description);

		return transaction;
	}

	private void saveEntry(Connection connection, Long transactionId, Long accountId, EntryType entryType,
			BigDecimal amount) throws SQLException {

		TransactionEntry entry = new TransactionEntry();

		entry.setTransactionId(transactionId);
		entry.setAccountId(accountId);
		entry.setEntryType(entryType);
		entry.setAmount(amount);

		transactionEntryDao.save(connection, entry);
	}

	private void completeTransaction(Connection connection, BankTransaction transaction, Long initiatedBy)
			throws SQLException {

		bankTransactionDao.updateStatus(connection, transaction.getTransactionId(), TransactionStatus.SUCCESS);

		transaction.setStatus(TransactionStatus.SUCCESS);

		TransactionAudit audit = new TransactionAudit();

		audit.setTransactionId(transaction.getTransactionId());
		audit.setAction("TRANSACTION_COMPLETED");
		audit.setOldStatus(TransactionStatus.PENDING.name());
		audit.setNewStatus(TransactionStatus.SUCCESS.name());
		audit.setChangedBy(initiatedBy);
		audit.setRemarks("Transaction completed successfully");

		transactionAuditDao.save(connection, audit);
	}
	
	// Retrieve transaction details using reference number
	public Optional<BankTransaction> getTransactionByReferenceNumber(String referenceNumber) throws SQLException {

		if (referenceNumber == null || referenceNumber.isBlank()) {
			throw new InvalidTransactionException("Reference number is required");
		}

		return bankTransactionDao.findByReferenceNumber(referenceNumber.trim());
	}

	// Retrieve all transactions initiated by a user
	public List<BankTransaction> getTransactionHistory(Long userId) throws SQLException {

		if (userId == null || userId <= 0) {
			throw new InvalidTransactionException("Invalid user ID");
		}

		return bankTransactionDao.findByInitiatedBy(userId);
	}

	// Retrieve all transactions for a specific account
	public List<BankTransaction> getAccountTransactionHistory(Long accountId) throws SQLException {

		if (accountId == null || accountId <= 0) {
			throw new InvalidTransactionException("Invalid account ID");
		}

		if (accountDao.findById(accountId).isEmpty()) {
			throw new AccountNotFoundException("Account not found: " + accountId);
		}

		return bankTransactionDao.findByAccountId(accountId);
	}

	// Retrieve account transactions within a date range (for account statements)
	public List<BankTransaction> getAccountTransactionHistory(Long accountId, LocalDateTime from, LocalDateTime to)
			throws SQLException {

		if (accountId == null || accountId <= 0) {
			throw new InvalidTransactionException("Invalid account ID");
		}

		if (from == null || to == null || from.isAfter(to)) {
			throw new InvalidTransactionException("Invalid date range for account statement");
		}

		if (accountDao.findById(accountId).isEmpty()) {
			throw new AccountNotFoundException("Account not found: " + accountId);
		}

		return bankTransactionDao.findByAccountIdAndDateRange(accountId, from, to);
	}

	// Retrieve ledger entries for a specific transaction
	public List<TransactionEntry> getTransactionEntries(Long transactionId) throws SQLException {

		if (transactionId == null || transactionId <= 0) {
			throw new InvalidTransactionException("Invalid transaction ID");
		}

		return transactionEntryDao.findByTransactionId(transactionId);
	}
}
