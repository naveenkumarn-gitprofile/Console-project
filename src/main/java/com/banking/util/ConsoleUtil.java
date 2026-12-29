package com.banking.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class ConsoleUtil {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private ConsoleUtil() {
		// Prevent instantiation
	}

	public static String readString(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			if (!input.isEmpty()) {
				return input;
			}
			System.out.println("Input cannot be empty. Please try again.");
		}
	}

	public static int readInt(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				return Integer.parseInt(input);
			} catch (NumberFormatException exception) {
				System.out.println("Invalid number. Please enter a valid integer.");
			}
		}
	}

	public static Long readLong(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				return Long.parseLong(input);
			} catch (NumberFormatException exception) {
				System.out.println("Invalid ID. Please enter a valid numeric value.");
			}
		}
	}

	public static BigDecimal readBigDecimal(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				BigDecimal amount = new BigDecimal(input);
				if (amount.compareTo(BigDecimal.ZERO) > 0) {
					return amount;
				}
				System.out.println("Amount must be greater than zero.");
			} catch (NumberFormatException exception) {
				System.out.println("Invalid amount. Please enter a valid decimal number.");
			}
		}
	}

	public static LocalDate readDate(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				return LocalDate.parse(input, DATE_FORMATTER);
			} catch (DateTimeParseException exception) {
				System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2026-12-28).");
			}
		}
	}
}
