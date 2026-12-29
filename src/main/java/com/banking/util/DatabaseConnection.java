
package com.banking.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

	private static final HikariDataSource DATA_SOURCE;

	static {
		try {
			Properties properties = new Properties();

			try (InputStream inputStream = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {

				if (inputStream == null) {
					throw new IllegalStateException("db.properties file not found");
				}

				properties.load(inputStream);
			}

			// Configure HikariCP
			HikariConfig config = new HikariConfig();

			config.setDriverClassName(properties.getProperty("db.driver"));
			config.setJdbcUrl(properties.getProperty("db.url"));
			config.setUsername(properties.getProperty("db.username"));
			config.setPassword(properties.getProperty("db.password"));

			// Connection pool settings
			config.setMaximumPoolSize(10);
			config.setMinimumIdle(2);
			config.setConnectionTimeout(30000);
			config.setIdleTimeout(600000);
			config.setMaxLifetime(1800000);

			config.setPoolName("BankingConnectionPool");

			DATA_SOURCE = new HikariDataSource(config);

		} catch (IOException | RuntimeException exception) {
			throw new ExceptionInInitializerError(exception);
		}
	}

	private DatabaseConnection() {
		// Prevent object creation
	}

	public static Connection getConnection() throws SQLException {
		return DATA_SOURCE.getConnection();
	}

	public static void shutdown() {
		if (DATA_SOURCE != null && !DATA_SOURCE.isClosed()) {
			DATA_SOURCE.close();
		}
	}
}
