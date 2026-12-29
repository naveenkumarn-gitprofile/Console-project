
package com.banking.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

	private static final int WORK_FACTOR = 12;

	private PasswordUtil() {
		// Prevent object creation
	}

	public static String hashPassword(String plainPassword) {

		validatePassword(plainPassword);

		return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
	}

	public static boolean verifyPassword(String plainPassword, String hashedPassword) {

		if (plainPassword == null || hashedPassword == null) {
			return false;
		}

		try {
			return BCrypt.checkpw(plainPassword, hashedPassword);
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	private static void validatePassword(String password) {

		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("Password cannot be empty");
		}

		if (password.length() < 8) {
			throw new IllegalArgumentException("Password must contain at least 8 characters");
		}

		if (password.length() > 72) {
			throw new IllegalArgumentException("Password cannot exceed 72 characters with BCrypt");
		}
	}
}
