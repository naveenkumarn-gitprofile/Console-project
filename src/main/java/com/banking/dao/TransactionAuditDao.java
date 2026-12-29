package com.banking.dao;

import com.banking.model.TransactionAudit;
import com.banking.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionAuditDao {

	public TransactionAudit save(TransactionAudit audit) throws SQLException {
		try (Connection connection = DatabaseConnection.getConnection()) {
			return save(connection, audit);
		}
	}

	public TransactionAudit save(Connection connection, TransactionAudit audit) throws SQLException {

		String sql = "INSERT INTO transaction_audit(transaction_id, action, old_status, new_status, changed_by, remarks) VALUES (?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, audit.getTransactionId());
			ps.setString(2, audit.getAction());
			ps.setString(3, audit.getOldStatus());
			ps.setString(4, audit.getNewStatus());

			if (audit.getChangedBy() != null) {
				ps.setLong(5, audit.getChangedBy());
			} else {
				ps.setNull(5, Types.BIGINT);
			}

			ps.setString(6, audit.getRemarks());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					audit.setAuditId(rs.getLong(1));
				} else {
					throw new SQLException("Failed to retrieve generated audit ID");
				}
			}
		}

		return findById(connection, audit.getAuditId())
				.orElseThrow(() -> new SQLException("Saved audit could not be retrieved"));
	}

	private java.util.Optional<TransactionAudit> findById(Connection connection, Long auditId) throws SQLException {

		String sql = "SELECT * FROM transaction_audit WHERE audit_id = ?";

		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setLong(1, auditId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? java.util.Optional.of(mapRow(rs)) : java.util.Optional.empty();
			}
		}
	}

	public List<TransactionAudit> findByTransactionId(Long transactionId) throws SQLException {

		String sql = "SELECT * FROM transaction_audit WHERE transaction_id = ? ORDER BY changed_at";

		List<TransactionAudit> audits = new ArrayList<>();

		try (Connection connection = DatabaseConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, transactionId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					audits.add(mapRow(rs));
				}
			}
		}

		return audits;
	}

	private TransactionAudit mapRow(ResultSet rs) throws SQLException {

		TransactionAudit audit = new TransactionAudit();

		audit.setAuditId(rs.getLong("audit_id"));
		audit.setTransactionId(rs.getLong("transaction_id"));
		audit.setAction(rs.getString("action"));
		audit.setOldStatus(rs.getString("old_status"));
		audit.setNewStatus(rs.getString("new_status"));

		long changedBy = rs.getLong("changed_by");
		audit.setChangedBy(rs.wasNull() ? null : changedBy);

		audit.setRemarks(rs.getString("remarks"));

		Timestamp changedAt = rs.getTimestamp("changed_at");
		audit.setChangedAt(changedAt != null ? changedAt.toLocalDateTime() : null);

		return audit;
	}
}