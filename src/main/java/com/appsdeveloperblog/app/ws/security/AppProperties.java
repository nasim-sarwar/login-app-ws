package com.appsdeveloperblog.app.ws.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

// Marks this class as a Spring component so it can be injected as a bean where needed
@Component
public class AppProperties {

	// Injects the Spring Environment object, which allows access to properties
	// defined in application.properties or application.yml
	@Autowired
	private Environment env;

	/**
	 * Retrieves the JWT token secret from the application properties.
	 * Property key in application.properties/application.yml: "tokenSecret"
	 *
	 * @return the token secret string
	 */
	public String getTokenSecret() {
		return env.getProperty("tokenSecret");
	}
}
