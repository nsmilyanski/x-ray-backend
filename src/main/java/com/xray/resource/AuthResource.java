package com.xray.resource;

import com.xray.dto.*;
import com.xray.service.AuthService;
import io.quarkus.logging.Log;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * REST endpoints for authentication operations.
 * Handles user login, registration, and current user information.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
public class AuthResource {

    @Inject
    AuthService authService;

    /**
     * User login endpoint
     */
    @POST
    @Path("/login")
    @Operation(summary = "User login", description = "Authenticate user with email and password")
    public Response login(@Valid LoginRequest request) {
        Log.info("Login attempt for user: " + request.email);
        
        try {
            AuthResponse authResponse = authService.login(request);
            Log.info("Login successful for user: " + request.email);
            
            return Response.ok(com.xray.dto.ApiResponse.success(authResponse, "Login successful"))
                    .build();
                    
        } catch (Exception e) {
            Log.warn("Login failed for user: " + request.email + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * User registration endpoint
     */
    @POST
    @Path("/signup")
    @Operation(summary = "User registration", description = "Register a new user account")
    public Response signup(@Valid SignupRequest request) {
        Log.info("Registration attempt for user: " + request.email);
        
        try {
            AuthResponse authResponse = authService.signup(request);
            Log.info("Registration successful for user: " + request.email);
            
            return Response.status(Response.Status.CREATED)
                    .entity(com.xray.dto.ApiResponse.success(authResponse, "Registration successful"))
                    .build();
                    
        } catch (Exception e) {
            Log.warn("Registration failed for user: " + request.email + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Get current user information
     */
    @GET
    @Path("/me")
    @Authenticated
    @Operation(summary = "Get current user", description = "Get information about the currently authenticated user")
    public Response getCurrentUser(@Context SecurityContext securityContext) {
        String userEmail = securityContext.getUserPrincipal().getName();
        Log.debug("Getting current user info for: " + userEmail);
        
        try {
            UserDTO userDTO = authService.getCurrentUser(userEmail);
            
            return Response.ok(com.xray.dto.ApiResponse.success(userDTO))
                    .build();
                    
        } catch (Exception e) {
            Log.warn("Failed to get current user info for: " + userEmail + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Logout endpoint (for client-side token cleanup)
     */
    @POST
    @Path("/logout")
    @Authenticated
    @Operation(summary = "User logout", description = "Logout current user (client should discard token)")
    public Response logout(@Context SecurityContext securityContext) {
        String userEmail = securityContext.getUserPrincipal().getName();
        Log.info("Logout for user: " + userEmail);
        
        // In JWT-based authentication, logout is typically handled client-side
        // by discarding the token. Server-side logout would require token blacklisting.
        
        return Response.ok(com.xray.dto.ApiResponse.success(null, "Logout successful"))
                .build();
    }

    /**
     * Refresh token endpoint (placeholder for future implementation)
     */
    @POST
    @Path("/refresh")
    @Authenticated
    @Operation(summary = "Refresh token", description = "Refresh the authentication token")
    public Response refreshToken(@Context SecurityContext securityContext) {
        String userEmail = securityContext.getUserPrincipal().getName();
        Log.debug("Token refresh request for user: " + userEmail);
        
        try {
            // Get current user and generate new token
            UserDTO userDTO = authService.getCurrentUser(userEmail);
            
            // For now, return the current user info
            // In a full implementation, you would generate a new token here
            return Response.ok(com.xray.dto.ApiResponse.success(userDTO, "Token refresh not yet implemented"))
                    .build();
                    
        } catch (Exception e) {
            Log.warn("Token refresh failed for user: " + userEmail + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Health check for authentication service
     */
    @GET
    @Path("/health")
    @Operation(summary = "Auth service health", description = "Check if authentication service is healthy")
    public Response health() {
        return Response.ok(com.xray.dto.ApiResponse.success(
            java.util.Map.of(
                "status", "healthy",
                "service", "authentication",
                "timestamp", java.time.LocalDateTime.now()
            )
        )).build();
    }
}