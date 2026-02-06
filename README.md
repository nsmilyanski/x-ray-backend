# X-Ray Classification Backend

A production-ready Quarkus backend application for AI-powered X-ray image classification. This application provides REST APIs for uploading medical images, processing them with CNN models, and managing analysis results.

## Features

- **AI-Powered Analysis**: Integration with trained CNN model for chest X-ray pathology detection
- **User Management**: Authentication and role-based authorization
- **File Upload**: Support for medical image formats (PNG, JPG, JPEG, TIFF)
- **Real-time Processing**: Asynchronous ML model inference
- **RESTful APIs**: Comprehensive API endpoints with OpenAPI documentation
- **Database Persistence**: Analysis results and user data storage
- **Docker Support**: Containerized deployment with Docker Compose
- **Health Monitoring**: Built-in health checks and metrics
- **Security**: JWT-based authentication with optional Keycloak integration

## Architecture

- **Framework**: Quarkus 3.8.1 (Java 17)
- **Database**: H2 (development) / PostgreSQL (production)
- **ORM**: Hibernate ORM with Panache
- **Security**: JWT tokens, BCrypt password hashing
- **ML Integration**: Python/TensorFlow CNN model
- **API Documentation**: OpenAPI/Swagger
- **Containerization**: Docker with multi-stage builds

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- Python 3.8+ with TensorFlow
- Docker & Docker Compose (optional)

### 1. Clone and Setup

```bash
cd /home/nikola/python/xray-backend
```

### 2. Build the Application

```bash
mvn clean package
```

### 3. Run in Development Mode

```bash
mvn quarkus:dev
```

The application will start on `http://localhost:3001`

### 4. Using Docker Compose (Recommended)

```bash
# Start all services (backend, database, optional Keycloak)
docker-compose up -d

# View logs
docker-compose logs -f xray-backend

# Stop services
docker-compose down
```

## API Endpoints

The API is available at `http://localhost:3001/api` with the following endpoints:

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration  
- `GET /api/auth/me` - Get current user info
- `POST /api/auth/logout` - User logout

### Analysis
- `POST /api/analysis/upload` - Upload and analyze X-ray image
- `GET /api/analysis/results` - Get paginated analysis results
- `GET /api/analysis/results/{id}` - Get specific analysis result
- `DELETE /api/analysis/results/{id}` - Delete analysis result
- `POST /api/analysis/results/{id}/retry` - Retry failed analysis
- `GET /api/analysis/types` - Get supported analysis types
- `GET /api/analysis/statistics` - Get analysis statistics

### API Documentation

- Swagger UI: `http://localhost:3001/q/swagger-ui`
- OpenAPI Spec: `http://localhost:3001/q/openapi`

## Configuration

### Application Configuration

Key configuration properties in `src/main/resources/application.yml`:

```yaml
app:
  file-storage:
    base-path: "./uploads"
    max-file-size: 50MB
  ml:
    model-path: "../cnn_model.h5"
    python-script-path: "./ml/predict.py"
  security:
    jwt:
      secret: "your-jwt-secret-key"
      expiration: 86400  # 24 hours
```

### Environment Variables

For production deployment:

```bash
# Database
QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://localhost:5432/xraydb
QUARKUS_DATASOURCE_USERNAME=xray
QUARKUS_DATASOURCE_PASSWORD=your-password

# Security
JWT_SECRET=your-production-jwt-secret

# File Storage
APP_FILE_STORAGE_BASE_PATH=/opt/uploads

# ML Model
APP_ML_MODEL_PATH=/opt/models/cnn_model.h5
```

## Database Schema

The application uses the following main entities:

- **Users**: User accounts with roles (admin, doctor, radiologist, technician)
- **AnalysisResults**: X-ray analysis metadata and status
- **Predictions**: Individual pathology predictions from CNN model

Database migrations are handled by Flyway and located in `src/main/resources/db/migration/`.

## ML Model Integration

The application integrates with a Python-based CNN model for chest X-ray analysis:

### Supported Pathologies (15 classes)
- No Finding
- Atelectasis
- Cardiomegaly
- Effusion
- Infiltration
- Mass
- Nodule
- Pneumonia
- Pneumothorax
- Consolidation
- Edema
- Emphysema
- Fibrosis
- Pleural Thickening
- Hernia

### Model Requirements
- Input: 224x224 PNG images with ImageNet normalization
- Output: Multi-label classification probabilities
- Framework: TensorFlow/Keras
- Model file: `cnn_model.h5` (should be in parent directory)

## User Roles

- **Admin**: Full system access, can manage all data
- **Doctor**: Can view and analyze X-ray results
- **Radiologist**: Advanced diagnostic capabilities
- **Technician**: Can upload and process X-ray images

## Development

### Running Tests

```bash
mvn test
```

### Building Native Image

```bash
mvn package -Pnative
```

### Development Database

The application uses H2 in-memory database in development mode:
- Console: `http://localhost:3001/h2-console`
- JDBC URL: `jdbc:h2:mem:xraydb`
- Username: `xray`
- Password: `xray`

### Default Users

The application includes default test users:

```
Email: admin@xray-platform.com
Password: password123
Role: admin

Email: doctor@hospital.com  
Password: password123
Role: doctor

Email: tech@hospital.com
Password: password123  
Role: technician
```

## Production Deployment

### Docker Deployment

1. **Build and deploy with Docker Compose:**
```bash
docker-compose -f docker-compose.yml up -d
```

2. **Use production database:**
```bash
# Update docker-compose.yml to use PostgreSQL
# Set QUARKUS_PROFILE=prod
```

### Manual Deployment

1. **Package the application:**
```bash
mvn clean package -Pproduction
```

2. **Set production environment variables**

3. **Run with external database:**
```bash
java -jar target/quarkus-app/quarkus-run.jar
```

## Monitoring and Health

- Health checks: `http://localhost:3001/q/health`
- Metrics: `http://localhost:3001/q/metrics`  
- Health UI: `http://localhost:3001/q/health-ui`

## Security Considerations

- JWT tokens with configurable expiration
- BCrypt password hashing with configurable rounds
- CORS configuration for frontend integration
- File upload validation and size limits
- Role-based access control
- Input validation and sanitization

## Troubleshooting

### Common Issues

1. **ML Model Not Found**
   - Ensure `cnn_model.h5` exists in the correct path
   - Check file permissions

2. **Python Dependencies**
   - Install required packages: `pip install tensorflow numpy pillow`
   - Verify Python 3.8+ is available

3. **Database Connection**
   - Check database configuration in application.yml
   - Verify database service is running

4. **File Upload Issues**
   - Check file size limits in configuration
   - Verify upload directory permissions

### Logs

View application logs:
```bash
# Development
tail -f target/quarkus.log

# Docker
docker-compose logs -f xray-backend
```

## Contributing

1. Follow Java coding standards and naming conventions
2. Write unit tests for new functionality
3. Update API documentation for new endpoints
4. Test with sample X-ray images
5. Ensure security best practices

## License

This project is licensed under the MIT License.

## Support

For technical support or questions:
- Check the API documentation at `/q/swagger-ui`
- Review application logs for error details
- Ensure all prerequisites are properly installed