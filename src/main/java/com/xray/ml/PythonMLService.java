package com.xray.ml;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xray.dto.PredictionDTO;
import com.xray.entity.AnalysisType;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * ML Service that communicates with Python microservice for model inference
 */
@ApplicationScoped
public class PythonMLService {

    @ConfigProperty(name = "app.ml.python-service-url", defaultValue = "http://localhost:5000")
    String pythonServiceUrl;

    @ConfigProperty(name = "app.ml.use-real-model", defaultValue = "false")
    boolean useRealModel;

    @ConfigProperty(name = "app.ml.request-timeout-seconds", defaultValue = "30")
    int requestTimeoutSeconds;

    @Inject
    ObjectMapper objectMapper;

    private final HttpClient httpClient;

    public PythonMLService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Analyze X-ray image using the Python ML service
     */
    public List<PredictionDTO> analyzeImage(byte[] imageData, String fileName, AnalysisType analysisType) {
        Log.info("Analyzing image: " + fileName + " using " + (useRealModel ? "real model" : "mock predictions"));
        Log.info("Image data size: " + (imageData != null ? imageData.length : "null") + " bytes");
        Log.info("Analysis type: " + analysisType);
        Log.info("Python service URL: " + pythonServiceUrl);

        if (!useRealModel) {
            // Return mock predictions if real model is disabled
            Log.info("useRealModel is false, returning mock predictions");
            return generateMockPredictions(analysisType);
        }

        try {
            // Check if Python service is available
            if (!isPythonServiceHealthy()) {
                Log.warn("Python ML service is not available, falling back to mock predictions");
                return generateMockPredictions(analysisType);
            }

            // Prepare request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("image", Base64.getEncoder().encodeToString(imageData));
            requestBody.put("analysis_type", analysisType.toString());

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            // Create HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(pythonServiceUrl + "/predict"))
                    .timeout(Duration.ofSeconds(requestTimeoutSeconds))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            // Send request and get response
            Log.info("Sending HTTP request to Python service...");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Log.info("Received HTTP response with status: " + response.statusCode());

            if (response.statusCode() == 200) {
                // Parse response
                Log.info("Response body: " + response.body());
                Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
                
                if ((Boolean) responseMap.get("success")) {
                    List<Map<String, Object>> predictions = (List<Map<String, Object>>) responseMap.get("predictions");
                    Log.info("Successfully received " + predictions.size() + " predictions from Python service");
                    return convertToPredictionDTOs(predictions);
                } else {
                    Log.error("Prediction failed: " + responseMap.get("error"));
                    return generateMockPredictions(analysisType);
                }
            } else {
                Log.error("Python service returned status: " + response.statusCode());
                return generateMockPredictions(analysisType);
            }

        } catch (Exception e) {
            Log.error("Failed to analyze image with Python service: " + e.getMessage(), e);
            return generateMockPredictions(analysisType);
        }
    }

    /**
     * Convert Python service response to PredictionDTOs
     */
    private List<PredictionDTO> convertToPredictionDTOs(List<Map<String, Object>> predictions) {
        List<PredictionDTO> dtos = new ArrayList<>();
        
        for (Map<String, Object> pred : predictions) {
            String condition = (String) pred.get("condition");
            Double confidence = ((Number) pred.get("confidence")).doubleValue();
            String description = (String) pred.get("description");
            String severity = (String) pred.get("severity");
            
            dtos.add(new PredictionDTO(condition, confidence, description, severity));
        }
        
        return dtos;
    }

    /**
     * Check if Python ML service is healthy
     */
    public boolean isPythonServiceHealthy() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(pythonServiceUrl + "/health"))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                Map<String, Object> health = objectMapper.readValue(response.body(), Map.class);
                return "healthy".equals(health.get("status"));
            }
            
            return false;
        } catch (Exception e) {
            Log.debug("Python service health check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get model information from Python service
     */
    public Map<String, Object> getModelInfo() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(pythonServiceUrl + "/model_info"))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Map.class);
            }
            
            return Collections.emptyMap();
        } catch (Exception e) {
            Log.error("Failed to get model info: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    /**
     * Generate mock predictions for fallback
     */
    private List<PredictionDTO> generateMockPredictions(AnalysisType analysisType) {
        List<PredictionDTO> predictions = new ArrayList<>();
        Random random = new Random();
        
        switch (analysisType) {
            case CHEST:
                predictions.add(new PredictionDTO("No Finding", 
                    0.7 + random.nextDouble() * 0.25, 
                    "No significant abnormalities detected", "low"));
                predictions.add(new PredictionDTO("Pneumonia", 
                    0.05 + random.nextDouble() * 0.2, 
                    "Low probability of pneumonia", "medium"));
                predictions.add(new PredictionDTO("Cardiomegaly", 
                    0.02 + random.nextDouble() * 0.13, 
                    "Heart size within normal limits", "low"));
                predictions.add(new PredictionDTO("Atelectasis", 
                    0.01 + random.nextDouble() * 0.11, 
                    "No signs of lung collapse", "low"));
                predictions.add(new PredictionDTO("Pleural Effusion", 
                    0.01 + random.nextDouble() * 0.09, 
                    "No fluid accumulation detected", "low"));
                break;
                
            case BRAIN:
                predictions.add(new PredictionDTO("Normal", 
                    0.8 + random.nextDouble() * 0.15, 
                    "No abnormalities detected in brain tissue", "low"));
                predictions.add(new PredictionDTO("Tumor", 
                    0.02 + random.nextDouble() * 0.13, 
                    "Very low probability of tumor presence", "high"));
                predictions.add(new PredictionDTO("Hemorrhage", 
                    0.01 + random.nextDouble() * 0.07, 
                    "No signs of bleeding", "high"));
                break;
                
            case DENTAL:
                predictions.add(new PredictionDTO("Healthy", 
                    0.7 + random.nextDouble() * 0.22, 
                    "No dental abnormalities detected", "low"));
                predictions.add(new PredictionDTO("Caries", 
                    0.05 + random.nextDouble() * 0.2, 
                    "Minimal tooth decay risk", "medium"));
                predictions.add(new PredictionDTO("Periodontal Disease", 
                    0.02 + random.nextDouble() * 0.16, 
                    "Gums appear healthy", "medium"));
                break;
        }
        
        // Sort by confidence (highest first)
        predictions.sort((a, b) -> b.confidence.compareTo(a.confidence));
        
        return predictions;
    }
}