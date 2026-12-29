package com.banking.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.model.BankTransaction;
import com.banking.model.TransactionEntry;
import com.banking.service.TransactionService;
import com.banking.util.ConsoleUtil;

public class TransactionController {

	private final TransactionService transactionService;
	private final Scanner scanner;

	public TransactionController(TransactionService transactionService, Scanner scanner) {
		this.transactionService = transactionService;
		this.scanner = scanner;
	}

	public void deposit() {
		Long initiatedBy = ConsoleUtil.readLong(scanner, "Enter initiated by (User ID): ");
		deposit(initiatedBy);
	}

	public void deposit(Long initiatedBy) {

		try {
			System.out.println("\n----- Deposit Money -----");

			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");
			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter deposit amount: ");

			BankTransaction transaction = transactionService.deposit(accountId, initiatedBy, amount);

			System.out.println("Deposit successful!");
			System.out.println(transaction);

		} catch (Exception exception) {
			System.out.println("Deposit failed: " + exception.getMessage());
		}
	}

	public void withdraw() {
		Long initiatedBy = ConsoleUtil.readLong(scanner, "Enter initiated by (User ID): ");
		withdraw(initiatedBy);
	}

	public void withdraw(Long initiatedBy) {

		try {
			System.out.println("\n----- Withdraw Money -----");

			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");
			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter withdrawal amount: ");

			BankTransaction transaction = transactionService.withdraw(accountId, initiatedBy, amount);

			System.out.println("Withdrawal successful!");
			System.out.println(transaction);

		} catch (Exception exception) {
			System.out.println("Withdrawal failed: " + exception.getMessage());
		}
	}

	public void transfer() {
		Long initiatedBy = ConsoleUtil.readLong(scanner, "Enter initiated by (User ID): ");
		transfer(initiatedBy);
	}

	public void transfer(Long initiatedBy) {

		try {
			System.out.println("\n----- Transfer Money -----");

			Long sourceAccountId = ConsoleUtil.readLong(scanner, "Enter source account ID: ");
			Long destinationAccountId = ConsoleUtil.readLong(scanner, "Enter destination account ID: ");
			BigDecimal amount = ConsoleUtil.readBigDecimal(scanner, "Enter transfer amount: ");

			BankTransaction transaction = transactionService.transfer(
					sourceAccountId, destinationAccountId, initiatedBy, amount);

			System.out.println("Transfer successful!");
			System.out.println(transaction);

		} catch (Exception exception) {
			System.out.println("Transfer failed: " + exception.getMessage());
		}
	}

	public void getTransactionByReferenceNumber() {

		try {
			System.out.println("\n----- Find Transaction by Reference -----");

			String referenceNumber = ConsoleUtil.readString(scanner, "Enter reference number: ");

			Optional<BankTransaction> transactionOpt =
					transactionService.getTransactionByReferenceNumber(referenceNumber);

			if (transactionOpt.isPresent()) {
				BankTransaction transaction = transactionOpt.get();
				System.out.println(transaction);

				List<TransactionEntry> entries =
						transactionService.getTransactionEntries(transaction.getTransactionId());
				if (!entries.isEmpty()) {
					System.out.println("Ledger Entries:");
					entries.forEach(System.out::println);
				}
			} else {
				System.out.println("Transaction not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve transaction: " + exception.getMessage());
		}
	}

	public void getTransactionHistory() {
		Long userId = ConsoleUtil.readLong(scanner, "Enter user ID: ");
		getTransactionHistory(userId);
	}

	public void getTransactionHistory(Long userId) {

		try {
			System.out.println("\n----- User Transaction History -----");

			List<BankTransaction> transactions = transactionService.getTransactionHistory(userId);

			if (transactions.isEmpty()) {
				System.out.println("No transactions found for this user.");
				return;
			}

			transactions.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve transaction history: " + exception.getMessage());
		}
	}

	public void getAccountTransactionHistory() {

		try {
			System.out.println("\n----- Account Transaction History -----");

			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");

			List<BankTransaction> transactions =
					transactionService.getAccountTransactionHistory(accountId);

			if (transactions.isEmpty()) {
				System.out.println("No transactions found for this account.");
				return;
			}

			transactions.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account transactions: " + exception.getMessage());
		}
	}

	public void getAccountStatement() {

		try {
			System.out.println("\n----- Account Statement -----");

			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");
			LocalDate fromDate = ConsoleUtil.readDate(scanner, "Enter start date (yyyy-MM-dd): ");
			LocalDate toDate = ConsoleUtil.readDate(scanner, "Enter end date (yyyy-MM-dd): ");

			LocalDateTime from = fromDate.atStartOfDay();
			LocalDateTime to = toDate.atTime(LocalTime.MAX);

			List<BankTransaction> statement =
					transactionService.getAccountTransactionHistory(accountId, from, to);

			if (statement.isEmpty()) {
				System.out.println("No transactions found in the given date range.");
				return;
			}

			System.out.println("Statement for Account ID " + accountId + " (" + fromDate + " to " + toDate + "):");
			statement.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to generate account statement: " + exception.getMessage());
		}
	}
}
