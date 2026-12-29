package com.banking.controller;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.constants.AccountType;
import com.banking.model.Account;
import com.banking.service.AccountService;
import com.banking.util.ConsoleUtil;

public class AccountController {

	private final AccountService accountService;
	private final Scanner scanner;

	public AccountController(AccountService accountService, Scanner scanner) {
		this.accountService = accountService;
		this.scanner = scanner;
	}

	public void openAccount() {
		Long userId = ConsoleUtil.readLong(scanner, "Enter user ID: ");
		openAccount(userId);
	}

	public void openAccount(Long userId) {

		try {
			System.out.println("\n----- Open Bank Account -----");

			Account account = new Account();
			account.setUserId(userId);

			System.out.println("Select account type:");
			System.out.println("1. SAVINGS");
			System.out.println("2. CURRENT");

			int choice = ConsoleUtil.readInt(scanner, "Enter choice: ");

			AccountType accountType = switch (choice) {
			case 1 -> AccountType.SAVINGS;
			case 2 -> AccountType.CURRENT;
			default -> throw new IllegalArgumentException("Invalid account type selection");
			};

			account.setAccountType(accountType);

			Account createdAccount = accountService.openAccount(account);

			System.out.println("Account opened successfully!");
			System.out.println("Generated Account Number: " + createdAccount.getAccountNumber());
			System.out.println(createdAccount);

		} catch (Exception exception) {
			System.out.println("Unable to open account: " + exception.getMessage());
		}
	}

	public void getAccountById() {

		try {
			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");

			Optional<Account> account = accountService.getAccountById(accountId);

			if (account.isPresent()) {
				System.out.println(account.get());
			} else {
				System.out.println("Account not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account: " + exception.getMessage());
		}
	}

	public void getAccountByNumber() {

		try {
			String accountNumber = ConsoleUtil.readString(scanner, "Enter account number: ");

			Optional<Account> account = accountService.getAccountByNumber(accountNumber);

			if (account.isPresent()) {
				System.out.println(account.get());
			} else {
				System.out.println("Account not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account: " + exception.getMessage());
		}
	}

	public void getAccountsByUserId() {
		Long userId = ConsoleUtil.readLong(scanner, "Enter user ID: ");
		getAccountsByUserId(userId);
	}

	public void getAccountsByUserId(Long userId) {

		try {
			List<Account> accounts = accountService.getAccountsByUserId(userId);

			if (accounts.isEmpty()) {
				System.out.println("No accounts found for this user.");
				return;
			}

			accounts.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve accounts: " + exception.getMessage());
		}
	}

	public void getAllAccounts() {

		try {
			System.out.println("\n----- All Bank Accounts -----");

			List<Account> accounts = accountService.getAllAccounts();

			if (accounts.isEmpty()) {
				System.out.println("No accounts found.");
				return;
			}

			accounts.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve accounts: " + exception.getMessage());
		}
	}

	public void freezeAccount() {
		updateAccountStatus(true);
	}

	public void activateAccount() {
		updateAccountStatus(false);
	}

	private void updateAccountStatus(boolean freeze) {

		try {
			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");

			if (freeze) {
				accountService.freezeAccount(accountId);
				System.out.println("Account frozen successfully.");
			} else {
				accountService.activateAccount(accountId);
				System.out.println("Account activated successfully.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to update account status: " + exception.getMessage());
		}
	}
}
