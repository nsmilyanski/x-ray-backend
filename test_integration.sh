#!/bin/bash

echo "================================================="
echo "X-Ray Model Integration Test"
echo "================================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if model file exists
echo -e "\n${YELLOW}1. Checking for model file...${NC}"
if [ -f "../cnn_model.h5" ]; then
    echo -e "${GREEN}✓ Model file found at ../cnn_model.h5${NC}"
else
    echo -e "${RED}✗ Model file not found at ../cnn_model.h5${NC}"
    exit 1
fi

# Check Python environment
echo -e "\n${YELLOW}2. Checking Python environment...${NC}"
if [ -d "../.venv" ]; then
    echo -e "${GREEN}✓ Virtual environment found${NC}"
    source ../.venv/bin/activate
    
    # Check required packages
    echo "   Checking required packages..."
    python -c "import tensorflow" 2>/dev/null && echo -e "   ${GREEN}✓ TensorFlow installed${NC}" || echo -e "   ${RED}✗ TensorFlow not installed${NC}"
    python -c "import flask" 2>/dev/null && echo -e "   ${GREEN}✓ Flask installed${NC}" || echo -e "   ${RED}✗ Flask not installed${NC}"
    python -c "import PIL" 2>/dev/null && echo -e "   ${GREEN}✓ Pillow installed${NC}" || echo -e "   ${RED}✗ Pillow not installed${NC}"
else
    echo -e "${RED}✗ Virtual environment not found${NC}"
fi

# Test Python service startup (in background)
echo -e "\n${YELLOW}3. Testing Python service startup...${NC}"
cd ml
timeout 10 python model_service.py > /tmp/ml_service.log 2>&1 &
ML_PID=$!
sleep 5

# Check if service started
if kill -0 $ML_PID 2>/dev/null; then
    echo -e "${GREEN}✓ Python service started successfully${NC}"
    
    # Test health endpoint
    echo -e "\n${YELLOW}4. Testing health endpoint...${NC}"
    HEALTH_RESPONSE=$(curl -s http://localhost:5000/health 2>/dev/null)
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Health endpoint responding${NC}"
        echo "   Response: $HEALTH_RESPONSE"
    else
        echo -e "${RED}✗ Health endpoint not responding${NC}"
    fi
    
    # Kill the test service
    kill $ML_PID 2>/dev/null
else
    echo -e "${RED}✗ Python service failed to start${NC}"
    echo "   Check /tmp/ml_service.log for errors"
fi

# Check Java backend configuration
echo -e "\n${YELLOW}5. Checking Java backend configuration...${NC}"
if grep -q "use-python-service: true" src/main/resources/application.yml; then
    echo -e "${GREEN}✓ Python service enabled in configuration${NC}"
else
    echo -e "${RED}✗ Python service not enabled in configuration${NC}"
fi

if grep -q "use-real-model: true" src/main/resources/application.yml; then
    echo -e "${GREEN}✓ Real model enabled in configuration${NC}"
else
    echo -e "${YELLOW}⚠ Real model not enabled, using mock predictions${NC}"
fi

echo -e "\n================================================="
echo -e "${YELLOW}Integration Setup Summary:${NC}"
echo "================================================="
echo "To use the real model:"
echo "1. Start Python service: cd ml && ./start_model_service.sh"
echo "2. Start Java backend: ./mvnw quarkus:dev"
echo "3. The backend will automatically use the Python service"
echo ""
echo "Configuration can be changed in src/main/resources/application.yml"
echo "Set 'use-real-model: false' to use mock predictions as fallback"
echo "================================================="