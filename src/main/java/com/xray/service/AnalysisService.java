package com.xray.service;

import com.xray.dto.AnalysisResultDTO;
import com.xray.entity.*;
import com.xray.exception.FileProcessingException;
import com.xray.exception.ResourceNotFoundException;
import com.xray.ml.SimpleMLInferenceService;
import com.xray.dto.PredictionDTO;
import com.xray.repository.AnalysisResultRepository;
import com.xray.repository.PredictionRepository;
import com.xray.repository.UserRepository;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.quarkus.arc.Arc;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service for handling X-ray analysis operations.
 * Manages file upload, ML processing, and result storage.
 */
@ApplicationScoped
public class AnalysisService {

    @Inject
    AnalysisResultRepository analysisResultRepository;

    @Inject
    PredictionRepository predictionRepository;

    @Inject
    UserRepository userRepository;

    @Inject
    SimpleMLInferenceService mlInferenceService;

    @ConfigProperty(name = "app.file-storage.base-path")
    String fileStorageBasePath;

    @ConfigProperty(name = "app.file-storage.max-file-size")
    String maxFileSize;

    /**
     * Upload and analyze X-ray image
     */
    @Transactional
    public AnalysisResultDTO uploadAndAnalyze(byte[] imageData, String fileName, 
                                             AnalysisType type, Long userId) {
        Log.info("Starting analysis for file: " + fileName + ", type: " + type + ", user: " + userId);

        // Validate user
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        // Validate file
        validateImageFile(imageData, fileName);

        // Create analysis result record
        AnalysisResult analysisResult = new AnalysisResult(type, fileName, user);
        analysisResult.status = AnalysisStatus.PENDING;
        analysisResultRepository.persist(analysisResult);

        try {
            // Save file to storage
            String savedFilePath = saveImageFile(imageData, fileName, analysisResult.id);
            analysisResult.imageUrl = savedFilePath;
            analysisResultRepository.persist(analysisResult);

            // Start ML processing asynchronously
            processImageAsync(analysisResult);

            Log.info("Analysis created with ID: " + analysisResult.id);
            return AnalysisResultDTO.from(analysisResult);

        } catch (Exception e) {
            Log.error("Error processing analysis: " + e.getMessage(), e);
            analysisResult.status = AnalysisStatus.FAILED;
            analysisResultRepository.persist(analysisResult);
            throw new FileProcessingException("Failed to process image: " + e.getMessage());
        }
    }

    /**
     * Get analysis results for a user with pagination and filtering
     */
    public List<AnalysisResultDTO> getAnalysisResults(Long userId, AnalysisType type, 
                                                     int page, int size) {
        List<AnalysisResult> results = analysisResultRepository
                .findByUserIdAndType(userId, type, page, size);

        return results.stream()
                .map(AnalysisResultDTO::from)
                .collect(Collectors.toList());
    }

    /**
     * Get specific analysis result by ID
     */
    public AnalysisResultDTO getAnalysisResult(Long id, Long userId) {
        AnalysisResult result = analysisResultRepository.findByIdWithPredictions(id)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis result not found with ID: " + id));

        // Check if user owns this analysis or has admin access
        if (!result.user.id.equals(userId) && !isAdminUser(userId)) {
            throw new ResourceNotFoundException("Analysis result not found with ID: " + id);
        }

        return AnalysisResultDTO.from(result);
    }

    /**
     * Delete analysis result
     */
    @Transactional
    public void deleteAnalysisResult(Long id, Long userId) {
        AnalysisResult result = analysisResultRepository.findById(id);
        if (result == null) {
            throw new ResourceNotFoundException("Analysis result not found with ID: " + id);
        }

        // Check if user owns this analysis or has admin access
        if (!result.user.id.equals(userId) && !isAdminUser(userId)) {
            throw new ResourceNotFoundException("Analysis result not found with ID: " + id);
        }

        // Delete associated file
        if (result.imageUrl != null) {
            deleteImageFile(result.imageUrl);
        }

        // Delete from database (cascades to predictions)
        analysisResultRepository.delete(result);
        Log.info("Deleted analysis result with ID: " + id);
    }

    /**
     * Get analysis count for user
     */
    public long getAnalysisCount(Long userId, AnalysisType type) {
        return analysisResultRepository.countByUserIdAndType(userId, type);
    }

    /**
     * Process image with ML model asynchronously
     */
    private void processImageAsync(AnalysisResult analysisResult) {
        // Get a reference to self to ensure transactional methods work properly
        AnalysisService self = Arc.container().instance(AnalysisService.class).get();
        
        CompletableFuture.runAsync(() -> {
            try {
                Log.info("Starting ML processing for analysis ID: " + analysisResult.id);
                
                // Update status to processing
                self.updateAnalysisStatus(analysisResult.id, AnalysisStatus.PROCESSING);

                // Call ML service for prediction
                Log.info("Reading image data from: " + analysisResult.imageUrl);
                byte[] imageData = Files.readAllBytes(Paths.get(analysisResult.imageUrl));
                Log.info("Calling ML service for analysis ID: " + analysisResult.id);
                List<PredictionDTO> predictions = mlInferenceService.analyzeImage(imageData, analysisResult.imageName, analysisResult.type);
                Log.info("ML service returned " + predictions.size() + " predictions for analysis ID: " + analysisResult.id);

                // Save predictions to database
                Log.info("Saving predictions to database for analysis ID: " + analysisResult.id);
                self.savePredictionsFromDTO(analysisResult, predictions);
                Log.info("Predictions saved successfully for analysis ID: " + analysisResult.id);

                // Update analysis result with overall confidence and status
                Log.info("Updating analysis result for analysis ID: " + analysisResult.id);
                self.updateAnalysisWithDTOResults(analysisResult.id, predictions);

                Log.info("ML processing completed for analysis ID: " + analysisResult.id);

            } catch (Exception e) {
                Log.error("ML processing failed for analysis ID: " + analysisResult.id, e);
                self.updateAnalysisStatus(analysisResult.id, AnalysisStatus.FAILED);
            }
        });
    }

