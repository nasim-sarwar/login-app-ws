package com.appsdeveloperblog.app.ws.io.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;

// Marks this class as a JPA Entity (maps to a database table)
@Entity
// Specifies the database table name as "roles"
@Table(name = "roles")
// Lombok annotations to automatically generate getters and setters
@Getter
@Setter
public class RoleEntity implements Serializable {

	// Serializable ID ensures version compatibility during serialization/deserialization
	private static final long serialVersionUID = 3626115357009129227L;

	// Primary key for the "roles" table
	@Id
	// Auto-generates unique IDs using the database's default strategy
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long id;

	/*
	 * Typically, a Role entity should also have:
	 * - a name field (e.g., "ROLE_USER", "ROLE_ADMIN") to identify the role
	 * - a description (optional)
	 * - a mapping to users (Many-to-Many relationship with UserEntity)
	 *
	 * Example:
	 * @Column(nullable = false, length = 20)
	 * private String name;
	 *
	 * @ManyToMany(mappedBy = "roles")
	 * private List<UserEntity> users;
	 *
	 * Without these, the Role entity only contains an auto-generated ID.
	 */
}

