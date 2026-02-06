# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a production-ready Quarkus backend application for AI-powered X-ray image classification. The system provides REST APIs for uploading medical images, processing them with CNN models, and managing analysis results with role-based user authentication.

## Commands

### Development

```bash
# Start development server (recommended)
mvn quarkus:dev

# Or run from IDE - use the main method in:
# src/main/java/com/xray/XrayBackendApplication.java

# Start with enhanced ML features
mvn quarkus:dev -Dquarkus.args="--enhanced-ml"

# Alternative command line execution
mvn compile exec:java -Dexec.mainClass="com.xray.XrayBackendApplication"
```

### IDE Integration

You can now run the application directly from your IDE:

1. **IntelliJ IDEA / Eclipse**: Right-click on `XrayBackendApplication.java` and select "Run"
2. **VS Code**: Use the "Run Java" button or Ctrl+F5
3. **Any IDE**: Run the main method in `com.xray.XrayBackendApplication`

The application will start on http://localhost:3001 with helpful startup information displayed.

### Testing

```bash
# Run all tests
mvn test

# Run integration tests
mvn verify
```

### Building

```bash
# Package for production
mvn clean package

# Build native image
mvn package -Pnative

# Build Docker image
docker build -f Dockerfile.jvm -t xray-backend .
```

### Database

```bash
# Database console (H2 dev mode)
# URL: http://localhost:3001/h2-console
# JDBC: jdbc:h2:mem:xraydb
# User: xray, Password: xray
```

### Docker Deployment

```bash
# Start full stack
docker-compose up -d

# Start with enhanced ML monitoring
docker-compose -f docker-compose-enhanced.yml up -d

# View logs
docker-compose logs -f xray-backend

# Stop services
docker-compose down
```

### Python Dependencies

```bash
# Install required ML dependencies
pip install tensorflow==2.13.0 numpy==1.24.3 Pillow==10.0.0

# Enhanced ML dependencies
pip install opencv-python scikit-learn
```

## Configuration Files

The application supports both `application.properties` and `application.yml` configuration formats:
- **application.properties**: Primary configuration file, more reliable for IDE startup
- **application.yml**: Alternative YAML format with the same settings

Both files are located in `src/main/resources/` and contain the same configuration settings.

## Architecture

### Technology Stack
- **Framework**: Quarkus 3.8.1 with Java 17
- **Database**: H2 (development) / PostgreSQL (production)
- **ORM**: Hibernate ORM with Panache
- **Security**: JWT authentication with BCrypt password hashing
- **ML Integration**: Python-based TensorFlow CNN model
- **Caching**: Local caching with Caffeine, Redis for production
- **Async Processing**: Reactive messaging with Kafka support
- **API Documentation**: OpenAPI/Swagger
- **Monitoring**: Micrometer metrics, Health checks

### Core Service Architecture
- **AnalysisService**: File upload, ML processing orchestration, result management
- **AuthService**: User authentication, JWT token management
- **SimpleMLInferenceService**: CNN model inference with Python integration
- **User Management**: Role-based access (admin, doctor, radiologist, technician)

### Domain Entities
- **User**: Authentication and authorization with roles
- **AnalysisResult**: X-ray analysis metadata and status tracking
- **Prediction**: Multi-label classification results from CNN model

### ML Integration
- **Model Location**: `../cnn_model.h5` (TensorFlow/Keras)
- **Supported Pathologies**: 15 classes including Atelectasis, Cardiomegaly, Pneumonia, etc.
- **Image Processing**: 224x224 input with ImageNet normalization
- **Inference Mode**: Asynchronous processing with status tracking

### API Structure
```
/api/auth/*           - Authentication endpoints
/api/analysis/*       - X-ray analysis endpoints
/q/health            - Health checks
/q/swagger-ui        - API documentation
/q/metrics           - Application metrics
```

### Database Schema
- **users**: User accounts with encrypted passwords and roles
- **analysis_results**: Analysis metadata with status tracking
- **predictions**: Multi-label classification outputs with confidence scores

### File Storage
- **Upload Directory**: `./uploads` (configurable)
- **Supported Formats**: PNG, JPG, JPEG, TIFF
- **Size Limits**: 50MB maximum (configurable)

### Configuration
- **Dev Profile**: H2 database, debug logging, live reload
- **Prod Profile**: PostgreSQL, optimized logging, security enabled
- **Test Profile**: In-memory H2, minimal logging

### Security Features
- JWT-based authentication with configurable expiration
- BCrypt password hashing with 12 rounds
- Role-based authorization (admin, doctor, radiologist, technician)
- CORS configuration for frontend integration
- Optional Keycloak OIDC integration for enterprise deployments

### Performance Features
- Asynchronous ML processing with CompletableFuture
- Local caching for frequently accessed data
- Redis integration for distributed caching
- Reactive messaging for scalable processing
- Health monitoring and metrics collection

### Development Features
- Hot reload in development mode
- Comprehensive test coverage with REST Assured
- OpenAPI documentation generation
- Database migration with Flyway
- Docker containerization support

## Important Notes

- **Model Dependency**: Ensure `../cnn_model.h5` exists before starting the application
- **Python Environment**: TensorFlow and dependencies must be available in the system PATH
- **Default Users**: Pre-configured test users available (see README.md for credentials)
- **Production Security**: Configure JWT secret and database credentials via environment variables
- **ML Processing**: Currently uses mock predictions; replace SimpleMLInferenceService for actual CNN inference
- **Health Checks**: Monitor `/q/health` endpoint for system status
- **File Permissions**: Ensure upload directory is writable by the application