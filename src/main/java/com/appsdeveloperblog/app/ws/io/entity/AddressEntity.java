package com.appsdeveloperblog.app.ws.io.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

import com.appsdeveloperblog.app.ws.shared.dto.UserDto;

import java.io.Serializable;
// Marks this class as a JPA Entity so it maps to a database table.
@Entity
// Specifies the database table name as "addresses".
@Table(name = "addresses")
// Lombok annotations to auto-generate getters and setters.
@Getter
@Setter
public class AddressEntity implements Serializable {

    // Primary key for the "addresses" table.
    @Id
    // Auto-generates unique IDs for each address record.
    @GeneratedValue
    private long id;

    // Public unique address identifier (not DB ID).
    // Useful when exposing address info via APIs instead of exposing DB IDs.
    @Column(length=30, nullable=false)
    private String addressId;

    // City name of the address, required, max 15 characters.
    @Column(length=15, nullable=false)
    private String city;

    // Country name, required, max 15 characters.
    @Column(length=15, nullable=false)
    private String country;

    // Street name or line of the address, required, max 100 characters.
    @Column(length=100, nullable=false)
    private String streetName;

    // Postal/ZIP code of the address, required, max 7 characters.
    @Column(length=7, nullable=false)
    private String postalCode;

    // Address type (e.g., "home", "office"), required, max 10 characters.
    @Column(length=10, nullable=false)
    private String type;

    // Many-to-One relationship with UserEntity.
    // Many addresses can belong to a single user.
    // The foreign key column "users_id" links this entity to the "users" table.
    @ManyToOne
    @JoinColumn(name="users_id")
    private UserEntity userDetails;
}

