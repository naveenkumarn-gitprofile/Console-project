package com.banking.service;

import com.banking.constants.AccountStatus;
import com.banking.dao.AccountDao;
import com.banking.dao.UserDao;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.UserNotFoundException;
import com.banking.model.Account;
import com.banking.model.User;
import com.banking.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class AccountService {

	private final AccountDao accountDao;
	private final UserDao userDao;

	public AccountService(AccountDao accountDao, UserDao userDao) {
		this.accountDao = accountDao;
		this.userDao = userDao;
	}

	// Open a new bank account
	public Account openAccount(Account account) throws SQLException {

		validateAccount(account);

		// Verify whether the customer exists.
		Optional<User> user = userDao.findById(account.getUserId());

		if (user.isEmpty()) {
			throw new UserNotFoundException("Customer not found: " + account.getUserId());
		}

		try (Connection connection = DatabaseConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {
				// Generate unique account number from sequence table
				String generatedAccountNumber = accountDao.getNextAccountNumber(connection);
				account.setAccountNumber(generatedAccountNumber);

				// A new account must start with zero balance.
				account.setBalance(BigDecimal.ZERO);

				// Newly opened accounts should be active.
				account.setStatus(AccountStatus.ACTIVE);

				Account savedAccount = accountDao.save(connection, account);

				connection.commit();

				return savedAccount;

			} catch (SQLException | RuntimeException exception) {
				connection.rollback();
				throw exception;
			}
		}
	}

	// Retrieve account using account ID
	public Optional<Account> getAccountById(Long accountId) throws SQLException {

		if (accountId == null || accountId <= 0) {
			throw new IllegalArgumentException("Invalid account ID");
		}

		return accountDao.findById(accountId);
	}

	// Retrieve account using account number
	public Account getAccountByNumber(String accountNumber, Long userId) throws SQLException {

		if (accountNumber == null || accountNumber.isBlank()) {
			throw new IllegalArgumentException("Invalid account number");
		}

		validateUserId(userId);

		Account account = accountDao.findByAccountNumber(accountNumber.trim())
				.orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));

		if (!account.getUserId().equals(userId)) {
			throw new IllegalArgumentException("Unauthorized: Account does not belong to the logged-in user");
		}

		return account;
	}

	// Retrieve all accounts belonging to a customer
	public List<Account> getAccountsByUserId(Long userId) throws SQLException {

		validateUserId(userId);

		Optional<User> user = userDao.findById(userId);

		if (user.isEmpty()) {
			throw new UserNotFoundException("Customer not found: " + userId);
		}

		return accountDao.findByUserId(userId);
	}

	// Retrieve all bank accounts
	public List<Account> getAllAccounts() throws SQLException {
		return accountDao.findAll();
	}

	// Freeze an account
	public void freezeAccount(Long accountId) throws SQLException {

		Account account = getExistingAccount(accountId);

		if (account.getStatus() != AccountStatus.ACTIVE) {
			throw new IllegalStateException("Only active accounts can be frozen");
		}

		account.setStatus(AccountStatus.FROZEN);

		accountDao.updateStatus(accountId, AccountStatus.FROZEN);
	}

	// Activate a frozen account
	public void activateAccount(Long accountId) throws SQLException {

		Account account = getExistingAccount(accountId);

		if (account.getStatus() != AccountStatus.FROZEN) {
			throw new IllegalStateException("Only frozen accounts can be activated");
		}

		account.setStatus(AccountStatus.ACTIVE);

		accountDao.updateStatus(accountId, AccountStatus.ACTIVE);
	}

	private Account getExistingAccount(Long accountId) throws SQLException {

		if (accountId == null || accountId <= 0) {
			throw new IllegalArgumentException("Invalid account ID");
		}

		return accountDao.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
	}

	private void validateAccount(Account account) {

		if (account == null) {
			throw new IllegalArgumentException("Account cannot be null");
		}

		if (account.getUserId() == null || account.getUserId() <= 0) {
			throw new IllegalArgumentException("Valid customer ID is required");
		}

		if (account.getAccountType() == null) {
			throw new IllegalArgumentException("Account type is required");
		}
	}

	private void validateUserId(Long userId) {
		if (userId == null || userId <= 0) {
			throw new IllegalArgumentException("Invalid user ID");
		}
	}

	// For Admin lookup by account number (no user ownership restriction)
	public Optional<Account> getAccountByNumber(String accountNumber) throws SQLException {

		if (accountNumber == null || accountNumber.isBlank()) {
			throw new IllegalArgumentException("Invalid account number");
		}

		return accountDao.findByAccountNumber(accountNumber.trim());
	}

}
