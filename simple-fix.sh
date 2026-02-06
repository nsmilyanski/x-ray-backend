#!/bin/bash

# More comprehensive fix for compilation issues

echo "Fixing all OpenAPI annotation issues..."

# Remove all @Parameter annotations that cause issues
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/@Parameter(/,/)/d' {} \;

# Remove malformed @ApiResponse annotations  
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/@org\.eclipse\.microprofile\.openapi\.annotations\.responses\.ApiResponse(/,/)/d' {} \;

# Remove standalone closing braces that are left over
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/^[[:space:]]*})[[:space:]]*$/d' {} \;

# Fix any hanging opening braces by removing them
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/^[[:space:]]*{[[:space:]]*$/d' {} \;

echo "Cleaned up annotation syntax issues"