#!/bin/bash

# X-Ray Classification Backend Start Script

echo "🩻 X-Ray Classification Backend Setup"
echo "===================================="

# Check Java version
echo "Checking Java version..."
java -version 2>&1 | head -1
echo ""

# Check Maven
echo "Checking Maven..."
mvn -version | head -1
echo ""

# Check Python
echo "Checking Python..."
python3 --version
echo ""

# Check if cnn_model.h5 exists
echo "Checking for CNN model..."
if [ -f "../cnn_model.h5" ]; then
    echo "✅ CNN model found: ../cnn_model.h5"
else
    echo "⚠️  CNN model not found at ../cnn_model.h5"
    echo "   Please ensure the trained model file is available"
fi
echo ""

# Create uploads directory
echo "Creating uploads directory..."
mkdir -p uploads
echo "✅ Uploads directory created"
echo ""

# Install Python dependencies
echo "Installing Python dependencies..."
pip3 install --quiet tensorflow==2.13.0 numpy==1.24.3 Pillow==10.0.0
echo "✅ Python dependencies installed"
echo ""

echo "Starting Quarkus application in development mode..."
echo "API will be available at: http://localhost:3001"
echo "Swagger UI: http://localhost:3001/q/swagger-ui"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Start the application
mvn quarkus:dev