package com.xray.repository;

import com.xray.entity.AnalysisResult;
import com.xray.entity.AnalysisStatus;
import com.xray.entity.AnalysisType;
import com.xray.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for AnalysisResult entity operations.
 * Provides CRUD operations and custom queries for analysis results.
 */
@ApplicationScoped
public class AnalysisResultRepository implements PanacheRepository<AnalysisResult> {

    /**
     * Find analysis results by user
     */
    public List<AnalysisResult> findByUser(User user) {
        return find("user", user).list();
    }

    /**
     * Find analysis results by user ID
     */
    public List<AnalysisResult> findByUserId(Long userId) {
        return find("user.id", userId).list();
    }

    /**
     * Find analysis results by user ID with pagination
     */
    public List<AnalysisResult> findByUserId(Long userId, int page, int size) {
        return find("user.id = ?1 ORDER BY createdAt DESC", userId)
                .page(Page.of(page, size))
                .list();
    }

    /**
     * Find analysis results by type
     */
    public List<AnalysisResult> findByType(AnalysisType type) {
        return find("type", type).list();
    }

    /**
     * Find analysis results by status
     */
    public List<AnalysisResult> findByStatus(AnalysisStatus status) {
        return find("status", status).list();
    }

    /**
     * Find analysis results by user and type with pagination
     */
    public List<AnalysisResult> findByUserIdAndType(Long userId, AnalysisType type, int page, int size) {
        if (type != null) {
            return find("user.id = ?1 AND type = ?2 ORDER BY createdAt DESC", userId, type)
                    .page(Page.of(page, size))
                    .list();
        } else {
            return findByUserId(userId, page, size);
        }
    }

    /**
     * Find recent analysis results with pagination
     */
    public List<AnalysisResult> findRecent(int page, int size) {
        return find("ORDER BY createdAt DESC")
                .page(Page.of(page, size))
                .list();
    }

    /**
     * Find analysis results within date range
     */
    public List<AnalysisResult> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return find("createdAt >= ?1 AND createdAt <= ?2 ORDER BY createdAt DESC", startDate, endDate).list();
    }

    /**
     * Find analysis results by user within date range
     */
    public List<AnalysisResult> findByUserAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return find("user.id = ?1 AND createdAt >= ?2 AND createdAt <= ?3 ORDER BY createdAt DESC", 
                   userId, startDate, endDate).list();
    }

    /**
     * Count analysis results by user
     */
    public long countByUserId(Long userId) {
        return count("user.id", userId);
    }

    /**
     * Count analysis results by user and type
     */
    public long countByUserIdAndType(Long userId, AnalysisType type) {
        if (type != null) {
            return count("user.id = ?1 AND type = ?2", userId, type);
        } else {
            return countByUserId(userId);
        }
    }

    /**
     * Count analysis results by status
     */
    public long countByStatus(AnalysisStatus status) {
        return count("status", status);
    }

    /**
     * Count analysis results by type
     */
    public long countByType(AnalysisType type) {
        return count("type", type);
    }

    /**
     * Find pending analysis results (for processing queue)
     */
    public List<AnalysisResult> findPendingAnalyses() {
        return find("status = ?1 ORDER BY createdAt ASC", AnalysisStatus.PENDING).list();
    }

    /**
     * Find processing analysis results
     */
    public List<AnalysisResult> findProcessingAnalyses() {
        return find("status = ?1 ORDER BY createdAt ASC", AnalysisStatus.PROCESSING).list();
    }

    /**
     * Find completed analysis results for a user
     */
    public List<AnalysisResult> findCompletedByUser(Long userId) {
        return find("user.id = ?1 AND status = ?2 ORDER BY createdAt DESC", 
                   userId, AnalysisStatus.COMPLETED).list();
    }

    /**
     * Find failed analysis results for retry
     */
    public List<AnalysisResult> findFailedAnalyses() {
        return find("status = ?1 ORDER BY createdAt DESC", AnalysisStatus.FAILED).list();
    }

    /**
     * Update analysis status
     */
    public boolean updateStatus(Long analysisId, AnalysisStatus status) {
        return update("status = ?1, updatedAt = ?2 WHERE id = ?3", 
                     status, LocalDateTime.now(), analysisId) > 0;
    }

    /**
     * Delete analysis results older than specified days
     */
    public long deleteOlderThan(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        return delete("createdAt < ?1", cutoffDate);
    }

    /**
     * Search analysis results by image name
     */
    public List<AnalysisResult> searchByImageName(String imageName) {
        String searchPattern = "%" + imageName.toLowerCase() + "%";
        return find("LOWER(imageName) LIKE ?1 ORDER BY createdAt DESC", searchPattern).list();
    }

    /**
     * Find analysis result with predictions eagerly loaded
     */
    public Optional<AnalysisResult> findByIdWithPredictions(Long id) {
        return find("SELECT ar FROM AnalysisResult ar LEFT JOIN FETCH ar.predictions WHERE ar.id = ?1", id)
                .firstResultOptional();
    }

    /**
     * Get analysis statistics for dashboard
     */
    public Object[] getAnalysisStatistics() {
        return getEntityManager().createQuery(
                "SELECT " +
                "COUNT(*) as total, " +
                "COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed, " +
                "COUNT(CASE WHEN status = 'PENDING' THEN 1 END) as pending, " +
                "COUNT(CASE WHEN status = 'PROCESSING' THEN 1 END) as processing, " +
                "COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed " +
                "FROM AnalysisResult", Object[].class)
                .getSingleResult();
    }
}