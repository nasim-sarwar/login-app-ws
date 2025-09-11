package com.appsdeveloperblog.app.ws.security;


import java.io.IOException;
import java.nio.file.attribute.UserPrincipal;
import java.util.ArrayList;
import java.util.Date;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.appsdeveloperblog.app.ws.SpringApplicationContext;
import com.appsdeveloperblog.app.ws.service.UserService;
import com.appsdeveloperblog.app.ws.shared.dto.UserDto;
import com.appsdeveloperblog.app.ws.ui.model.request.UserLoginRequestModel;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

// Custom authentication filter extending Spring Security's UsernamePasswordAuthenticationFilter
// Responsible for handling login requests and generating JWT tokens on successful authentication
public class AuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    // AuthenticationManager handles the verification of user credentials
    private final AuthenticationManager authenticationManager;

    // Constructor to inject the AuthenticationManager
    public AuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    /**
     * Called when a login request is made.
     * Attempts to authenticate the user by reading login credentials from the request.
     *
     * @param req HttpServletRequest containing login credentials (email and password)
     * @param res HttpServletResponse
     * @return Authentication object if authentication succeeds
     * @throws AuthenticationException if authentication fails
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest req,
                                                HttpServletResponse res) throws AuthenticationException {
        try {
            // Parse JSON request body into UserLoginRequestModel
            UserLoginRequestModel creds = new ObjectMapper()
                    .readValue(req.getInputStream(), UserLoginRequestModel.class);

            // Authenticate using AuthenticationManager
            // UsernamePasswordAuthenticationToken holds email, password, and authorities (empty here)
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            creds.getEmail(),
                            creds.getPassword(),
                            new ArrayList<>())
            );

        } catch (IOException e) {
            // Wrap IOException in a runtime exception
            throw new RuntimeException(e);
        }
    }

    /**
     * Called after successful authentication.
     * Generates a JWT token and adds it to the response headers.
     *
     * @param req HttpServletRequest
     * @param res HttpServletResponse
     * @param chain FilterChain
     * @param auth Authentication object containing the authenticated user details
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest req,
                                            HttpServletResponse res,
                                            FilterChain chain,
                                            Authentication auth) throws IOException, ServletException {

        // Extract username (email) from the authenticated user
        String userName = ((User) auth.getPrincipal()).getUsername();

        // Generate JWT token with username as subject and set expiration
        String token = Jwts.builder()
                .setSubject(userName)
                .setExpiration(new Date(System.currentTimeMillis() + SecurityConstants.EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SecurityConstants.getTokenSecret())
                .compact();

        // Fetch UserService bean from Spring context
        UserService userService = (UserService) SpringApplicationContext.getBean("userServiceImp");
        // Get user details to include in the response
        UserDto userDto = userService.getUser(userName);

        // Add JWT token and userId to response headers
        res.addHeader(SecurityConstants.HEADER_STRING, SecurityConstants.TOKEN_PREFIX + token);
        res.addHeader("UserID", userDto.getUserId());
    }
}
