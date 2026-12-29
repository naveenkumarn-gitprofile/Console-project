package com.banking.service;

import java.sql.SQLException;
import java.util.List;

import com.banking.dao.TransactionAuditDao;
import com.banking.model.TransactionAudit;

public class AuditService {

	private final TransactionAuditDao transactionAuditDao;

	public AuditService(TransactionAuditDao transactionAuditDao) {
		this.transactionAuditDao = transactionAuditDao;
	}

	/**
	 * Retrieves audit history for a particular transaction.
	 * @throws SQLException 
	 */
	public List<TransactionAudit> getAuditHistory(Long transactionId) throws SQLException {

		if (transactionId == null || transactionId <= 0) {
			throw new IllegalArgumentException("Invalid transaction ID");
		}

		return transactionAuditDao.findByTransactionId(transactionId);
	}
}