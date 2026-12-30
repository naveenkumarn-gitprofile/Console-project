package com.banking.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.model.Account;
import com.banking.model.BankTransaction;
import com.banking.model.TransactionEntry;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;
import com.banking.util.ConsoleUtil;

public class TransactionController {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final TransactionService transactionService;
	private final AccountService accountService;
	private final Scanner scanner;

	public TransactionController(TransactionService transactionService, AccountService accountService, Scanner scanner) {
		this.transactionService = transactionService;
		this.accountService = accountService;
		this.scanner = scanner;
	}

	public void deposit(Long initiatedBy) {

		try {
			System.out.println("\n----- Deposit Money -----");

			String accountNumber = selectUserAccount(initiatedBy);
			if (accountNumber == null) {
				return;
			}

			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter deposit amount: ");

			BankTransaction transaction = transactionService.deposit(accountNumber, initiatedBy, amount);

			System.out.println("Deposit successful!");
			printTransactionDetails(transaction);

		} catch (Exception exception) {
			System.out.println("Deposit failed: " + exception.getMessage());
		}
	}

	public void withdraw(Long initiatedBy) {

		try {
			System.out.println("\n----- Withdraw Money -----");

			String accountNumber = selectUserAccount(initiatedBy);
			if (accountNumber == null) {
				return;
			}

			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter withdrawal amount: ");

			BankTransaction transaction = transactionService.withdraw(accountNumber, initiatedBy, amount);

			System.out.println("Withdrawal successful!");
			printTransactionDetails(transaction);

		} catch (Exception exception) {
			System.out.println("Withdrawal failed: " + exception.getMessage());
		}
	}

	public void transfer(Long initiatedBy) {

		try {
			System.out.println("\n----- Transfer Money -----");

			String sourceAccountNumber = selectUserAccount(initiatedBy);
			if (sourceAccountNumber == null) {
				return;
			}

			String destinationAccountNumber = ConsoleUtil.readString(scanner, "Enter destination account number: ");
			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter transfer amount: ");

			BankTransaction transaction = transactionService.transfer(sourceAccountNumber, destinationAccountNumber,
					initiatedBy, amount);

			System.out.println("Transfer successful!");
			printTransactionDetails(transaction);

		} catch (Exception exception) {
			System.out.println("Transfer failed: " + exception.getMessage());
		}
	}

