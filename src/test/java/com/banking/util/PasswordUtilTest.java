
package com.banking.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

	@Test
	void shouldGeneratePasswordHash() {

		String hash = PasswordUtil.hashPassword("Bank@12345");

		assertNotNull(hash);
		assertNotEquals("Bank@12345", hash);
	}

	@Test
	void shouldGenerateDifferentHashesForSamePassword() {

		String hash1 = PasswordUtil.hashPassword("Bank@12345");
		String hash2 = PasswordUtil.hashPassword("Bank@12345");

		assertNotEquals(hash1, hash2);
	}

	@Test
	void shouldVerifyCorrectPassword() {

		String hash = PasswordUtil.hashPassword("Bank@12345");

		assertTrue(PasswordUtil.verifyPassword("Bank@12345", hash));
	}

	@Test
	void shouldRejectIncorrectPassword() {

		String hash = PasswordUtil.hashPassword("Bank@12345");

		assertFalse(PasswordUtil.verifyPassword("Wrong@12345", hash));
	}

	@Test
	void shouldRejectEmptyPassword() {

		assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(""));
	}

	@Test
	void shouldRejectShortPassword() {

		assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword("abc123"));
	}

	@Test
	void shouldRejectPasswordLongerThan72Characters() {

		String password = "A".repeat(73);

		assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(password));
	}
}
