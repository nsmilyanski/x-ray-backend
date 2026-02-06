package com.xray.resource;

import com.xray.dto.AnalysisResultDTO;
import com.xray.dto.ApiResponse;
import com.xray.entity.AnalysisType;
import com.xray.service.AnalysisService;
import io.quarkus.logging.Log;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.ParameterIn;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.jboss.resteasy.reactive.RestForm;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

/**
 * REST endpoints for X-ray analysis operations.
 * Handles image upload, analysis processing, and result retrieval.
 */
@Path("/api/analysis")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Analysis", description = "X-ray image analysis endpoints")
public class AnalysisResource {

    @Inject
    AnalysisService analysisService;

    @Inject
    jakarta.enterprise.inject.Instance<JsonWebToken> jwt;

    /**
     * Upload and analyze X-ray image
     */
    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Upload and analyze X-ray image", 
              description = "Upload an X-ray image for AI-powered pathology detection")
    public Response uploadAndAnalyze(
            @RestForm("file") FileUpload file,
            @RestForm("type") @DefaultValue("chest") String analysisType) {
        
        Long userId = getUserId();
        Log.info("Analysis upload request from user: " + userId + ", type: " + analysisType);

        try {
            // Validate file upload
            if (file == null || file.uploadedFile() == null) {
                throw new IllegalArgumentException("No file uploaded");
            }

            // Read file data
            byte[] imageData = Files.readAllBytes(file.uploadedFile());
            String fileName = file.fileName();

            // Parse analysis type
            AnalysisType type = AnalysisType.fromString(analysisType);

            // Process the analysis
            AnalysisResultDTO result = analysisService.uploadAndAnalyze(imageData, fileName, type, userId);

            Log.info("Analysis created with ID: " + result.id + " for user: " + userId);
            return Response.ok(ApiResponse.success(result, "Analysis started successfully")).build();

        } catch (IOException e) {
            Log.error("Failed to read uploaded file", e);
            throw new RuntimeException("Failed to process uploaded file");
        } catch (Exception e) {
            Log.error("Analysis upload failed for user: " + userId, e);
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Get analysis results with pagination and filtering
     */
    @GET
    @Path("/results")
    @Operation(summary = "Get analysis results", 
              description = "Retrieve paginated analysis results with optional filtering")
    public Response getAnalysisResults(
            @QueryParam("type") String analysisType,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {

        Long userId = getUserId();
        Log.info("Getting analysis results for user: " + userId + ", type: " + analysisType + 
                 ", page: " + page + ", size: " + size);

        try {
            // Validate pagination parameters
            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 20; // Limit page size

            AnalysisType type = analysisType != null ? AnalysisType.fromString(analysisType) : null;
            
            List<AnalysisResultDTO> results = analysisService.getAnalysisResults(userId, type, page, size);
            long totalCount = analysisService.getAnalysisCount(userId, type);
            
            Log.info("Retrieved " + results.size() + " results out of " + totalCount + " total for user: " + userId);

            // Create response with pagination metadata
            var responseData = java.util.Map.of(
                "results", results,
                "pagination", java.util.Map.of(
                    "page", page,
                    "size", size,
                    "total", totalCount,
                    "hasNext", (page + 1) * size < totalCount
                )
            );

            return Response.ok(ApiResponse.success(responseData)).build();

        } catch (Exception e) {
            Log.error("Failed to get analysis results for user: " + userId, e);
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Get specific analysis result by ID
     */
    @GET
    @Path("/results/{id}")
    @Operation(summary = "Get analysis result by ID", 
              description = "Retrieve a specific analysis result with all predictions")
    public Response getAnalysisResult(@PathParam("id") Long id) {

        Long userId = getUserId();
        Log.debug("Getting analysis result ID: " + id + " for user: " + userId);

        try {
            AnalysisResultDTO result = analysisService.getAnalysisResult(id, userId);
            return Response.ok(ApiResponse.success(result)).build();

        } catch (Exception e) {
            Log.warn("Failed to get analysis result ID: " + id + " for user: " + userId + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Delete analysis result
     */
    @DELETE
    @Path("/results/{id}")
    @Operation(summary = "Delete analysis result", 
              description = "Delete an analysis result and associated files")
    public Response deleteAnalysisResult(@PathParam("id") Long id) {

        Long userId = getUserId();
        Log.info("Deleting analysis result ID: " + id + " for user: " + userId);

        try {
            analysisService.deleteAnalysisResult(id, userId);
            
            return Response.ok(ApiResponse.success(null, "Analysis result deleted successfully")).build();

        } catch (Exception e) {
            Log.warn("Failed to delete analysis result ID: " + id + " for user: " + userId + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Get analysis statistics for dashboard
     */
    @GET
    @Path("/statistics")
    @Operation(summary = "Get analysis statistics", 
              description = "Get analysis statistics for dashboard display")
    public Response getAnalysisStatistics() {
        Long userId = getUserId();
        Log.debug("Getting analysis statistics for user: " + userId);

        try {
            Object[] stats = analysisService.getAnalysisStatistics();
            
            var statisticsData = java.util.Map.of(
                "total", stats[0],
                "completed", stats[1],
                "pending", stats[2],
                "processing", stats[3],
                "failed", stats[4],
                "userId", userId
            );

            return Response.ok(ApiResponse.success(statisticsData)).build();

        } catch (Exception e) {
            Log.error("Failed to get analysis statistics for user: " + userId, e);
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Retry failed analysis
     */
    @POST
    @Path("/results/{id}/retry")
    @Operation(summary = "Retry failed analysis", 
              description = "Retry processing for a failed analysis")
    public Response retryAnalysis(@PathParam("id") Long id) {

        Long userId = getUserId();
        Log.info("Retrying analysis ID: " + id + " for user: " + userId);

        try {
            analysisService.retryAnalysis(id);
            
            return Response.ok(ApiResponse.success(null, "Analysis retry started")).build();

        } catch (Exception e) {
            Log.warn("Failed to retry analysis ID: " + id + " for user: " + userId + " - " + e.getMessage());
            throw e; // Let GlobalExceptionHandler handle it
        }
    }

    /**
     * Get supported analysis types
     */
    @GET
    @Path("/types")
    @Operation(summary = "Get supported analysis types", 
              description = "Get list of supported analysis types and their descriptions")
    public Response getAnalysisTypes() {
        Log.debug("Getting supported analysis types");

        var analysisTypes = java.util.List.of(
            java.util.Map.of(
                "type", "chest",
                "name", "Chest X-ray",
                "description", "AI-powered chest X-ray pathology detection",
                "hasModel", true,
                "supportedFormats", java.util.List.of("PNG", "JPG", "JPEG", "TIFF")
            ),
            java.util.Map.of(
                "type", "brain",
                "name", "Brain Imaging",
                "description", "Brain imaging analysis (coming soon)",
                "hasModel", false,
                "supportedFormats", java.util.List.of("PNG", "JPG", "JPEG", "DICOM")
            ),
            java.util.Map.of(
                "type", "dental",
                "name", "Dental X-ray",
                "description", "Dental X-ray analysis (coming soon)",
                "hasModel", false,
                "supportedFormats", java.util.List.of("PNG", "JPG", "JPEG")
            )
        );

        return Response.ok(ApiResponse.success(analysisTypes)).build();
    }

    /**
     * Extract user ID from JWT token
     */
    private Long getUserId() {
        try {
            if (!jwt.isResolvable()) {
                Log.warn("JWT not resolvable, using default user ID for tests");
                return 1L;
            }
            
            JsonWebToken token = jwt.get();
            Log.debug("JWT token subject: " + token.getSubject());
            Log.debug("JWT token claims: " + token.getClaimNames());
            
            Object userIdClaim = token.getClaim("userId");
            Log.debug("UserID claim value: " + userIdClaim + " (type: " + (userIdClaim != null ? userIdClaim.getClass().getSimpleName() : "null") + ")");
            
            if (userIdClaim instanceof Number) {
                return ((Number) userIdClaim).longValue();
            } else if (userIdClaim instanceof String) {
                return Long.parseLong((String) userIdClaim);
            } else if (userIdClaim != null) {
                // Handle JSON numeric types that might not be instanceof Number
                try {
                    return Long.valueOf(userIdClaim.toString());
                } catch (NumberFormatException e) {
                    Log.error("Cannot convert userId claim to Long: " + userIdClaim + " (type: " + userIdClaim.getClass().getSimpleName() + ")");
                    throw new IllegalStateException("Invalid userId claim format in JWT token");
                }
            } else if (userIdClaim == null) {
                // If userId claim is missing, try to extract from subject or other claims
                String subject = token.getSubject();
                if (subject != null && subject.matches("\\d+")) {
                    return Long.parseLong(subject);
                }
                // Fallback - return user ID 1 for now
                Log.warn("No userId claim found, using default user ID 1");
                return 1L;
            } else {
                Log.error("Invalid userId claim type: " + userIdClaim.getClass().getSimpleName());
                throw new IllegalStateException("Invalid userId claim in JWT token");
            }
        } catch (Exception e) {
            Log.error("Failed to extract user ID from JWT token", e);
            throw new IllegalStateException("Invalid JWT token: " + e.getMessage());
        }
    }
}