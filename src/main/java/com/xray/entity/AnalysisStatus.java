package com.xray.entity;

/**
 * Enumeration representing the status of an analysis operation.
 */
public enum AnalysisStatus {
    /**
     * Analysis has been queued but not yet started
     */
    PENDING("pending"),
    
    /**
     * Analysis is currently being processed
     */
    PROCESSING("processing"),
    
    /**
     * Analysis has been completed successfully
     */
    COMPLETED("completed"),
    
    /**
     * Analysis failed due to an error
     */
    FAILED("failed");

    private final String statusName;

    AnalysisStatus(String statusName) {
        this.statusName = statusName;
    }

    public String getStatusName() {
        return statusName;
    }

    /**
     * Get AnalysisStatus from string value
     */
    public static AnalysisStatus fromString(String status) {
        if (status == null) {
            return PENDING; // Default status
        }
        
        for (AnalysisStatus analysisStatus : AnalysisStatus.values()) {
            if (analysisStatus.statusName.equalsIgnoreCase(status)) {
                return analysisStatus;
            }
        }
        
        return PENDING; // Default status if not found
    }

    /**
     * Check if this status indicates completion (success or failure)
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED;
    }

    /**
     * Check if this status indicates the analysis is still in progress
     */
    public boolean isInProgress() {
        return this == PENDING || this == PROCESSING;
    }

    /**
     * Check if this status indicates success
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }

    /**
     * Get user-friendly description
     */
    public String getDescription() {
        switch (this) {
            case PENDING:
                return "Analysis is queued and waiting to be processed";
            case PROCESSING:
                return "Analysis is currently being processed by the ML model";
            case COMPLETED:
                return "Analysis has been completed successfully";
            case FAILED:
                return "Analysis failed due to an error";
            default:
                return "Unknown status";
        }
    }

    @Override
    public String toString() {
        return statusName;
    }
}