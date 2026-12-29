package com.banking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class ReferenceNumberUtil {

	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	private ReferenceNumberUtil() {
		// Prevent instantiation
	}

	public static String generateTransactionReference() {
		String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
		String randomSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
		return "TXN-" + timestamp + "-" + randomSuffix;
	}
}
