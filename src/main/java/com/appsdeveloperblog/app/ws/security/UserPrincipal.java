package com.appsdeveloperblog.app.ws.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.appsdeveloperblog.app.ws.io.entity.UserEntity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

// Custom implementation of Spring Security's UserDetails interface
// Wraps UserEntity to provide user details for authentication and authorization
public class UserPrincipal implements UserDetails {

	private static final long serialVersionUID = -7530187709860249942L;

	// Reference to the underlying UserEntity (database user record)
	private UserEntity userEntity;

	// Public user ID for external reference (not database ID)
	private String userId;

	// Constructor: initializes UserPrincipal from UserEntity
	public UserPrincipal(UserEntity userEntity) {
		this.userEntity = userEntity;
		this.userId = userEntity.getUserId();
	}

	/**
	 * Returns the authorities (roles/permissions) granted to the user.
	 * Currently returning null. You can implement this to return roles from RoleEntity.
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO: Map roles from UserEntity and return as GrantedAuthority
		return null;
	}

	/**
	 * Returns the encrypted password for authentication.
	 */
	@Override
	public String getPassword() {
		return this.userEntity.getEncryptedPassword();
	}

	/**
	 * Returns the username (used for authentication). Here it's the user's email.
	 */
	@Override
	public String getUsername() {
		return this.userEntity.getEmail();
	}

	/**
	 * Indicates whether the user's account has expired.
	 * Return true if account is valid (non-expired), false otherwise.
	 */
	@Override
	public boolean isAccountNonExpired() {
		// TODO: Implement logic if needed; currently false
		return false;
	}

	/**
	 * Indicates whether the user is locked or unlocked.
	 * Return true if account is not locked, false otherwise.
	 */
	@Override
	public boolean isAccountNonLocked() {
		// TODO: Implement logic if needed; currently false
		return false;
	}

	/**
	 * Indicates whether the user's credentials (password) has expired.
	 */
	@Override
	public boolean isCredentialsNonExpired() {
		// TODO: Implement logic if needed; currently false
		return false;
	}

	/**
	 * Indicates whether the user is enabled.
	 * Here we enable the user only if email has been verified.
	 */
	@Override
	public boolean isEnabled() {
		return this.userEntity.getEmailVerificationStatus();
	}

	// Getter for public user ID
	public String getUserId() {
		return userId;
	}

	// Setter for public user ID
	public void setUserId(String userId) {
		this.userId = userId;
	}
}
