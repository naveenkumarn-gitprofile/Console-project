package com.banking.controller;

import java.util.List;
import java.util.Scanner;

import com.banking.model.TransactionAudit;
import com.banking.service.AuditService;
import com.banking.util.ConsoleUtil;

public class AuditController {

	private final AuditService auditService;
	private final Scanner scanner;

	public AuditController(AuditService auditService, Scanner scanner) {
		this.auditService = auditService;
		this.scanner = scanner;
	}

	public void getAuditHistory() {

		try {
			System.out.println("\n----- Transaction Audit History -----");

			Long transactionId = ConsoleUtil.readLong(scanner, "Enter transaction ID: ");

			List<TransactionAudit> auditHistory = auditService.getAuditHistory(transactionId);

			if (auditHistory.isEmpty()) {
				System.out.println("No audit records found for this transaction.");
				return;
			}

			auditHistory.forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve audit history: " + exception.getMessage());
		}
	}
}
