#!/bin/bash

# Script to start the Python ML model service

echo "Starting X-Ray Model Service..."

# Navigate to script directory
cd "$(dirname "$0")"

# Check if virtual environment exists in parent directory
if [ -d "../../.venv" ]; then
    echo "Activating existing virtual environment..."
    source ../../.venv/bin/activate
else
    echo "Creating new virtual environment..."
    python3 -m venv venv
    source venv/bin/activate
    
    echo "Installing dependencies..."
    pip install -r requirements.txt
fi

# Check if model exists
if [ ! -f "../../cnn_model.h5" ]; then
    echo "WARNING: Model file not found at ../../cnn_model.h5"
    echo "The service will start but predictions will fail until model is available"
fi

# Set environment variables
export MODEL_PATH="../../cnn_model.h5"
export PORT=5000
export FLASK_APP=model_service.py

# Start the service
echo "Starting Flask server on port 5000..."
python model_service.py