package com.banking.model;

import com.banking.constants.UserRole;
import com.banking.constants.UserStatus;

import java.time.LocalDateTime;

public class User {

	private Long userId;
	private String fullName;
	private String email;
	private String mobileNumber;
	private String passwordHash;
	private UserRole role = UserRole.CUSTOMER;
	private UserStatus status = UserStatus.ACTIVE;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

	// Default constructor
	public User() {
	}

	// Constructor for creating a new user
	public User(String fullName, String email, String mobileNumber, String passwordHash) {

		this.fullName = fullName;
		this.email = email;
		this.mobileNumber = mobileNumber;
		this.passwordHash = passwordHash;
		this.role = UserRole.CUSTOMER;
		this.status = UserStatus.ACTIVE;
	}

	// Full constructor
	public User(Long userId, String fullName, String email, String mobileNumber, String passwordHash, UserRole role,
			UserStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {

		this.userId = userId;
		this.fullName = fullName;
		this.email = email;
		this.mobileNumber = mobileNumber;
		this.passwordHash = passwordHash;
		this.role = role;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	public UserStatus getStatus() {
		return status;
	}

	public void setStatus(UserStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	@Override
	public String toString() {
		return "User [userId=" + userId + ", fullName=" + fullName + ", email=" + email + ", mobileNumber=" + mobileNumber
				+ ", role=" + role + ", status=" + status + ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + "]";
	}
}
