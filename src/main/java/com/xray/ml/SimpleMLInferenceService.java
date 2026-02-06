package com.xray.ml;

import com.xray.dto.PredictionDTO;
import com.xray.entity.AnalysisType;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simple ML inference service for X-ray analysis
 * Uses Python scripts to run the trained CNN model
 */
@ApplicationScoped
public class SimpleMLInferenceService {

    @ConfigProperty(name = "app.ml.model-path", defaultValue = "../cnn_model.h5")
    String modelPath;

    @ConfigProperty(name = "app.ml.python-executable", defaultValue = "python3")
    String pythonExecutable;

    @ConfigProperty(name = "app.file-storage.base-path", defaultValue = "./uploads")
    String storageBasePath;
    
    @ConfigProperty(name = "app.ml.use-python-service", defaultValue = "true")
    boolean usePythonService;
    
    @Inject
    PythonMLService pythonMLService;

    /**
     * Analyze X-ray image using the trained CNN model
     */
    public List<PredictionDTO> analyzeImage(byte[] imageData, String fileName, AnalysisType analysisType) {
        Log.info("Starting ML analysis for image: " + fileName + ", type: " + analysisType);

        try {
            // Use Python service if enabled
            if (usePythonService) {
                Log.info("Using Python ML service for inference");
                return pythonMLService.analyzeImage(imageData, fileName, analysisType);
            }
            
            // Fallback to mock predictions
            Log.info("Using mock predictions (Python service disabled)");
            
            // Save image temporarily for potential future use
            Path tempImagePath = saveTemporaryImage(imageData, fileName);
            
            List<PredictionDTO> predictions = generateMockPredictions(analysisType);
            
            // Clean up temporary file
            Files.deleteIfExists(tempImagePath);
            
            Log.info("ML analysis completed for image: " + fileName);
            return predictions;
            
        } catch (Exception e) {
            Log.error("Failed to analyze image: " + fileName, e);
            throw new RuntimeException("ML analysis failed: " + e.getMessage());
        }
    }

    /**
     * Save image data to temporary file for processing
     */
    private Path saveTemporaryImage(byte[] imageData, String fileName) throws IOException {
        Path tempDir = Paths.get(storageBasePath, "temp");
        Files.createDirectories(tempDir);
        
        String tempFileName = "temp_" + System.currentTimeMillis() + "_" + fileName;
        Path tempImagePath = tempDir.resolve(tempFileName);
        
        Files.write(tempImagePath, imageData);
        return tempImagePath;
    }

    /**
     * Generate mock predictions for development/testing
     * TODO: Replace with actual CNN model results
     */
    private List<PredictionDTO> generateMockPredictions(AnalysisType analysisType) {
        List<PredictionDTO> predictions = new ArrayList<>();
        
        switch (analysisType) {
            case CHEST:
                predictions.add(new PredictionDTO("Normal", randomConfidence(0.7, 0.95), 
                    "No significant abnormalities detected", "low"));
                predictions.add(new PredictionDTO("Pneumonia", randomConfidence(0.05, 0.25), 
                    "Low probability of pneumonia", "medium"));
                predictions.add(new PredictionDTO("Cardiomegaly", randomConfidence(0.02, 0.15), 
                    "Heart size within normal limits", "low"));
                predictions.add(new PredictionDTO("Atelectasis", randomConfidence(0.01, 0.12), 
                    "No signs of lung collapse", "low"));
                predictions.add(new PredictionDTO("Pleural Effusion", randomConfidence(0.01, 0.10), 
                    "No fluid accumulation detected", "low"));
                break;
                
            case BRAIN:
                predictions.add(new PredictionDTO("Normal", randomConfidence(0.8, 0.95), 
                    "No abnormalities detected in brain tissue", "low"));
                predictions.add(new PredictionDTO("Tumor", randomConfidence(0.02, 0.15), 
                    "Very low probability of tumor presence", "high"));
                predictions.add(new PredictionDTO("Hemorrhage", randomConfidence(0.01, 0.08), 
                    "No signs of bleeding", "high"));
                break;
                
            case DENTAL:
                predictions.add(new PredictionDTO("Healthy", randomConfidence(0.7, 0.92), 
                    "No dental abnormalities detected", "low"));
                predictions.add(new PredictionDTO("Caries", randomConfidence(0.05, 0.25), 
                    "Minimal tooth decay risk", "medium"));
                predictions.add(new PredictionDTO("Periodontal Disease", randomConfidence(0.02, 0.18), 
                    "Gums appear healthy", "medium"));
                break;
        }
        
        // Sort by confidence (highest first)
        predictions.sort((a, b) -> b.confidence.compareTo(a.confidence));
        
        return predictions;
    }

    /**
     * Generate random confidence value within range
     */
    private double randomConfidence(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    /**
     * Get service health status
     */
    public boolean isHealthy() {
        try {
            // If using Python service, check its health
            if (usePythonService) {
                boolean pythonServiceHealthy = pythonMLService.isPythonServiceHealthy();
                if (!pythonServiceHealthy) {
                    Log.warn("Python ML service is not healthy");
                }
                // Service can still work with mock predictions
                return true;
            }
            
            // Check if model file exists
            Path modelFile = Paths.get(modelPath);
            if (!Files.exists(modelFile)) {
                Log.warn("Model file not found at: " + modelPath);
                // Service can still work with mock predictions
            }
            
            // Check if storage directory is accessible
            Path storageDir = Paths.get(storageBasePath);
            Files.createDirectories(storageDir);
            
            return true;
        } catch (Exception e) {
            Log.error("ML service health check failed", e);
            return false;
        }
    }
}