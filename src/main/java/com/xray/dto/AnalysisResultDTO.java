package com.xray.dto;

import com.xray.entity.AnalysisResult;
import com.xray.entity.AnalysisStatus;
import com.xray.entity.AnalysisType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Data Transfer Object for AnalysisResult entity.
 * Used for API responses when returning analysis results.
 */
public class AnalysisResultDTO {

    public Long id;

    public AnalysisType type;

    public String imageUrl;

    @NotBlank(message = "Image name is required")
    public String imageName;

    @DecimalMin(value = "0.0", message = "Confidence must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Confidence must be at most 1.0")
    public BigDecimal confidence;

    public AnalysisStatus status;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    public Long userId;

    public List<PredictionDTO> predictions;

    /**
     * Default constructor
     */
    public AnalysisResultDTO() {
    }

    /**
     * Constructor from AnalysisResult entity
     */
    public AnalysisResultDTO(AnalysisResult analysisResult) {
        if (analysisResult != null) {
            this.id = analysisResult.id;
            this.type = analysisResult.type;
            this.imageUrl = analysisResult.imageUrl;
            this.imageName = analysisResult.imageName;
            this.confidence = analysisResult.confidence;
            this.status = analysisResult.status;
            this.createdAt = analysisResult.createdAt;
            this.updatedAt = analysisResult.updatedAt;
            this.userId = analysisResult.user != null ? analysisResult.user.id : null;
            
            if (analysisResult.predictions != null) {
                this.predictions = analysisResult.predictions.stream()
                        .map(PredictionDTO::from)
                        .collect(Collectors.toList());
            }
        }
    }

    /**
     * Create AnalysisResultDTO from AnalysisResult entity
     */
    public static AnalysisResultDTO from(AnalysisResult analysisResult) {
        return new AnalysisResultDTO(analysisResult);
    }

    /**
     * Get the highest confidence prediction
     */
    public PredictionDTO getHighestConfidencePrediction() {
        if (predictions == null || predictions.isEmpty()) {
            return null;
        }
        
        return predictions.stream()
                .max((p1, p2) -> p1.confidence.compareTo(p2.confidence))
                .orElse(null);
    }

    /**
     * Get predictions with positive findings (excluding "No Finding")
     */
    public List<PredictionDTO> getPositiveFindings() {
        if (predictions == null) {
            return List.of();
        }
        
        return predictions.stream()
                .filter(PredictionDTO::isPositiveFinding)
                .collect(Collectors.toList());
    }

    /**
     * Check if analysis is completed
     */
    public boolean isCompleted() {
        return this.status == AnalysisStatus.COMPLETED;
    }

    /**
     * Check if analysis has failed
     */
    public boolean hasFailed() {
        return this.status == AnalysisStatus.FAILED;
    }

    /**
     * Check if analysis is still in progress
     */
    public boolean isInProgress() {
        return this.status != null && this.status.isInProgress();
    }

    @Override
    public String toString() {
        return String.format("AnalysisResultDTO{id=%d, type=%s, imageName='%s', status=%s, userId=%d}", 
                           id, type, imageName, status, userId);
    }
}