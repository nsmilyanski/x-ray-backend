package com.xray.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing an X-ray analysis result.
 * Contains metadata about the analyzed image and overall confidence.
 */
@Entity
@Table(name = "analysis_results")
public class AnalysisResult extends PanacheEntity {

    /**
     * Type of analysis performed (chest, brain, dental)
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    public AnalysisType type = AnalysisType.CHEST;

    /**
     * URL or path to the analyzed image
     */
    @Column(name = "image_url", length = 500)
    public String imageUrl;

    /**
     * Original filename of the uploaded image
     */
    @Column(name = "image_name", nullable = false)
    @NotBlank(message = "Image name is required")
    public String imageName;

    /**
     * Overall confidence score for the analysis (0.0 to 1.0)
     */
    @Column(precision = 5, scale = 4)
    @DecimalMin(value = "0.0", message = "Confidence must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Confidence must be at most 1.0")
    public BigDecimal confidence;

    /**
     * Current status of the analysis
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    public AnalysisStatus status = AnalysisStatus.PENDING;

    /**
     * Timestamp when the analysis was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public LocalDateTime createdAt;

    /**
     * Timestamp when the analysis was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt;

    /**
     * User who initiated this analysis
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    public User user;

    /**
     * Individual predictions for different pathologies
     */
    @OneToMany(mappedBy = "analysisResult", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<Prediction> predictions;

    /**
     * Default constructor
     */
    public AnalysisResult() {
    }

    /**
     * Constructor with essential fields
     */
    public AnalysisResult(AnalysisType type, String imageName, User user) {
        this.type = type;
        this.imageName = imageName;
        this.user = user;
    }

    /**
     * Find analysis results by user
     */
    public static List<AnalysisResult> findByUser(User user) {
        return find("user", user).list();
    }

    /**
     * Find analysis results by user ID
     */
    public static List<AnalysisResult> findByUserId(Long userId) {
        return find("user.id", userId).list();
    }

    /**
     * Find analysis results by type
     */
    public static List<AnalysisResult> findByType(AnalysisType type) {
        return find("type", type).list();
    }

    /**
     * Find analysis results by status
     */
    public static List<AnalysisResult> findByStatus(AnalysisStatus status) {
        return find("status", status).list();
    }

    /**
     * Find recent analysis results with pagination
     */
    public static List<AnalysisResult> findRecent(int page, int size) {
        return find("ORDER BY createdAt DESC")
                .page(page, size)
                .list();
    }

    /**
     * Find analysis results by user and type with pagination
     */
    public static List<AnalysisResult> findByUserAndType(Long userId, AnalysisType type, int page, int size) {
        if (type != null) {
            return find("user.id = ?1 AND type = ?2 ORDER BY createdAt DESC", userId, type)
                    .page(page, size)
                    .list();
        } else {
            return find("user.id = ?1 ORDER BY createdAt DESC", userId)
                    .page(page, size)
                    .list();
        }
    }

    /**
     * Count analysis results by user
     */
    public static long countByUser(Long userId) {
        return count("user.id", userId);
    }

    /**
     * Count analysis results by user and type
     */
    public static long countByUserAndType(Long userId, AnalysisType type) {
        if (type != null) {
            return count("user.id = ?1 AND type = ?2", userId, type);
        } else {
            return count("user.id", userId);
        }
    }

    /**
     * Mark analysis as completed
     */
    public void markCompleted() {
        this.status = AnalysisStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Mark analysis as failed
     */
    public void markFailed() {
        this.status = AnalysisStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Mark analysis as processing
     */
    public void markProcessing() {
        this.status = AnalysisStatus.PROCESSING;
        this.updatedAt = LocalDateTime.now();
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
     * Get the highest confidence prediction
     */
    public Prediction getHighestConfidencePrediction() {
        if (predictions == null || predictions.isEmpty()) {
            return null;
        }
        
        return predictions.stream()
                .max((p1, p2) -> p1.confidence.compareTo(p2.confidence))
                .orElse(null);
    }

    @Override
    public String toString() {
        return String.format("AnalysisResult{id=%d, type=%s, imageName='%s', status=%s, userId=%d}", 
                           id, type, imageName, status, user != null ? user.id : null);
    }
}