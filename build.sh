#!/bin/bash

set -e

echo "🚀 Building Online Store Application..."

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven first."
    exit 1
fi

# Clean and build
echo "📦 Cleaning previous builds..."
mvn clean

echo "🔨 Building project..."
mvn package -DskipTests

# Check if build was successful
if [ -f "target/online-store-1.0.0.jar" ]; then
    echo "✅ Build successful!"
    echo "📁 Output: target/online-store-1.0.0.jar"
    echo "🚀 Run: java -jar target/online-store-1.0.0.jar"
else
    echo "❌ Build failed!"
    exit 1
fi