	public void getTransactionByReferenceNumber() {

		try {
			System.out.println("\n----- Find Transaction by Reference -----");

			String referenceNumber = ConsoleUtil.readString(scanner, "Enter reference number: ");

			Optional<BankTransaction> transactionOpt = transactionService.getTransactionByReferenceNumber(referenceNumber);

			if (transactionOpt.isPresent()) {
				BankTransaction transaction = transactionOpt.get();
				printTransactionDetails(transaction);

				List<TransactionEntry> entries = transactionService.getTransactionEntries(transaction.getTransactionId());
				if (!entries.isEmpty()) {
					printLedgerEntryTable(entries);
				}
			} else {
				System.out.println("Transaction not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve transaction: " + exception.getMessage());
		}
	}

	public void getTransactionHistory(Long userId) {

		try {
			System.out.println("\n----- User Transaction History -----");

			List<BankTransaction> transactions = transactionService.getTransactionHistory(userId);

			if (transactions.isEmpty()) {
				System.out.println("No transactions found for this user.");
				return;
			}

			printTransactionTable(transactions);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve transaction history: " + exception.getMessage());
		}
	}

	public void getAccountTransactionHistory(Long userId) {

		try {
			System.out.println("\n----- Account Transaction History -----");

			String accountNumber = selectUserAccount(userId);
			if (accountNumber == null) {
				return;
			}

			List<BankTransaction> transactions = transactionService.getAccountTransactionHistory(accountNumber, userId);

			if (transactions.isEmpty()) {
				System.out.println("No transactions found for this account.");
				return;
			}

			printTransactionTable(transactions);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account transactions: " + exception.getMessage());
		}
	}

	public void getAccountStatement(Long userId) {

		try {
			System.out.println("\n----- Account Statement -----");

			String accountNumber = selectUserAccount(userId);
			if (accountNumber == null) {
				return;
			}

			LocalDate fromDate = ConsoleUtil.readDate(scanner, "Enter start date (yyyy-MM-dd): ");
			LocalDate toDate = ConsoleUtil.readDate(scanner, "Enter end date (yyyy-MM-dd): ");

			LocalDateTime from = fromDate.atStartOfDay();
			LocalDateTime to = toDate.atTime(LocalTime.MAX);

			List<BankTransaction> statement = transactionService.getAccountTransactionHistory(accountNumber, userId, from,
					to);

			if (statement.isEmpty()) {
				System.out.println("No transactions found in the given date range.");
				return;
			}

			System.out.println("Statement for Account " + accountNumber + " (" + fromDate + " to " + toDate + "):");
			printTransactionTable(statement);

		} catch (Exception exception) {
			System.out.println("Unable to generate account statement: " + exception.getMessage());
		}
	}

	// Reusable helper: auto-selects if 1 account, or lets user pick from a numbered
	// list
	private String selectUserAccount(Long userId) throws SQLException {

		List<Account> accounts = accountService.getAccountsByUserId(userId);

		if (accounts.isEmpty()) {
			System.out.println("No accounts found for your profile. Please open an account first.");
			return null;
		}

		if (accounts.size() == 1) {
			Account onlyAccount = accounts.get(0);
			System.out
					.println("Selected Account: " + onlyAccount.getAccountNumber() + " (" + onlyAccount.getAccountType() + ")");
			return onlyAccount.getAccountNumber();
		}

		System.out.println("Your Accounts:");
		for (int i = 0; i < accounts.size(); i++) {
			Account acc = accounts.get(i);
			System.out.printf("%d. %s (%s | Balance: ₹%,.2f)%n", (i + 1), acc.getAccountNumber(), acc.getAccountType(),
					acc.getBalance());
		}

		int choice = ConsoleUtil.readInt(scanner, "Select account (1-" + accounts.size() + "): ");

		if (choice < 1 || choice > accounts.size()) {
			throw new IllegalArgumentException("Invalid account selection");
		}

		return accounts.get(choice - 1).getAccountNumber();
	}

	private void printTransactionDetails(BankTransaction txn) {
		String timestamp = txn.getCreatedAt() != null ? txn.getCreatedAt().format(DATE_FORMATTER) : "Just now";

		System.out.println("----------------------------------------");
		System.out.printf("Reference No.  : %s%n", txn.getReferenceNumber());
		System.out.printf("Type           : %s%n", txn.getTransactionType());
		System.out.printf("Amount         : ₹%,.2f%n", txn.getAmount());
		System.out.printf("Status         : %s%n", txn.getStatus());
		System.out.printf("Description    : %s%n", txn.getDescription() != null ? txn.getDescription() : "N/A");
		System.out.printf("Date & Time    : %s%n", timestamp);
		System.out.println("----------------------------------------");
	}

	private void printTransactionTable(List<BankTransaction> transactions) {
		System.out.println(
				"----------------------------------------------------------------------------------------------------");
		System.out.printf("%-29s | %-12s | %-15s | %-10s | %-16s | %-20s%n", "REFERENCE NO.", "TYPE", "AMOUNT", "STATUS",
				"DATE & TIME", "DESCRIPTION");
		System.out.println(
				"----------------------------------------------------------------------------------------------------");

		for (BankTransaction txn : transactions) {
			String timestamp = txn.getCreatedAt() != null ? txn.getCreatedAt().format(DATE_FORMATTER) : "N/A";
			String description = txn.getDescription() != null ? txn.getDescription() : "";

			System.out.printf("%-29s | %-12s | %15s | %-10s | %-16s | %-20s%n", txn.getReferenceNumber(),
					txn.getTransactionType(), String.format("₹%,.2f", txn.getAmount()), txn.getStatus(), timestamp, description);
		}
		System.out.println(
				"----------------------------------------------------------------------------------------------------");
	}

	private void printLedgerEntryTable(List<TransactionEntry> entries) {
		System.out.println("Ledger Entries:");
		System.out.println("------------------------------------------------------------");
		System.out.printf("%-12s | %-14s | %-10s | %-15s%n", "ENTRY ID", "ACCOUNT ID", "TYPE", "AMOUNT");
		System.out.println("------------------------------------------------------------");

		for (TransactionEntry entry : entries) {
			System.out.printf("%-12d | %-14d | %-10s | %15s%n", entry.getEntryId(), entry.getAccountId(),
					entry.getEntryType(), String.format("₹%,.2f", entry.getAmount()));
		}
		System.out.println("------------------------------------------------------------");
	}

}
