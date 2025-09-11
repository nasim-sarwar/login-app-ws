package com.appsdeveloperblog.app.ws.service;

import java.util.List;
import org.springframework.security.core.userdetails.UserDetailsService;
import com.appsdeveloperblog.app.ws.shared.dto.UserDto;

/**
 * Service interface for user management.
 * Extends UserDetailsService for Spring Security authentication.
 * Author: Nasim_Sarwar
 */
public interface UserService extends UserDetailsService {

	/**
	 * Create a new user.
	 * @param user UserDto containing user details
	 * @return UserDto of the created user
	 */
	UserDto createUser(UserDto user);

	/**
	 * Retrieve a user by email.
	 * @param email user's email
	 * @return UserDto of the user
	 */
	UserDto getUser(String email);

	/**
	 * Retrieve a user by their public userId.
	 * @param userId public user ID
	 * @return UserDto of the user
	 */
	UserDto getUserByUserId(String userId);

	/**
	 * Update an existing user's information.
	 * @param userId public user ID
	 * @param user UserDto containing updated data
	 * @return UserDto of updated user
	 */
	UserDto updateUser(String userId, UserDto user);

	/**
	 * Delete a user by their public userId.
	 * @param userId public user ID
	 */
	void deleteUser(String userId);

	/**
	 * Retrieve a paginated list of users.
	 * @param page page number (0-indexed)
	 * @param limit number of users per page
	 * @return List of UserDto objects
	 */
	List<UserDto> getUsers(int page, int limit);

	/**
	 * Verify a user's email using a token.
	 * @param token email verification token
	 * @return true if verification is successful, false otherwise
	 */
	boolean verifyEmailToken(String token);

	/**
	 * Request a password reset for a user by email.
	 * @param email user's email
	 * @return true if the request is successfully processed
	 */
	boolean requestPasswordReset(String email);

	/**
	 * Reset a user's password using a token.
	 * @param token password reset token
	 * @param password new password
	 * @return true if the password is successfully reset
	 */
	boolean resetPassword(String token, String password);
}
