package com.xray.repository;

import com.xray.entity.AnalysisResult;
import com.xray.entity.Prediction;
import com.xray.entity.PredictionSeverity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository for Prediction entity operations.
 * Provides CRUD operations and custom queries for predictions.
 */
@ApplicationScoped
public class PredictionRepository implements PanacheRepository<Prediction> {

    /**
     * Find predictions by analysis result
     */
    public List<Prediction> findByAnalysisResult(AnalysisResult analysisResult) {
        return find("analysisResult", analysisResult).list();
    }

    /**
     * Find predictions by analysis result ID
     */
    public List<Prediction> findByAnalysisResultId(Long analysisResultId) {
        return find("analysisResult.id", analysisResultId).list();
    }

    /**
     * Find predictions by label (pathology class)
     */
    public List<Prediction> findByLabel(String label) {
        return find("label", label).list();
    }

    /**
     * Find predictions with confidence above threshold
     */
    public List<Prediction> findWithConfidenceAbove(BigDecimal threshold) {
        return find("confidence >= ?1 ORDER BY confidence DESC", threshold).list();
    }

    /**
     * Find predictions by severity
     */
    public List<Prediction> findBySeverity(PredictionSeverity severity) {
        return find("severity", severity).list();
    }

    /**
     * Get the highest confidence predictions for an analysis
     */
    public List<Prediction> getTopPredictions(Long analysisResultId, int limit) {
        return find("analysisResult.id = ?1 ORDER BY confidence DESC", analysisResultId)
                .page(0, limit)
                .list();
    }

    /**
     * Find positive findings (excluding "No Finding") for an analysis
     */
    public List<Prediction> findPositiveFindings(Long analysisResultId) {
        return find("analysisResult.id = ?1 AND label != 'No Finding' AND confidence >= 0.5 ORDER BY confidence DESC", 
                   analysisResultId).list();
    }

    /**
     * Find high-confidence predictions across all analyses
     */
    public List<Prediction> findHighConfidencePredictions(BigDecimal threshold) {
        return find("confidence >= ?1 ORDER BY confidence DESC, analysisResult.createdAt DESC", threshold).list();
    }

    /**
     * Find critical severity predictions
     */
    public List<Prediction> findCriticalPredictions() {
        return find("severity = ?1 ORDER BY analysisResult.createdAt DESC", PredictionSeverity.CRITICAL).list();
    }

    /**
     * Count predictions by label
     */
    public long countByLabel(String label) {
        return count("label", label);
    }

    /**
     * Count predictions by severity
     */
    public long countBySeverity(PredictionSeverity severity) {
        return count("severity", severity);
    }

    /**
     * Count positive findings (excluding "No Finding")
     */
    public long countPositiveFindings() {
        return count("label != 'No Finding' AND confidence >= 0.5");
    }

    /**
     * Get prediction statistics by label
     */
    public List<Object[]> getPredictionStatsByLabel() {
        return getEntityManager().createQuery(
                "SELECT label, COUNT(*), AVG(confidence), MAX(confidence), MIN(confidence) " +
                "FROM Prediction " +
                "GROUP BY label " +
                "ORDER BY COUNT(*) DESC", Object[].class)
                .getResultList();
    }

    /**
     * Get prediction statistics by severity
     */
    public List<Object[]> getPredictionStatsBySeverity() {
        return getEntityManager().createQuery(
                "SELECT severity, COUNT(*), AVG(confidence) " +
                "FROM Prediction " +
                "GROUP BY severity " +
                "ORDER BY severity", Object[].class)
                .getResultList();
    }

    /**
     * Find most common pathologies
     */
    public List<Object[]> getMostCommonPathologies(int limit) {
        return getEntityManager().createQuery(
                "SELECT label, COUNT(*) as frequency " +
                "FROM Prediction " +
                "WHERE label != 'No Finding' AND confidence >= 0.5 " +
                "GROUP BY label " +
                "ORDER BY frequency DESC", Object[].class)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Find predictions by confidence range
     */
    public List<Prediction> findByConfidenceRange(BigDecimal minConfidence, BigDecimal maxConfidence) {
        return find("confidence >= ?1 AND confidence <= ?2 ORDER BY confidence DESC", 
                   minConfidence, maxConfidence).list();
    }

    /**
     * Delete predictions for an analysis result
     */
    public long deleteByAnalysisResultId(Long analysisResultId) {
        return delete("analysisResult.id", analysisResultId);
    }

    /**
     * Update prediction severity
     */
    public boolean updateSeverity(Long predictionId, PredictionSeverity severity) {
        return update("severity = ?1 WHERE id = ?2", severity, predictionId) > 0;
    }

    /**
     * Find recent predictions with high severity
     */
    public List<Prediction> findRecentHighSeverityPredictions(int limit) {
        return find("severity IN ('HIGH', 'CRITICAL') ORDER BY analysisResult.createdAt DESC")
                .page(0, limit)
                .list();
    }

    /**
     * Get average confidence by pathology type
     */
    public List<Object[]> getAverageConfidenceByPathology() {
        return getEntityManager().createQuery(
                "SELECT label, AVG(confidence), COUNT(*) " +
                "FROM Prediction " +
                "GROUP BY label " +
                "HAVING COUNT(*) >= 5 " +
                "ORDER BY AVG(confidence) DESC", Object[].class)
                .getResultList();
    }
}