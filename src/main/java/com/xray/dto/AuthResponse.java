package com.xray.dto;

/**
 * Data Transfer Object for authentication responses.
 * Contains JWT token and user information after successful authentication.
 */
public class AuthResponse {

    public String token;
    
    public String tokenType = "Bearer";
    
    public UserDTO user;
    
    public Long expiresIn; // Token expiration time in seconds

    /**
     * Default constructor
     */
    public AuthResponse() {
    }

    /**
     * Constructor with token and user
     */
    public AuthResponse(String token, UserDTO user, Long expiresIn) {
        this.token = token;
        this.user = user;
        this.expiresIn = expiresIn;
    }

    @Override
    public String toString() {
        return String.format("AuthResponse{tokenType='%s', user=%s, expiresIn=%d}", 
                           tokenType, user, expiresIn);
    }
}