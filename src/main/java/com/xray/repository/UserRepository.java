package com.xray.repository;

import com.xray.entity.User;
import com.xray.entity.UserRole;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity operations.
 * Extends PanacheRepository to provide CRUD operations and custom queries.
 */
@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    /**
     * Find user by email address
     */
    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    /**
     * Find user by Keycloak ID
     */
    public Optional<User> findByKeycloakId(String keycloakId) {
        return find("keycloakId", keycloakId).firstResultOptional();
    }

    /**
     * Find all active users
     */
    public List<User> findAllActive() {
        return find("active", true).list();
    }

    /**
     * Find users by role
     */
    public List<User> findByRole(UserRole role) {
        return find("role", role).list();
    }

    /**
     * Find active users by role
     */
    public List<User> findActiveByRole(UserRole role) {
        return find("role = ?1 AND active = true", role).list();
    }

    /**
     * Check if email already exists
     */
    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }

    /**
     * Check if Keycloak ID already exists
     */
    public boolean existsByKeycloakId(String keycloakId) {
        return count("keycloakId", keycloakId) > 0;
    }

    /**
     * Count users by role
     */
    public long countByRole(UserRole role) {
        return count("role", role);
    }

    /**
     * Count active users
     */
    public long countActive() {
        return count("active", true);
    }

    /**
     * Find users created after a specific date
     */
    public List<User> findRecentUsers(int limit) {
        return find("ORDER BY createdAt DESC")
                .page(0, limit)
                .list();
    }

    /**
     * Search users by name or email (case-insensitive)
     */
    public List<User> searchByNameOrEmail(String searchTerm) {
        String searchPattern = "%" + searchTerm.toLowerCase() + "%";
        return find("LOWER(name) LIKE ?1 OR LOWER(email) LIKE ?1", searchPattern).list();
    }

    /**
     * Deactivate user by ID
     */
    public boolean deactivateUser(Long userId) {
        return update("active = false WHERE id = ?1", userId) > 0;
    }

    /**
     * Activate user by ID
     */
    public boolean activateUser(Long userId) {
        return update("active = true WHERE id = ?1", userId) > 0;
    }
}