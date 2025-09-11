package com.appsdeveloperblog.app.ws.security;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.appsdeveloperblog.app.ws.io.entity.UserEntity;
import com.appsdeveloperblog.app.ws.io.repository.UserRepository;

import io.jsonwebtoken.Jwts;

// Custom authorization filter extending Spring Security's BasicAuthenticationFilter
// Responsible for verifying JWT tokens on incoming requests and setting authentication in the context
public class AuthorizationFilter extends BasicAuthenticationFilter {

	// Repository to fetch user details from the database
	private final UserRepository userRepository;

	// Constructor to inject AuthenticationManager and UserRepository
	public AuthorizationFilter(AuthenticationManager authManager, UserRepository userRepository) {
		super(authManager);
		this.userRepository = userRepository;
	}

	/**
	 * This method is called for every HTTP request.
	 * It checks for the presence of a JWT token in the Authorization header.
	 * If present and valid, it sets the authentication in Spring Security's context.
	 */
	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		// Read the Authorization header
		String header = req.getHeader(SecurityConstants.HEADER_STRING);

		// If the header is missing or doesn't start with the expected prefix, skip authentication
		if (header == null || !header.startsWith(SecurityConstants.TOKEN_PREFIX)) {
			chain.doFilter(req, res);
			return;
		}

		// Get authentication object from the JWT token
		UsernamePasswordAuthenticationToken authentication = getAuthentication(req);
		// Set authentication in Spring Security context
		SecurityContextHolder.getContext().setAuthentication(authentication);
		// Continue filter chain
		chain.doFilter(req, res);
	}

	/**
	 * Extracts and validates the JWT token from the request header.
	 * If valid, creates a UsernamePasswordAuthenticationToken with the user's authorities.
	 *
	 * @param request HttpServletRequest containing JWT token
	 * @return UsernamePasswordAuthenticationToken or null if token is invalid
	 */
	private UsernamePasswordAuthenticationToken getAuthentication(HttpServletRequest request) {
		// Get token from header
		String token = request.getHeader(SecurityConstants.HEADER_STRING);

		if (token != null) {
			// Remove token prefix (e.g., "Bearer ")
			token = token.replace(SecurityConstants.TOKEN_PREFIX, "");

			// Parse the token and get the subject (username/email)
			String user = Jwts.parser()
					.setSigningKey(SecurityConstants.getTokenSecret())
					.parseClaimsJws(token)
					.getBody()
					.getSubject();

			if (user != null) {
				// Fetch user entity from database
				UserEntity userEntity = userRepository.findByEmail(user);
				// If user not found, return null
				if (userEntity == null)
					return null;

				// Wrap UserEntity in UserPrincipal (Spring Security UserDetails)
				UserPrincipal userPrincipal = new UserPrincipal(userEntity);
				// Return authentication object with authorities
				return new UsernamePasswordAuthenticationToken(userPrincipal, null, userPrincipal.getAuthorities());
			}

			return null;
		}

		return null;
	}
}
