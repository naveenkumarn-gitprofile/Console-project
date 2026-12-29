package com.banking.dao;

import com.banking.constants.EntryType;
import com.banking.model.TransactionEntry;
import com.banking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionEntryDao {

	public TransactionEntry save(TransactionEntry entry) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return save(connection, entry);
		}
	}

	public TransactionEntry save(Connection connection, TransactionEntry entry) throws SQLException {

		String sql = "INSERT INTO transaction_entries(transaction_id, account_id, entry_type, amount) VALUES (?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, entry.getTransactionId());
			ps.setLong(2, entry.getAccountId());
			ps.setString(3, entry.getEntryType().name());
			ps.setBigDecimal(4, entry.getAmount());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					entry.setEntryId(rs.getLong(1));
				} else {
					throw new SQLException("Failed to retrieve generated entry ID");
				}
			}
		}

		return findById(connection, entry.getEntryId())
				.orElseThrow(() -> new SQLException("Saved entry could not be retrieved"));
	}

	private java.util.Optional<TransactionEntry> findById(Connection connection, Long entryId) throws SQLException {

		String sql = "SELECT * FROM transaction_entries WHERE entry_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setLong(1, entryId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? java.util.Optional.of(mapRow(rs)) : java.util.Optional.empty();
			}
		}
	}

	public List<TransactionEntry> findByTransactionId(Long transactionId) throws SQLException {

		String sql = "SELECT * FROM transaction_entries WHERE transaction_id = ? ORDER BY created_at";

		List<TransactionEntry> entries = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, transactionId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					entries.add(mapRow(rs));
				}
			}
		}

		return entries;
	}

	public List<TransactionEntry> findByAccountId(Long accountId) throws SQLException {

		String sql = "SELECT * FROM transaction_entries WHERE account_id = ? ORDER BY created_at DESC";

		List<TransactionEntry> entries = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, accountId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					entries.add(mapRow(rs));
				}
			}
		}

		return entries;
	}

	private TransactionEntry mapRow(ResultSet rs) throws SQLException {

		TransactionEntry entry = new TransactionEntry();

		entry.setEntryId(rs.getLong("entry_id"));
		entry.setTransactionId(rs.getLong("transaction_id"));
		entry.setAccountId(rs.getLong("account_id"));
		entry.setEntryType(EntryType.valueOf(rs.getString("entry_type")));
		entry.setAmount(rs.getBigDecimal("amount"));

		Timestamp createdAt = rs.getTimestamp("created_at");
		entry.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

		return entry;
	}
}