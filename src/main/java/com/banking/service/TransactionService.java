package com.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
	public BankTransaction deposit(String accountNumber, Long initiatedBy, BigDecimal amount) throws SQLException {

		validateTransaction(accountNumber, initiatedBy, amount);
		String normalizedAccountNumber = accountNumber.trim();

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				Account account = getLockedAccountByNumber(connection, normalizedAccountNumber);
				validateAccountOwnership(account, initiatedBy);
				validateActiveAccount(account);

				Long accountId = account.getAccountId();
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
	public BankTransaction withdraw(String accountNumber, Long initiatedBy, BigDecimal amount) throws SQLException {

		validateTransaction(accountNumber, initiatedBy, amount);
		String normalizedAccountNumber = accountNumber.trim();

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				Account account = getLockedAccountByNumber(connection, normalizedAccountNumber);
				validateActiveAccount(account);
				validateSufficientBalance(account, amount);

				Long accountId = account.getAccountId();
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
	public BankTransaction transfer(String sourceAccountNumber, String destinationAccountNumber, Long initiatedBy,
			BigDecimal amount) throws SQLException {

		validateTransaction(sourceAccountNumber, initiatedBy, amount);
		validateAccountNumber(destinationAccountNumber, "Invalid destination account number");

		String normalizedSource = sourceAccountNumber.trim();
		String normalizedDestination = destinationAccountNumber.trim();

		if (normalizedSource.equals(normalizedDestination)) {
			throw new InvalidTransactionException("Source and destination accounts cannot be the same");
		}

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				// Lock accounts in deterministic lexicographical order to prevent deadlocks
				boolean sourceFirst = normalizedSource.compareTo(normalizedDestination) < 0;
				String firstNumber = sourceFirst ? normalizedSource : normalizedDestination;
				String secondNumber = sourceFirst ? normalizedDestination : normalizedSource;

				Account firstAccount = getLockedAccountByNumber(connection, firstNumber);
				Account secondAccount = getLockedAccountByNumber(connection, secondNumber);

				Account sourceAccount = sourceFirst ? firstAccount : secondAccount;
				Account destinationAccount = sourceFirst ? secondAccount : firstAccount;

				validateAccountOwnership(sourceAccount, initiatedBy);
				validateActiveAccount(sourceAccount);
				validateActiveAccount(destinationAccount);
				validateSufficientBalance(sourceAccount, amount);

				Long sourceAccountId = sourceAccount.getAccountId();
				Long destinationAccountId = destinationAccount.getAccountId();

				BigDecimal sourceBalance = sourceAccount.getBalance().subtract(amount);
				BigDecimal destinationBalance = destinationAccount.getBalance().add(amount);

				BankTransaction transaction = createTransaction(initiatedBy, TransactionType.TRANSFER, amount, "Fund transfer");

				transaction = bankTransactionDao.save(connection, transaction);

				accountDao.updateBalance(connection, sourceAccountId, sourceBalance);
				accountDao.updateBalance(connection, destinationAccountId, destinationBalance);

				// Debit entry for source account
				saveEntry(connection, transaction.getTransactionId(), sourceAccountId, EntryType.DEBIT, amount);

				// Credit entry for destination account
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

	// Retrieve all transactions for a specific account
	public List<BankTransaction> getAccountTransactionHistory(String accountNumber, Long userId) throws SQLException {

		validateUserId(userId);
		Account account = getExistingAccountByNumber(accountNumber);
		validateAccountOwnership(account, userId);

		return bankTransactionDao.findByAccountId(account.getAccountId());
	}

	// Retrieve account transactions within a date range (for account statements)
	public List<BankTransaction> getAccountTransactionHistory(String accountNumber, Long userId, LocalDateTime from,
			LocalDateTime to) throws SQLException {

		validateUserId(userId);

		if (from == null || to == null || from.isAfter(to)) {
			throw new InvalidTransactionException("Invalid date range for account statement");
		}

		Account account = getExistingAccountByNumber(accountNumber);
		validateAccountOwnership(account, userId);

		return bankTransactionDao.findByAccountIdAndDateRange(account.getAccountId(), from, to);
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

		validateUserId(userId);
		return bankTransactionDao.findByInitiatedBy(userId);
	}

	// Retrieve ledger entries for a specific transaction
	public List<TransactionEntry> getTransactionEntries(Long transactionId) throws SQLException {

		if (transactionId == null || transactionId <= 0) {
			throw new InvalidTransactionException("Invalid transaction ID");
		}

		return transactionEntryDao.findByTransactionId(transactionId);
	}

	// --- Private Helper Methods ---

	private Account getExistingAccountByNumber(String accountNumber) throws SQLException {

		validateAccountNumber(accountNumber, "Invalid account number");
		String normalized = accountNumber.trim();

		return accountDao.findByAccountNumber(normalized)
				.orElseThrow(() -> new AccountNotFoundException("Account not found: " + normalized));
	}

	private Account getLockedAccountByNumber(Connection connection, String accountNumber) throws SQLException {

		Optional<Account> optionalAccount = accountDao.findByAccountNumberForUpdate(connection, accountNumber);

		return optionalAccount.orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
	}

	private void validateAccountNumber(String accountNumber, String errorMessage) {

		if (accountNumber == null || accountNumber.isBlank()) {
			throw new InvalidTransactionException(errorMessage);
		}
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

	private void validateTransaction(String accountNumber, Long initiatedBy, BigDecimal amount) {
		validateAccountNumber(accountNumber, "Invalid account number");
		validateUserId(initiatedBy);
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

	private void validateAccountOwnership(Account account, Long userId) {
		if (!account.getUserId().equals(userId)) {
			throw new InvalidTransactionException("Unauthorized: Account does not belong to the logged-in user");
		}
	}

	private void validateUserId(Long userId) {
		if (userId == null || userId <= 0) {
			throw new InvalidTransactionException("Invalid user ID");
		}
	}

}