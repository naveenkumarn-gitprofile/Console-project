
package com.banking.util;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

	@Test
	void shouldEstablishDatabaseConnection() throws SQLException {

		try (Connection connection = DatabaseConnection.getConnection()) {

			assertNotNull(connection, "Database connection should not be null");
			assertFalse(connection.isClosed(), "Database connection should be open");
			assertTrue(connection.isValid(5), "Database connection should be valid");
			assertEquals("banking_management", connection.getCatalog());
		}
	}
}
