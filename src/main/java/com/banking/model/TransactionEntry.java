package com.banking.model;

import com.banking.constants.EntryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionEntry {

    private Long entryId;
    private Long transactionId;
    private Long accountId;
    private EntryType entryType;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    public TransactionEntry() {
    }

    // Constructor for creating a new entry
    public TransactionEntry(Long transactionId,
                            Long accountId,
                            EntryType entryType,
                            BigDecimal amount) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.entryType = entryType;
        this.amount = amount;
    }

    // Getters and Setters

    public Long getEntryId() {
        return entryId;
    }

    public void setEntryId(Long entryId) {
        this.entryId = entryId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public EntryType getEntryType() {
        return entryType;
    }

    public void setEntryType(EntryType entryType) {
        this.entryType = entryType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "TransactionEntry{" +
                "entryId=" + entryId +
                ", transactionId=" + transactionId +
                ", accountId=" + accountId +
                ", entryType=" + entryType +
                ", amount=" + amount +
                ", createdAt=" + createdAt +
                '}';
    }
}