    /**
     * Update analysis status
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void updateAnalysisStatus(Long analysisId, AnalysisStatus status) {
        analysisResultRepository.updateStatus(analysisId, status);
    }


    /**
     * Validate uploaded image file
     */
    private void validateImageFile(byte[] imageData, String fileName) {
        if (imageData == null || imageData.length == 0) {
            throw new FileProcessingException("Image data is empty");
        }

        // Check file size (convert maxFileSize from string like "50MB" to bytes)
        long maxSizeBytes = parseFileSize(maxFileSize);
        if (imageData.length > maxSizeBytes) {
            throw new FileProcessingException("File size exceeds maximum limit of " + maxFileSize);
        }

        // Check file extension
        String lowerFileName = fileName.toLowerCase();
        if (!lowerFileName.endsWith(".png") && !lowerFileName.endsWith(".jpg") && 
            !lowerFileName.endsWith(".jpeg") && !lowerFileName.endsWith(".tiff")) {
            throw new FileProcessingException("Unsupported file format. Only PNG, JPG, JPEG, and TIFF are allowed");
        }
    }

    /**
     * Save image file to storage
     */
    private String saveImageFile(byte[] imageData, String fileName, Long analysisId) throws IOException {
        // Create storage directory if it doesn't exist
        Path storageDir = Paths.get(fileStorageBasePath);
        Files.createDirectories(storageDir);

        // Generate unique filename
        String extension = fileName.substring(fileName.lastIndexOf('.'));
        String uniqueFileName = "analysis_" + analysisId + "_" + System.currentTimeMillis() + extension;
        Path filePath = storageDir.resolve(uniqueFileName);

        // Write file
        Files.write(filePath, imageData);

        Log.info("Saved image file: " + filePath.toString());
        return filePath.toString();
    }

    /**
     * Delete image file from storage
     */
    private void deleteImageFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
            Log.info("Deleted image file: " + filePath);
        } catch (IOException e) {
            Log.warn("Failed to delete image file: " + filePath, e);
        }
    }

    /**
     * Parse file size string (e.g., "50MB") to bytes
     */
    private long parseFileSize(String fileSizeStr) {
        String upperStr = fileSizeStr.toUpperCase();
        if (upperStr.endsWith("MB")) {
            return Long.parseLong(upperStr.replace("MB", "")) * 1024 * 1024;
        } else if (upperStr.endsWith("KB")) {
            return Long.parseLong(upperStr.replace("KB", "")) * 1024;
        } else if (upperStr.endsWith("GB")) {
            return Long.parseLong(upperStr.replace("GB", "")) * 1024 * 1024 * 1024;
        } else {
            return Long.parseLong(upperStr); // Assume bytes
        }
    }

    /**
     * Check if user is admin
     */
    private boolean isAdminUser(Long userId) {
        User user = userRepository.findById(userId);
        return user != null && user.role == UserRole.ADMIN;
    }

    /**
     * Get analysis statistics
     */
    public Object[] getAnalysisStatistics() {
        return analysisResultRepository.getAnalysisStatistics();
    }

    /**
     * Retry failed analysis
     */
    @Transactional
    public void retryAnalysis(Long analysisId) {
        AnalysisResult analysisResult = analysisResultRepository.findById(analysisId);
        if (analysisResult == null) {
            throw new ResourceNotFoundException("Analysis result not found with ID: " + analysisId);
        }

        if (analysisResult.status != AnalysisStatus.FAILED) {
            throw new IllegalStateException("Can only retry failed analyses");
        }

        // Reset status and retry processing
        analysisResult.status = AnalysisStatus.PENDING;
        analysisResult.updatedAt = LocalDateTime.now();
        analysisResultRepository.persist(analysisResult);

        // Start processing again
        processImageAsync(analysisResult);
    }

    /**
     * Save predictions from DTO to database
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void savePredictionsFromDTO(AnalysisResult analysisResult, List<PredictionDTO> predictions) {
        for (PredictionDTO dto : predictions) {
            Prediction prediction = new Prediction();
            prediction.analysisResult = analysisResult;
            prediction.label = dto.label;
            prediction.confidence = dto.confidence;
            prediction.description = dto.description;
            prediction.severity = dto.severity;
            
            predictionRepository.persist(prediction);
        }
    }

    /**
     * Update analysis result with DTO results
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void updateAnalysisWithDTOResults(Long analysisId, List<PredictionDTO> predictions) {
        AnalysisResult analysisResult = analysisResultRepository.findById(analysisId);
        if (analysisResult != null && !predictions.isEmpty()) {
            // Use the highest confidence prediction as overall confidence
            double maxConfidence = predictions.stream()
                .mapToDouble(p -> p.confidence.doubleValue())
                .max()
                .orElse(0.0);
            
            analysisResult.confidence = BigDecimal.valueOf(maxConfidence);
            analysisResult.status = AnalysisStatus.COMPLETED;
            analysisResult.updatedAt = LocalDateTime.now();
            
            analysisResultRepository.persist(analysisResult);
        }
    }
}