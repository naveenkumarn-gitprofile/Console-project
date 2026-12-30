package com.banking.dao;

import com.banking.constants.AccountStatus;
import com.banking.constants.AccountType;
import com.banking.model.Account;
import com.banking.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountDao {

	public Account save(Account account) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return save(connection, account);
		}
	}

	public Account save(Connection connection, Account account) throws SQLException {

		String sql = "INSERT INTO accounts(user_id, account_number, account_type, balance, status) VALUES (?, ?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, account.getUserId());
			ps.setString(2, account.getAccountNumber());
			ps.setString(3, account.getAccountType().name());
			ps.setBigDecimal(4, account.getBalance());
			ps.setString(5, account.getStatus().name());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					account.setAccountId(rs.getLong(1));
				} else {
					throw new SQLException("Failed to retrieve generated account ID");
				}
			}
		}

		return findById(connection, account.getAccountId())
				.orElseThrow(() -> new SQLException("Saved account could not be retrieved"));
	}

	public Optional<Account> findById(Long accountId) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return findById(connection, accountId);
		}
	}

	private Optional<Account> findById(Connection connection, Long accountId) throws SQLException {

		String sql = "SELECT * FROM accounts WHERE account_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setLong(1, accountId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

	public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {

		String sql = "SELECT * FROM accounts WHERE account_number = ?";

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, accountNumber);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

	public List<Account> findByUserId(Long userId) throws SQLException {

		String sql = "SELECT * FROM accounts WHERE user_id = ?";

		List<Account> accounts = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					accounts.add(mapRow(rs));
				}
			}
		}

		return accounts;
	}

	public List<Account> findAll() throws SQLException {

		String sql = "SELECT * FROM accounts";

		List<Account> accounts = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				accounts.add(mapRow(rs));
			}
		}

		return accounts;
	}

	public Optional<Account> findByIdForUpdate(Connection connection, Long accountId) throws SQLException {

		String sql = "SELECT * FROM accounts WHERE account_id = ? FOR UPDATE";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setLong(1, accountId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

	public void updateBalance(Connection connection, Long accountId, BigDecimal newBalance) throws SQLException {

		String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setBigDecimal(1, newBalance);
			ps.setLong(2, accountId);

			if (ps.executeUpdate() == 0) {
				throw new SQLException("Account not found: " + accountId);
			}
		}
	}

	public void updateStatus(Long accountId, AccountStatus status) throws SQLException {

		try (Connection connection = DatabaseConnection.getConnection()) {
			updateStatus(connection, accountId, status);
		}
	}

	public void updateStatus(Connection connection, Long accountId, AccountStatus status) throws SQLException {

		String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, status.name());
			ps.setLong(2, accountId);

			if (ps.executeUpdate() == 0) {
				throw new SQLException("Account not found: " + accountId);
			}
		}
	}

	private Account mapRow(ResultSet rs) throws SQLException {

		Account account = new Account();

		account.setAccountId(rs.getLong("account_id"));
		account.setUserId(rs.getLong("user_id"));
		account.setAccountNumber(rs.getString("account_number"));
		account.setAccountType(AccountType.valueOf(rs.getString("account_type")));
		account.setBalance(rs.getBigDecimal("balance"));
		account.setStatus(AccountStatus.valueOf(rs.getString("status")));

		Timestamp createdAt = rs.getTimestamp("created_at");
		Timestamp updatedAt = rs.getTimestamp("updated_at");

		account.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
		account.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);

		return account;
	}

	public String getNextAccountNumber(Connection connection) throws SQLException {

		String selectSql = "SELECT next_number FROM account_number_sequence WHERE sequence_name = 'ACCOUNT' FOR UPDATE";
		String updateSql = "UPDATE account_number_sequence SET next_number = ? WHERE sequence_name = 'ACCOUNT'";

		try (PreparedStatement selectPs = connection.prepareStatement(selectSql); ResultSet rs = selectPs.executeQuery()) {

			if (!rs.next()) {
				throw new SQLException("Sequence 'ACCOUNT' not initialized in account_number_sequence");
			}

			long nextNumber = rs.getLong("next_number") + 1;

			try (PreparedStatement updatePs = connection.prepareStatement(updateSql)) {
				updatePs.setLong(1, nextNumber);
				updatePs.executeUpdate();
			}

			return String.valueOf(nextNumber);
		}
	}

	public Optional<Account> findByAccountNumberForUpdate(Connection connection, String accountNumber)
			throws SQLException {

		String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, accountNumber);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

}