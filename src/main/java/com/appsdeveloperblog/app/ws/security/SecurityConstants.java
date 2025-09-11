package com.appsdeveloperblog.app.ws.security;

import com.appsdeveloperblog.app.ws.SpringApplicationContext;

// Class containing security-related constants used across the application
public class SecurityConstants {

    // JWT token expiration time: 10 days in milliseconds
    public static final long EXPIRATION_TIME = 864_000_000; // 10 days

    // Password reset token expiration time: 1 hour in milliseconds
    public static final long PASSWORD_RESET_EXPIRATION_TIME = 3_600_000; // 1 hour

    // Prefix added to JWT token in Authorization header
    public static final String TOKEN_PREFIX = "Bearer ";

    // HTTP header key where JWT token is expected
    public static final String HEADER_STRING = "Authorization";

    // Public URLs (endpoints) used during sign-up and verification
    public static final String SIGN_UP_URL = "/users";                         // User registration
    public static final String SEND_EMAIL = "/users/sendingEmail";             // Send email endpoint
    public static final String VERIFICATION_EMAIL_URL = "/users/email-verification"; // Email verification
    public static final String PASSWORD_RESET_REQUEST_URL = "/users/password-reset-request"; // Request reset
    public static final String PASSWORD_RESET_URL = "/users/password-reset";  // Reset password

    // H2 database console URL (if using H2 in-memory DB)
    public static final String H2_CONSOLE = "/h2-console/**";

    /**
     * Retrieves the JWT token secret from AppProperties bean.
     * The secret is used to sign and validate JWT tokens.
     *
     * @return token secret string
     */
    public static String getTokenSecret() {
        // Fetch the AppProperties bean from Spring context
        AppProperties appProperties = (AppProperties) SpringApplicationContext.getBean("AppProperties");
        return appProperties.getTokenSecret();
    }
}
