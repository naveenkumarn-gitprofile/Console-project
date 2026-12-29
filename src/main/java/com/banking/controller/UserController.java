package com.banking.controller;

import java.util.Optional;
import java.util.Scanner;

import com.banking.model.User;
import com.banking.service.UserService;
import com.banking.util.ConsoleUtil;

public class UserController {

	private final UserService userService;
	private final Scanner scanner;

	public UserController(UserService userService, Scanner scanner) {
		this.userService = userService;
		this.scanner = scanner;
	}

	public void registerUser() {

		try {
			System.out.println("\n----- User Registration -----");

			User user = new User();
			user.setFullName(ConsoleUtil.readString(scanner, "Enter full name: "));
			user.setEmail(ConsoleUtil.readString(scanner, "Enter email: "));
			user.setMobileNumber(ConsoleUtil.readString(scanner, "Enter mobile number: "));

			String password = ConsoleUtil.readString(scanner, "Enter password: ");

			User registeredUser = userService.registerUser(user, password);

			System.out.println("Registration successful!");
			System.out.println("User ID: " + registeredUser.getUserId());

		} catch (Exception exception) {
			System.out.println("Registration failed: " + exception.getMessage());
		}
	}

	public Optional<User> loginUser() {

		try {
			System.out.println("\n----- User Login -----");

			String email = ConsoleUtil.readString(scanner, "Enter email: ");
			String password = ConsoleUtil.readString(scanner, "Enter password: ");

			Optional<User> authenticatedUser = userService.authenticateUser(email, password);

			if (authenticatedUser.isPresent()) {
				System.out.println("Login successful!");
				return authenticatedUser;
			}

			System.out.println("Invalid credentials or inactive account.");

		} catch (Exception exception) {
			System.out.println("Login failed: " + exception.getMessage());
		}

		return Optional.empty();
	}

	public void getUserById() {

		try {
			System.out.println("\n----- Find User -----");

			Long userId = ConsoleUtil.readLong(scanner, "Enter user ID: ");

			Optional<User> user = userService.getUserById(userId);

			if (user.isPresent()) {
				System.out.println(user.get());
			} else {
				System.out.println("User not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve user: " + exception.getMessage());
		}
	}

	public void getAllUsers() {

		try {
			System.out.println("\n----- All Registered Users -----");

			userService.getAllUsers().forEach(System.out::println);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve users: " + exception.getMessage());
		}
	}
}
