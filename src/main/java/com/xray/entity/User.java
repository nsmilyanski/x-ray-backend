package com.xray.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User entity representing system users with different roles.
 * Integrates with Quarkus Security JPA for authentication.
 */
@Entity
@Table(name = "users")
@UserDefinition
public class User extends PanacheEntity {

    /**
     * User email address (used as username for authentication)
     */
    @Column(unique = true, nullable = false)
    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    @Username
    public String email;

    /**
     * Full name of the user
     */
    @Column(nullable = false)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    public String name;

    /**
     * Hashed password for local authentication
     */
    @Column(name = "password_hash")
    @JsonIgnore
    @Password
    public String passwordHash;

    /**
     * User role for authorization (doctor, radiologist, technician, admin)
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    public UserRole role = UserRole.TECHNICIAN;
    
    /**
     * Get role as string for Quarkus Security JPA
     */
    @Roles
    public String getRoles() {
        return role != null ? role.toString() : UserRole.TECHNICIAN.toString();
    }

    /**
     * Keycloak user ID for external authentication
     */
    @Column(name = "keycloak_id")
    public String keycloakId;

    /**
     * Whether the user account is active
     */
    @Column(nullable = false)
    public Boolean active = true;

    /**
     * Timestamp when the user was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public LocalDateTime createdAt;

    /**
     * Timestamp when the user was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt;

    /**
     * Analysis results created by this user
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    public List<AnalysisResult> analysisResults;

    /**
     * Default constructor
     */
    public User() {
    }

    /**
     * Constructor with essential fields
     */
    public User(String email, String name, UserRole role) {
        this.email = email;
        this.name = name;
        this.role = role;
    }

    /**
     * Find user by email address
     */
    public static User findByEmail(String email) {
        return find("email", email).firstResult();
    }

    /**
     * Find user by Keycloak ID
     */
    public static User findByKeycloakId(String keycloakId) {
        return find("keycloakId", keycloakId).firstResult();
    }

    /**
     * Find all active users
     */
    public static List<User> findAllActive() {
        return find("active", true).list();
    }

    /**
     * Find users by role
     */
    public static List<User> findByRole(UserRole role) {
        return find("role", role).list();
    }

    /**
     * Check if user has specific role
     */
    public boolean hasRole(UserRole requiredRole) {
        return this.role == requiredRole;
    }

    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    /**
     * Check if user can access medical data
     */
    public boolean canAccessMedicalData() {
        return this.role == UserRole.DOCTOR || 
               this.role == UserRole.RADIOLOGIST || 
               this.role == UserRole.ADMIN;
    }

    /**
     * Deactivate user account
     */
    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Activate user account
     */
    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("User{id=%d, email='%s', name='%s', role=%s, active=%s}", 
                           id, email, name, role, active);
    }
}