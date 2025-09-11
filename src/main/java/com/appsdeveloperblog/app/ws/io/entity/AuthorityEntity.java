package com.appsdeveloperblog.app.ws.io.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;

// Marks this class as a JPA Entity (maps to a DB table).
@Entity
// Specifies that this entity will be mapped to the "authorities" table in the database.
@Table(name="authorities")
// Lombok annotations to automatically generate getters and setters.
@Getter
@Setter
public class AuthorityEntity implements Serializable {

	// Serializable ID ensures compatibility during serialization/deserialization.
	// Helps when the class structure changes across different versions.
	private static final long serialVersionUID = -1965147024258008168L;

	// Primary key for the "authorities" table.
	@Id
	// Auto-generates ID values using the database's default generation strategy.
	@GeneratedValue(strategy=GenerationType.AUTO)
	private long id;

	/*
	 * NOTE:
	 * Typically, an "Authority" (or "Role") entity will also contain:
	 * - a role/authority name (e.g., "ROLE_ADMIN", "ROLE_USER"),
	 * - possibly a description,
	 * - and a mapping to users (Many-to-Many with UserEntity).
	 *
	 * For example:
	 *   @Column(nullable=false, length=20)
	 *   private String name;
	 *
	 *   @ManyToMany(mappedBy="roles")
	 *   private List<UserEntity> users;
	 *
	 * Without these, this entity only holds an auto-generated ID.
	 */
}
