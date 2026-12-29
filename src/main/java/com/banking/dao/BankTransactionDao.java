package com.banking.dao;

import com.banking.constants.TransactionStatus;
import com.banking.constants.TransactionType;
import com.banking.model.BankTransaction;
import com.banking.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BankTransactionDao {

	public BankTransaction save(BankTransaction transaction) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return save(connection, transaction);
		}
	}

	public BankTransaction save(Connection connection, BankTransaction transaction) throws SQLException {

		String sql = "INSERT INTO bank_transactions(initiated_by, reference_number, transaction_type, amount, status, description) VALUES (?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, transaction.getInitiatedBy());
			ps.setString(2, transaction.getReferenceNumber());
			ps.setString(3, transaction.getTransactionType().name());
			ps.setBigDecimal(4, transaction.getAmount());
			ps.setString(5, transaction.getStatus().name());
			ps.setString(6, transaction.getDescription());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					transaction.setTransactionId(rs.getLong(1));
				} else {
					throw new SQLException("Failed to retrieve generated transaction ID");
				}
			}
		}

		return findById(connection, transaction.getTransactionId())
				.orElseThrow(() -> new SQLException("Saved transaction could not be retrieved"));
	}

	public Optional<BankTransaction> findById(Long transactionId) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return findById(connection, transactionId);
		}
	}

	private Optional<BankTransaction> findById(Connection connection, Long transactionId) throws SQLException {

		String sql = "SELECT * FROM bank_transactions WHERE transaction_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setLong(1, transactionId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

	public Optional<BankTransaction> findByReferenceNumber(String referenceNumber) throws SQLException {

		String sql = "SELECT * FROM bank_transactions WHERE reference_number = ?";

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, referenceNumber);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
	}

	public List<BankTransaction> findByInitiatedBy(Long userId) throws SQLException {

		String sql = "SELECT * FROM bank_transactions WHERE initiated_by = ? ORDER BY created_at DESC";

		List<BankTransaction> transactions = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, userId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					transactions.add(mapRow(rs));
				}
			}
		}

		return transactions;
	}

	public void updateStatus(Connection connection, Long transactionId, TransactionStatus status) throws SQLException {

		String sql = """
				UPDATE bank_transactions
				SET status = ?
				WHERE transaction_id = ?
				""";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, status.name());
			ps.setLong(2, transactionId);

			if (ps.executeUpdate() == 0) {
				throw new SQLException("Transaction not found: " + transactionId);
			}
		}
	}

	private BankTransaction mapRow(ResultSet rs) throws SQLException {

		BankTransaction transaction = new BankTransaction();

		transaction.setTransactionId(rs.getLong("transaction_id"));
		transaction.setInitiatedBy(rs.getLong("initiated_by"));
		transaction.setReferenceNumber(rs.getString("reference_number"));
		transaction.setTransactionType(TransactionType.valueOf(rs.getString("transaction_type")));
		transaction.setAmount(rs.getBigDecimal("amount"));
		transaction.setStatus(TransactionStatus.valueOf(rs.getString("status")));
		transaction.setDescription(rs.getString("description"));

		Timestamp createdAt = rs.getTimestamp("created_at");
		Timestamp updatedAt = rs.getTimestamp("updated_at");

		transaction.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
		transaction.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);

		return transaction;
	}
	
	public List<BankTransaction> findByAccountId(Long accountId) throws SQLException {

		String sql = """
				SELECT DISTINCT bt.*
				FROM bank_transactions bt
				INNER JOIN transaction_entries te ON bt.transaction_id = te.transaction_id
				WHERE te.account_id = ?
				ORDER BY bt.created_at DESC
				""";

		List<BankTransaction> transactions = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, accountId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					transactions.add(mapRow(rs));
				}
			}
		}

		return transactions;
	}

	public List<BankTransaction> findByAccountIdAndDateRange(Long accountId, LocalDateTime from, LocalDateTime to)
			throws SQLException {

		String sql = """
				SELECT DISTINCT bt.*
				FROM bank_transactions bt
				INNER JOIN transaction_entries te ON bt.transaction_id = te.transaction_id
				WHERE te.account_id = ?
				  AND bt.created_at BETWEEN ? AND ?
				ORDER BY bt.created_at DESC
				""";

		List<BankTransaction> transactions = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, accountId);
			ps.setTimestamp(2, Timestamp.valueOf(from));
			ps.setTimestamp(3, Timestamp.valueOf(to));

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					transactions.add(mapRow(rs));
				}
			}
		}

		return transactions;
	}
}