package com.xray.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.xray.entity.UserRole;
import com.xray.util.UserRoleDeserializer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for user signup requests.
 */
public class SignupRequest {

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    public String email;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    public String name;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    public String password;

    @JsonDeserialize(using = UserRoleDeserializer.class)
    public UserRole role = UserRole.TECHNICIAN; // Default role

    /**
     * Default constructor
     */
    public SignupRequest() {
    }

    /**
     * Constructor with fields
     */
    public SignupRequest(String email, String name, String password, UserRole role) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.role = role != null ? role : UserRole.TECHNICIAN;
    }

    @Override
    public String toString() {
        return String.format("SignupRequest{email='%s', name='%s', role=%s}", email, name, role);
    }
}