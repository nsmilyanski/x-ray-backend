package com.xray.entity;

/**
 * Enumeration of user roles in the X-Ray classification platform.
 * Each role has different levels of access and permissions.
 */
public enum UserRole {
    /**
     * System administrator with full access to all features
     */
    ADMIN("admin"),
    
    /**
     * Medical doctor who can view and analyze X-ray results
     */
    DOCTOR("doctor"),
    
    /**
     * Radiologist specialist with advanced diagnostic capabilities
     */
    RADIOLOGIST("radiologist"),
    
    /**
     * Medical technician who can upload and process X-ray images
     */
    TECHNICIAN("technician");

    private final String roleName;

    UserRole(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleName() {
        return roleName;
    }

    /**
     * Get UserRole from string value
     */
    public static UserRole fromString(String role) {
        if (role == null) {
            return TECHNICIAN; // Default role
        }
        
        for (UserRole userRole : UserRole.values()) {
            if (userRole.roleName.equalsIgnoreCase(role)) {
                return userRole;
            }
        }
        
        return TECHNICIAN; // Default role if not found
    }

    /**
     * Check if this role has admin privileges
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }

    /**
     * Check if this role can access medical data
     */
    public boolean canAccessMedicalData() {
        return this == ADMIN || this == DOCTOR || this == RADIOLOGIST;
    }

    /**
     * Check if this role can upload images
     */
    public boolean canUploadImages() {
        return true; // All roles can upload images
    }

    /**
     * Check if this role can delete analysis results
     */
    public boolean canDeleteResults() {
        return this == ADMIN || this == DOCTOR || this == RADIOLOGIST;
    }

    @Override
    public String toString() {
        return roleName;
    }
}