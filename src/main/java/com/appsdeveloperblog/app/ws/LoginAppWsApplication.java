package com.appsdeveloperblog.app.ws;

import javax.servlet.http.HttpServlet;

import com.appsdeveloperblog.app.ws.service.EmailService;
import com.appsdeveloperblog.app.ws.ui.controller.UserController;
import com.appsdeveloperblog.app.ws.ui.model.request.MailRequest;
import com.appsdeveloperblog.app.ws.ui.model.response.MailResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.appsdeveloperblog.app.ws.security.AppProperties;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.Map;

// Marks this class as the main entry point for a Spring Boot application.
// It triggers component scanning, auto-configuration, and allows beans to be defined.
@SpringBootApplication
public class LoginAppWsApplication {

	// Main method – execution starts from here.
	// SpringApplication.run() bootstraps the Spring Boot application,
	// starting the embedded server (like Tomcat) and initializing the context.
	public static void main(String[] args) {
		SpringApplication.run(LoginAppWsApplication.class, args);
	}

	// Define a BCryptPasswordEncoder bean.
	// This will be used throughout the application wherever password hashing is required
	// (e.g., encoding user passwords before saving to the database).
	@Bean
	public BCryptPasswordEncoder bCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Register a custom SpringApplicationContext bean.
	// This helps in accessing the ApplicationContext statically from anywhere in the app.
	@Bean
	public SpringApplicationContext springApplicationContext() {
		return new SpringApplicationContext();
	}

	// Define a bean for AppProperties class with the name "AppProperties".
	// This will load custom application properties (e.g., token expiration time, secret keys, etc.)
	// that can be injected wherever needed.
	@Bean(name="AppProperties")
	public AppProperties getAppProperties() {
		return new AppProperties();
	}
}
