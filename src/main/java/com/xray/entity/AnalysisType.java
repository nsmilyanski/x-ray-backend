package com.xray.entity;

/**
 * Enumeration of supported analysis types for medical imaging.
 */
public enum AnalysisType {
    /**
     * Chest X-ray analysis (primary focus with trained CNN model)
     */
    CHEST("chest"),
    
    /**
     * Brain imaging analysis (placeholder for future expansion)
     */
    BRAIN("brain"),
    
    /**
     * Dental X-ray analysis (placeholder for future expansion)
     */
    DENTAL("dental");

    private final String typeName;

    AnalysisType(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeName() {
        return typeName;
    }

    /**
     * Get AnalysisType from string value
     */
    public static AnalysisType fromString(String type) {
        if (type == null) {
            return CHEST; // Default type
        }
        
        for (AnalysisType analysisType : AnalysisType.values()) {
            if (analysisType.typeName.equalsIgnoreCase(type)) {
                return analysisType;
            }
        }
        
        return CHEST; // Default type if not found
    }

    /**
     * Check if this analysis type has a trained model available
     */
    public boolean hasTrainedModel() {
        return this == CHEST; // Currently only chest X-ray has trained model
    }

    /**
     * Get the expected image format for this analysis type
     */
    public String getExpectedImageFormat() {
        switch (this) {
            case CHEST:
                return "PNG"; // CNN model expects PNG format
            case BRAIN:
            case DENTAL:
            default:
                return "PNG,JPEG,DICOM";
        }
    }

    /**
     * Get the description for this analysis type
     */
    public String getDescription() {
        switch (this) {
            case CHEST:
                return "Chest X-ray pathology detection using CNN model";
            case BRAIN:
                return "Brain imaging analysis (coming soon)";
            case DENTAL:
                return "Dental X-ray analysis (coming soon)";
            default:
                return "Medical image analysis";
        }
    }

    @Override
    public String toString() {
        return typeName;
    }
}