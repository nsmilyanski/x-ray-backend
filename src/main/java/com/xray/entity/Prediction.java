package com.xray.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * Entity representing a single prediction result for a specific pathology.
 * Part of a multi-label classification system where one analysis can have multiple predictions.
 */
@Entity
@Table(name = "predictions")
public class Prediction extends PanacheEntity {

    /**
     * The pathology label/class name (e.g., "Pneumonia", "Atelectasis", "No Finding")
     */
    @Column(nullable = false)
    @NotBlank(message = "Label is required")
    public String label;

    /**
     * Confidence score for this specific prediction (0.0 to 1.0)
     */
    @Column(nullable = false, precision = 5, scale = 4)
    @NotNull(message = "Confidence is required")
    @DecimalMin(value = "0.0", message = "Confidence must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Confidence must be at most 1.0")
    public BigDecimal confidence;

    /**
     * Human-readable description of this pathology
     */
    @Column(columnDefinition = "TEXT")
    public String description;

    /**
     * Severity level of the detected pathology
     */
    @Enumerated(EnumType.STRING)
    public PredictionSeverity severity;

    /**
     * The analysis result this prediction belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_result_id", nullable = false)
    @NotNull(message = "Analysis result is required")
    @JsonIgnore
    public AnalysisResult analysisResult;

    /**
     * Default constructor
     */
    public Prediction() {
    }

    /**
     * Constructor with essential fields
     */
    public Prediction(String label, BigDecimal confidence, AnalysisResult analysisResult) {
        this.label = label;
        this.confidence = confidence;
        this.analysisResult = analysisResult;
        this.severity = determineSeverity(label, confidence);
        this.description = generateDescription(label);
    }

    /**
     * Find predictions by analysis result
     */
    public static List<Prediction> findByAnalysisResult(AnalysisResult analysisResult) {
        return find("analysisResult", analysisResult).list();
    }

    /**
     * Find predictions by analysis result ID
     */
    public static List<Prediction> findByAnalysisResultId(Long analysisResultId) {
        return find("analysisResult.id", analysisResultId).list();
    }

    /**
     * Find predictions by label (pathology class)
     */
    public static List<Prediction> findByLabel(String label) {
        return find("label", label).list();
    }

    /**
     * Find predictions with confidence above threshold
     */
    public static List<Prediction> findWithConfidenceAbove(BigDecimal threshold) {
        return find("confidence >= ?1", threshold).list();
    }

    /**
     * Find predictions by severity
     */
    public static List<Prediction> findBySeverity(PredictionSeverity severity) {
        return find("severity", severity).list();
    }

    /**
     * Get the highest confidence predictions for an analysis
     */
    public static List<Prediction> getTopPredictions(Long analysisResultId, int limit) {
        return find("analysisResult.id = ?1 ORDER BY confidence DESC", analysisResultId)
                .page(0, limit)
                .list();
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

    /**
     * Determine severity based on label and confidence
     */
    private PredictionSeverity determineSeverity(String label, BigDecimal confidence) {
        if ("No Finding".equalsIgnoreCase(label)) {
            return PredictionSeverity.NORMAL;
        }

        // High-risk pathologies
        if (isHighRiskPathology(label)) {
            if (confidence.compareTo(BigDecimal.valueOf(0.8)) >= 0) {
                return PredictionSeverity.CRITICAL;
            } else if (confidence.compareTo(BigDecimal.valueOf(0.6)) >= 0) {
                return PredictionSeverity.HIGH;
            } else {
                return PredictionSeverity.MODERATE;
            }
        }

        // Medium-risk pathologies
        if (confidence.compareTo(BigDecimal.valueOf(0.7)) >= 0) {
            return PredictionSeverity.MODERATE;
        } else if (confidence.compareTo(BigDecimal.valueOf(0.5)) >= 0) {
            return PredictionSeverity.LOW;
        } else {
            return PredictionSeverity.MINIMAL;
        }
    }

    /**
     * Check if a pathology is considered high-risk
     */
    private boolean isHighRiskPathology(String label) {
        String lowerLabel = label.toLowerCase();
        return lowerLabel.contains("pneumonia") ||
               lowerLabel.contains("pneumothorax") ||
               lowerLabel.contains("mass") ||
               lowerLabel.contains("cardiomegaly");
    }

    /**
     * Generate human-readable description for a pathology
     */
    private String generateDescription(String label) {
        switch (label.toLowerCase()) {
            case "no finding":
                return "No pathological findings detected in the chest X-ray";
            case "atelectasis":
                return "Collapse or incomplete expansion of part of the lung";
            case "cardiomegaly":
                return "Enlarged heart, which may indicate heart disease";
            case "effusion":
                return "Fluid accumulation in the pleural space around the lungs";
            case "infiltration":
                return "Inflammatory changes or infection in the lung tissue";
            case "mass":
                return "Abnormal growth or tumor in the lung area";
            case "nodule":
                return "Small round growth in the lung, requires further evaluation";
            case "pneumonia":
                return "Infection causing inflammation of air sacs in the lungs";
            case "pneumothorax":
                return "Collapsed lung due to air in the pleural space";
            case "consolidation":
                return "Solidification of lung tissue, often due to infection";
            case "edema":
                return "Fluid accumulation in lung tissue";
            case "emphysema":
                return "Lung disease causing breathing difficulties";
            case "fibrosis":
                return "Scarring of lung tissue";
            case "pleural_thickening":
                return "Thickening of the pleural lining around the lungs";
            case "hernia":
                return "Abnormal protrusion of organs through tissue";
            default:
                return "Pathological finding requiring medical evaluation";
        }
    }

    @Override
    public String toString() {
        return String.format("Prediction{id=%d, label='%s', confidence=%s, severity=%s}", 
                           id, label, confidence, severity);
    }
}