package com.appsdeveloperblog.app.ws.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.appsdeveloperblog.app.ws.io.repository.UserRepository;
import com.appsdeveloperblog.app.ws.service.UserService;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

// Enables Spring Security web security support and provides a configuration class
@EnableWebSecurity
public class WebSecurity extends WebSecurityConfigurerAdapter {

	// Service to load user-specific data during authentication
	private final UserService userService;

	// Password encoder used for hashing passwords
	private final BCryptPasswordEncoder bCryptPasswordEncoder;

	// Repository to access user data for authorization filter
	private final UserRepository userRepository;

	// Constructor injection of dependencies
	public WebSecurity(UserService userService, BCryptPasswordEncoder bCryptPasswordEncoder, UserRepository userRepository) {
		this.userService = userService;
		this.bCryptPasswordEncoder = bCryptPasswordEncoder;
		this.userRepository = userRepository;
	}

	/**
	 * Configures HTTP security for the application.
	 * Defines public endpoints, JWT filters, and stateless session management.
	 */
	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.csrf().disable()  // Disable CSRF as JWT tokens are used
				.authorizeRequests()
				// Public endpoints that do not require authentication
				.antMatchers(HttpMethod.POST, SecurityConstants.SIGN_UP_URL).permitAll()
				.antMatchers(HttpMethod.POST, SecurityConstants.SEND_EMAIL).permitAll()
				.antMatchers(HttpMethod.POST, SecurityConstants.PASSWORD_RESET_REQUEST_URL).permitAll()
				// All other requests require authentication
				.anyRequest().authenticated()
				.and()
				// Add custom authentication filter for login
				.addFilter(getAuthenticationFilter())
				// Add authorization filter to validate JWT tokens on other requests
				.addFilter(new AuthorizationFilter(authenticationManager(), userRepository))
				.sessionManagement()
				// Disable session creation; use stateless JWT tokens
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
	}

	/**
	 * Configures authentication manager to use custom user service and password encoder
	 */
	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		auth.userDetailsService(userService)
				.passwordEncoder(bCryptPasswordEncoder);
	}

	/**
	 * Returns a custom authentication filter configured for the login URL
	 */
	public AuthenticationFilter getAuthenticationFilter() throws Exception {
		final AuthenticationFilter filter = new AuthenticationFilter(authenticationManager());
		// Set custom login URL instead of default "/login"
		filter.setFilterProcessesUrl("/users/login");
		return filter;
	}
}
