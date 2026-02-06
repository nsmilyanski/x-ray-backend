#!/bin/bash

# Remove problematic OpenAPI annotations from all resource files
# This is a temporary fix to ensure compilation

echo "Removing OpenAPI annotations that cause compilation issues..."

# Remove @ApiResponses and @ApiResponse annotations
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/@ApiResponses/d' {} \;
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/@ApiResponse/d' {} \;

# Remove unused Parameter imports if they cause issues
find src/main/java/com/xray/resource -name "*.java" -exec sed -i '/import.*\.Parameter;/d' {} \;

echo "Fixed OpenAPI imports in resource files"