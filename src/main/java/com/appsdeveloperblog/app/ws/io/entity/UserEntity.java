package com.appsdeveloperblog.app.ws.io.entity;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// Marks this class as a JPA Entity, meaning it will be mapped to a database table.
@Entity
// Specifies the table name in the database for this entity.
@Table(name = "users")
// Lombok annotations to automatically generate getters and setters.
@Getter
@Setter
public class UserEntity implements Serializable {

	// Serializable ID to maintain version consistency during serialization.
	private static final long serialVersionUID = 5313493413859894403L;

	// Primary key for the "users" table.
	@Id
	// Auto-generates the ID value (strategy depends on the underlying database).
	@GeneratedValue
	private long id;

	// A unique public user ID (not the primary key).
	// This helps avoid exposing database IDs directly.
	@Column(nullable=false)
	private String userId;

	// First name of the user, cannot be null, max length 50.
	@Column(nullable=false, length=50)
	private String firstName;

	// Last name of the user, cannot be null, max length 50.
	@Column(nullable=false, length=50)
	private String lastName;

	// Email of the user, cannot be null, max length 120.
	// This is typically used as a login username.
	@Column(nullable=false, length=120)
	private String email;

	// Encrypted password (hashed, not plain text).
	@Column(nullable=false)
	private String encryptedPassword;

	// Token used for email verification (nullable until email verification is triggered).
	private String emailVerificationToken;

	// Status to check if email has been verified.
	// Default = false (unverified).
	@Column(nullable=false)
	private Boolean emailVerificationStatus = false;

	// One-to-Many relationship with AddressEntity.
	// Each user can have multiple addresses.
	// CascadeType.ALL → any operation (persist, remove, etc.) on UserEntity
	// will propagate to related AddressEntity records.
	@OneToMany(mappedBy="userDetails", cascade=CascadeType.ALL)
	private List<AddressEntity> addresses;
}

