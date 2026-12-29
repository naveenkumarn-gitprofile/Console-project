package com.banking.model;

import com.banking.constants.TransactionStatus;
import com.banking.constants.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {

    private Long transactionId;
    private String referenceNumber;
    private TransactionType transactionType;
    private BigDecimal amount;
    private TransactionStatus status;
    private Long initiatedBy;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BankTransaction() {
    }

    // Constructor for creating a new transaction
    public BankTransaction(String referenceNumber,
                           TransactionType transactionType,
                           BigDecimal amount,
                           Long initiatedBy,
                           String description) {
        this.referenceNumber = referenceNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.initiatedBy = initiatedBy;
        this.description = description;
        this.status = TransactionStatus.PENDING;
    }

    // Getters and Setters

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Long getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(Long initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "BankTransaction{" +
                "transactionId=" + transactionId +
                ", referenceNumber=" + referenceNumber +
                ", transactionType=" + transactionType +
                ", amount=" + amount +
                ", status=" + status +
                ", initiatedBy=" + initiatedBy +
                ", description=" + description +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}