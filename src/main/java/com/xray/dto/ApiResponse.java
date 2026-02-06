package com.xray.dto;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper for consistent response format.
 */
public class ApiResponse<T> {

    public boolean success;
    
    public String message;
    
    public T data;
    
    public LocalDateTime timestamp;

    /**
     * Default constructor
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor for successful response with data
     */
    public ApiResponse(T data) {
        this();
        this.success = true;
        this.data = data;
    }

    /**
     * Constructor for successful response with data and message
     */
    public ApiResponse(T data, String message) {
        this(data);
        this.message = message;
    }

    /**
     * Constructor for error response
     */
    public ApiResponse(String message, boolean success) {
        this();
        this.success = success;
        this.message = message;
    }

    /**
     * Create successful response
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data);
    }

    /**
     * Create successful response with message
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(data, message);
    }

    /**
     * Create error response
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(message, false);
    }

    @Override
    public String toString() {
        return String.format("ApiResponse{success=%s, message='%s', timestamp=%s}", 
                           success, message, timestamp);
    }
}