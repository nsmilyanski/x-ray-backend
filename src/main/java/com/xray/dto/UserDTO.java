package com.xray.dto;

import com.xray.entity.User;
import com.xray.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for User entity.
 * Used for API responses and excludes sensitive information like password hashes.
 */
public class UserDTO {

    public Long id;

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    public String email;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    public String name;

    public UserRole role;

    public Boolean active;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    /**
     * Default constructor
     */
    public UserDTO() {
    }

    /**
     * Constructor from User entity
     */
    public UserDTO(User user) {
        if (user != null) {
            this.id = user.id;
            this.email = user.email;
            this.name = user.name;
            this.role = user.role;
            this.active = user.active;
            this.createdAt = user.createdAt;
            this.updatedAt = user.updatedAt;
        }
    }

    /**
     * Create UserDTO from User entity
     */
    public static UserDTO from(User user) {
        return new UserDTO(user);
    }

    /**
     * Convert to User entity (for updates)
     */
    public User toEntity() {
        User user = new User();
        user.id = this.id;
        user.email = this.email;
        user.name = this.name;
        user.role = this.role != null ? this.role : UserRole.TECHNICIAN;
        user.active = this.active != null ? this.active : true;
        return user;
    }

    @Override
    public String toString() {
        return String.format("UserDTO{id=%d, email='%s', name='%s', role=%s}", 
                           id, email, name, role);
    }
}