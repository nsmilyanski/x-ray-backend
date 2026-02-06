# X-Ray Model Integration Guide

## Overview
This guide explains how the real CNN model (.h5 file) is integrated into the Java backend using a Python microservice approach.

## Architecture

```
┌─────────────┐     HTTP/REST      ┌──────────────────┐     HTTP/REST     ┌─────────────────┐
│   Frontend  │ ◄─────────────────► │   Java Backend   │ ◄──────────────► │ Python Service  │
│   (React)   │                     │    (Quarkus)     │                   │    (Flask)      │
└─────────────┘                     └──────────────────┘                   └─────────────────┘
                                              │                                      │
                                              ▼                                      ▼
                                     ┌─────────────────┐                    ┌─────────────────┐
                                     │    Database     │                    │  CNN Model      │
                                     │  (PostgreSQL)   │                    │  (.h5 file)     │
                                     └─────────────────┘                    └─────────────────┘
```

## Components

### 1. Python Model Service (`ml/model_service.py`)
- Flask-based REST API service
- Loads the trained CNN model (.h5 file)
- Provides inference endpoints
- Handles image preprocessing
- Returns predictions in JSON format

### 2. Java Integration (`PythonMLService.java`)
- HTTP client that communicates with Python service
- Handles base64 encoding of images
- Manages fallback to mock predictions
- Provides health checks

### 3. Updated ML Service (`SimpleMLInferenceService.java`)
- Integrates PythonMLService
- Configurable to use real model or mock predictions
- Maintains backward compatibility

## Setup Instructions

### Step 1: Start the Python Model Service

```bash
cd xray-backend/ml
./start_model_service.sh
```

The service will:
- Activate the virtual environment
- Install required dependencies (if needed)
- Load the CNN model
- Start Flask server on port 5000

### Step 2: Configure the Java Backend

The backend is pre-configured to use the Python service. Key configuration in `application.yml`:

```yaml
app:
  ml:
    python-service-url: "http://localhost:5000"
    use-python-service: true
    use-real-model: true
```

### Step 3: Start the Java Backend

```bash
cd xray-backend
./mvnw quarkus:dev
```

## API Endpoints

### Python Service Endpoints

#### Health Check
```
GET http://localhost:5000/health
```

#### Model Information
```
GET http://localhost:5000/model_info
```

#### Prediction
```
POST http://localhost:5000/predict
Content-Type: application/json

{
  "image": "<base64_encoded_image>",
  "analysis_type": "CHEST"
}
```

### Java Backend Flow

1. Frontend uploads image to Java backend
2. Java backend receives image via `AnalysisResource`
3. `SimpleMLInferenceService` checks if Python service is enabled
4. If enabled, `PythonMLService` sends image to Python service
5. Python service:
   - Decodes base64 image
   - Preprocesses (resize, normalize)
   - Runs inference using CNN model
   - Returns predictions
6. Java backend stores results and returns to frontend

## Configuration Options

### Enable/Disable Real Model
In `application.yml`:
```yaml
app:
  ml:
    use-real-model: false  # Use mock predictions
    use-real-model: true   # Use real CNN model
```

### Python Service URL
```yaml
app:
  ml:
    python-service-url: "http://localhost:5000"  # Local
    python-service-url: "http://ml-service:5000" # Docker/K8s
```

## Troubleshooting

### Python Service Not Starting
1. Check Python version (3.8+ required)
2. Verify TensorFlow installation
3. Check model file exists at `../cnn_model.h5`

### Model Loading Issues
1. TensorFlow compatibility issues - the service handles this with custom loaders
2. Memory issues - ensure sufficient RAM (at least 4GB recommended)

### Connection Issues
1. Verify Python service is running: `curl http://localhost:5000/health`
2. Check firewall/network settings
3. Verify configuration in `application.yml`

### Fallback Behavior
If the Python service is unavailable, the system automatically falls back to mock predictions to ensure the application remains functional.

## Performance Considerations

1. **First Request**: May be slower due to model loading
2. **Subsequent Requests**: Faster as model remains in memory
3. **Concurrency**: Python service can handle multiple requests
4. **Timeout**: Default 30 seconds for predictions

## Docker Deployment

Create a `docker-compose.yml`:

```yaml
version: '3.8'

services:
  ml-service:
    build:
      context: ./ml
      dockerfile: Dockerfile
    ports:
      - "5000:5000"
    volumes:
      - ../cnn_model.h5:/app/model.h5
    environment:
      - MODEL_PATH=/app/model.h5

  backend:
    build:
      context: .
      dockerfile: Dockerfile.jvm
    ports:
      - "3001:3001"
    environment:
      - APP_ML_PYTHON_SERVICE_URL=http://ml-service:5000
    depends_on:
      - ml-service
```

## Production Deployment

For production:
1. Use environment variables for configuration
2. Implement proper logging and monitoring
3. Add rate limiting and authentication
4. Consider using GPU for faster inference
5. Scale Python service horizontally if needed

## Testing

### Test Python Service Directly
```bash
# Test health
curl http://localhost:5000/health

# Test model info
curl http://localhost:5000/model_info

# Test prediction (requires base64 encoded image)
curl -X POST http://localhost:5000/predict \
  -H "Content-Type: application/json" \
  -d '{"image": "...", "analysis_type": "CHEST"}'
```

### Test Full Integration
1. Start both services
2. Upload an X-ray image through the frontend
3. Verify predictions are from the real model (not mock)