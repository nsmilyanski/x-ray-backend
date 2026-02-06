package com.xray.dto;

import com.xray.entity.Prediction;
import com.xray.entity.PredictionSeverity;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Data Transfer Object for Prediction entity.
 * Used for API responses when returning prediction results.
 */
public class PredictionDTO {

    public Long id;

    @NotBlank(message = "Label is required")
    public String label;

    @NotNull(message = "Confidence is required")
    @DecimalMin(value = "0.0", message = "Confidence must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Confidence must be at most 1.0")
    public BigDecimal confidence;

    public String description;

    public PredictionSeverity severity;

    /**
     * Default constructor
     */
    public PredictionDTO() {
    }

    /**
     * Constructor from Prediction entity
     */
    public PredictionDTO(Prediction prediction) {
        if (prediction != null) {
            this.id = prediction.id;
            this.label = prediction.label;
            this.confidence = prediction.confidence;
            this.description = prediction.description;
            this.severity = prediction.severity;
        }
    }

    /**
     * Constructor for creating new predictions
     */
    public PredictionDTO(String label, double confidence, String description, String severity) {
        this.label = label;
        this.confidence = BigDecimal.valueOf(confidence);
        this.description = description;
        // Convert string severity to enum
        if (severity != null) {
            switch (severity.toLowerCase()) {
                case "low":
                    this.severity = PredictionSeverity.LOW;
                    break;
                case "medium":
                case "moderate":
                    this.severity = PredictionSeverity.MODERATE;
                    break;
                case "high":
                    this.severity = PredictionSeverity.HIGH;
                    break;
                default:
                    this.severity = PredictionSeverity.LOW;
            }
        } else {
            this.severity = PredictionSeverity.LOW;
        }
    }

    /**
     * Create PredictionDTO from Prediction entity
     */
    public static PredictionDTO from(Prediction prediction) {
        return new PredictionDTO(prediction);
    }

    /**
     * Check if this prediction indicates a positive finding
     */
    public boolean isPositiveFinding() {
        return !"No Finding".equalsIgnoreCase(this.label) && 
               this.confidence.compareTo(BigDecimal.valueOf(0.5)) > 0;
    }

    /**
     * Check if this prediction has high confidence
     */
    public boolean hasHighConfidence() {
        return this.confidence.compareTo(BigDecimal.valueOf(0.8)) >= 0;
    }

    @Override
    public String toString() {
        return String.format("PredictionDTO{id=%d, label='%s', confidence=%s, severity=%s}", 
                           id, label, confidence, severity);
    }
}