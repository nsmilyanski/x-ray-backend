package com.xray.exception;

import com.xray.dto.ApiResponse;
import io.quarkus.logging.Log;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

/**
 * Global exception handler for REST endpoints.
 * Provides consistent error responses across the application.
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        Log.error("Exception occurred: " + exception.getMessage(), exception);

        if (exception instanceof AuthenticationException) {
            return createErrorResponse(Response.Status.UNAUTHORIZED, exception.getMessage());
        }

        if (exception instanceof ResourceNotFoundException) {
            return createErrorResponse(Response.Status.NOT_FOUND, exception.getMessage());
        }

        if (exception instanceof DuplicateResourceException) {
            return createErrorResponse(Response.Status.CONFLICT, exception.getMessage());
        }

        if (exception instanceof FileProcessingException) {
            return createErrorResponse(Response.Status.BAD_REQUEST, exception.getMessage());
        }

        if (exception instanceof ConstraintViolationException) {
            return handleValidationException((ConstraintViolationException) exception);
        }

        if (exception instanceof IllegalArgumentException) {
            return createErrorResponse(Response.Status.BAD_REQUEST, exception.getMessage());
        }

        // Generic internal server error
        return createErrorResponse(
            Response.Status.INTERNAL_SERVER_ERROR, 
            "An internal server error occurred. Please try again later."
        );
    }

    /**
     * Handle validation exceptions
     */
    private Response handleValidationException(ConstraintViolationException exception) {
        String validationErrors = exception.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));

        String message = "Validation failed: " + validationErrors;
        return createErrorResponse(Response.Status.BAD_REQUEST, message);
    }

    /**
     * Create consistent error response
     */
    private Response createErrorResponse(Response.Status status, String message) {
        ApiResponse<Object> errorResponse = ApiResponse.error(message);
        return Response.status(status)
                .entity(errorResponse)
                .build();
    }
}