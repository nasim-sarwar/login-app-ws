package com.appsdeveloperblog.app.ws.ui.controller;

/**
 * Enum representing the types of operations that can be performed via REST APIs.
 * Used in OperationStatusModel to indicate which operation was executed.
 */
public enum RequestOperationName {
	DELETE,                 // Represents a delete operation (e.g., deleting a user)
	VERIFY_EMAIL,           // Represents an email verification operation
	REQUEST_PASSWORD_RESET, // Represents a request to reset the password
	PASSWORD_RESET          // Represents the actual password reset operation
}
