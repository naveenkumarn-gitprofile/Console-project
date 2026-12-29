package com.banking.model;

import java.time.LocalDateTime;

public class TransactionAudit {

    private Long auditId;
    private Long transactionId;
    private String action;
    private String oldStatus;
    private String newStatus;
    private Long changedBy;
    private LocalDateTime changedAt;
    private String remarks;

    public TransactionAudit() {
    }

    // Constructor for creating a new audit record
    public TransactionAudit(Long transactionId,
                            String action,
                            String oldStatus,
                            String newStatus,
                            Long changedBy,
                            String remarks) {
        this.transactionId = transactionId;
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
    }

    // Getters and Setters

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Long getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(Long changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return "TransactionAudit{" +
                "auditId=" + auditId +
                ", transactionId=" + transactionId +
                ", action=" + action +
                ", oldStatus=" + oldStatus +
                ", newStatus=" + newStatus +
                ", changedBy=" + changedBy +
                ", changedAt=" + changedAt +
                ", remarks=" + remarks +
                '}';
    }
}