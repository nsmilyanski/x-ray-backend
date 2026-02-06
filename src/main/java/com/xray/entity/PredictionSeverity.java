package com.xray.entity;

/**
 * Enumeration representing the severity level of a medical prediction.
 */
public enum PredictionSeverity {
    /**
     * Normal finding, no pathology detected
     */
    NORMAL("normal"),
    
    /**
     * Minimal severity, very low clinical significance
     */
    MINIMAL("minimal"),
    
    /**
     * Low severity, minor clinical concern
     */
    LOW("low"),
    
    /**
     * Moderate severity, requires attention
     */
    MODERATE("moderate"),
    
    /**
     * High severity, significant clinical concern
     */
    HIGH("high"),
    
    /**
     * Critical severity, urgent medical attention required
     */
    CRITICAL("critical");

    private final String severityName;

    PredictionSeverity(String severityName) {
        this.severityName = severityName;
    }

    public String getSeverityName() {
        return severityName;
    }

    /**
     * Get PredictionSeverity from string value
     */
    public static PredictionSeverity fromString(String severity) {
        if (severity == null) {
            return NORMAL; // Default severity
        }
        
        for (PredictionSeverity predictionSeverity : PredictionSeverity.values()) {
            if (predictionSeverity.severityName.equalsIgnoreCase(severity)) {
                return predictionSeverity;
            }
        }
        
        return NORMAL; // Default severity if not found
    }

    /**
     * Get numeric priority for sorting (higher number = more severe)
     */
    public int getPriority() {
        switch (this) {
            case NORMAL:
                return 0;
            case MINIMAL:
                return 1;
            case LOW:
                return 2;
            case MODERATE:
                return 3;
            case HIGH:
                return 4;
            case CRITICAL:
                return 5;
            default:
                return 0;
        }
    }

    /**
     * Check if this severity requires immediate attention
     */
    public boolean requiresImmediateAttention() {
        return this == CRITICAL || this == HIGH;
    }

    /**
     * Check if this severity requires medical follow-up
     */
    public boolean requiresFollowUp() {
        return this.getPriority() >= MODERATE.getPriority();
    }

    /**
     * Get color code for UI representation
     */
    public String getColorCode() {
        switch (this) {
            case NORMAL:
                return "#28a745"; // Green
            case MINIMAL:
                return "#6c757d"; // Gray
            case LOW:
                return "#ffc107"; // Yellow
            case MODERATE:
                return "#fd7e14"; // Orange
            case HIGH:
                return "#dc3545"; // Red
            case CRITICAL:
                return "#721c24"; // Dark Red
            default:
                return "#6c757d";
        }
    }

    /**
     * Get user-friendly description
     */
    public String getDescription() {
        switch (this) {
            case NORMAL:
                return "No pathological findings detected";
            case MINIMAL:
                return "Very minor finding, likely not clinically significant";
            case LOW:
                return "Minor finding that may require monitoring";
            case MODERATE:
                return "Moderate finding that requires medical attention";
            case HIGH:
                return "Significant finding requiring prompt medical evaluation";
            case CRITICAL:
                return "Critical finding requiring immediate medical attention";
            default:
                return "Unknown severity level";
        }
    }

    @Override
    public String toString() {
        return severityName;
    }
}