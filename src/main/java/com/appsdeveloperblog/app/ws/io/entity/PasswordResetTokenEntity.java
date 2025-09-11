package com.appsdeveloperblog.app.ws.io.entity;

import java.io.Serial;
import java.io.Serializable;

import javax.persistence.*;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

// Marks this class as a JPA Entity (maps to a database table).
@Entity
// Specifies the database table name as "password_reset_tokens".
@Table(name = "password_reset_tokens")
// Lombok annotations to generate getters and setters automatically.
@Getter
@Setter
public class PasswordResetTokenEntity implements Serializable {

	// Serializable ID ensures compatibility during serialization/deserialization.
	private static final long serialVersionUID = 1505181886920310744L;

	// Primary key for the "password_reset_tokens" table.
	@Id
	// Auto-generates ID values for new records.
	@GeneratedValue
	private long id;

	// Token string used for password reset verification.
	private String token;

	// One-to-One relationship with UserEntity.
	// Each password reset token is associated with exactly one user.
	// The foreign key column "users_id" links to the user's record.
	@OneToOne()
	@JoinColumn(name = "users_id")
	private UserEntity userDetails;

	// Getter for id (optional if using Lombok @Getter)
	public long getId() {
		return id;
	}

	// Setter for id (optional if using Lombok @Setter)
	public void setId(long id) {
		this.id = id;
	}

	// Getter for token
	public String getToken() {
		return token;
	}

	// Setter for token
	public void setToken(String token) {
		this.token = token;
	}

	// Getter for associated user details
	public UserEntity getUserDetails() {
		return userDetails;
	}

	// Setter for associated user details
	public void setUserDetails(UserEntity userDetails) {
		this.userDetails = userDetails;
	}
}

