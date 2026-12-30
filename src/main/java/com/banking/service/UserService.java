package com.banking.service;

import com.banking.constants.UserRole;
import com.banking.dao.UserDao;
import com.banking.exception.UserNotFoundException;
import com.banking.model.User;
import com.banking.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserService {

	private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

	private final UserDao userDao;

	public UserService(UserDao userDao) {
		this.userDao = userDao;
	}

	// Register a new customer
	public User registerUser(User user, String plainPassword) throws SQLException {

		validateUser(user);
		validatePassword(plainPassword);

		String email = user.getEmail().trim().toLowerCase();

		if (userDao.findByEmail(email).isPresent()) {
			throw new IllegalArgumentException("Email is already registered: " + email);
		}

		user.setEmail(email);
		user.setRole(UserRole.CUSTOMER);

		// Hash the password before storing it.
		user.setPasswordHash(PasswordUtil.hashPassword(plainPassword));

		return userDao.save(user);
	}

	// Authenticate user during login
	public Optional<User> authenticateUser(String email, String plainPassword) throws SQLException {

		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email is required");
		}

		validatePassword(plainPassword);

		Optional<User> optionalUser = userDao.findByEmail(email.trim().toLowerCase());

		if (optionalUser.isEmpty()) {
			return Optional.empty();
		}

		User user = optionalUser.get();

		// Only active users are allowed to log in.
		if (!"ACTIVE".equals(user.getStatus().name())) {
			return Optional.empty();
		}

		boolean passwordMatches = PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash());

		return passwordMatches ? Optional.of(user) : Optional.empty();
	}

	// Retrieve user using ID (returns Optional for flexible lookup)
	public Optional<User> getUserById(Long userId) throws SQLException {

		if (userId == null || userId <= 0) {
			throw new IllegalArgumentException("Invalid user ID");
		}

		return userDao.findById(userId);
	}

	// Retrieve required user using ID (throws UserNotFoundException if absent)
	public User getExistingUserById(Long userId) throws SQLException {

		if (userId == null || userId <= 0) {
			throw new IllegalArgumentException("Invalid user ID");
		}

		return userDao.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
	}

	// Retrieve user using email
	public Optional<User> getUserByEmail(String email) throws SQLException {

		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email is required");
		}

		return userDao.findByEmail(email.trim().toLowerCase());
	}

	// Retrieve all users
	public List<User> getAllUsers() throws SQLException {
		return userDao.findAll();
	}

	private void validateUser(User user) {

		if (user == null) {
			throw new IllegalArgumentException("User cannot be null");
		}

		if (user.getFullName() == null || user.getFullName().isBlank()) {
			throw new IllegalArgumentException("Full name is required");
		}

		if (user.getEmail() == null || user.getEmail().isBlank()) {
			throw new IllegalArgumentException("Email is required");
		}

		if (!user.getEmail().trim().matches(EMAIL_REGEX)) {
			throw new IllegalArgumentException("Invalid email address");
		}

		if (user.getMobileNumber() == null || !user.getMobileNumber().matches("\\d{10,15}")) {
			throw new IllegalArgumentException("Invalid mobile number");
		}
	}

	private void validatePassword(String password) {

		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("Password is required");
		}

		if (password.length() < 8 || password.length() > 72) {
			throw new IllegalArgumentException("Password must contain between 8 and 72 characters");
		}
	}
}
