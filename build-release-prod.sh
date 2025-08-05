#!/bin/bash

echo "🚀 Building Release APK with Production Environment..."

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Set production environment variables
print_info "Setting production environment variables..."
export DEBUG_MODE="false"
export BACKEND_URL="https://api-vlo-test.osdev.cloud/"
export BACKEND_URL_DEV="https://api6-vlo.osdev.cloud"
export BACKEND_URL_STAGING="https://api6-vlo.osdev.cloud"
export BACKEND_URL_PROD="https://api-vlo-test.osdev.cloud"
export ENABLE_DEBUG_LOGGING="false"
export ENABLE_NETWORK_LOGGING="false"

# Load keystore environment variables if available
if [ -f "keystore.env" ]; then
    print_info "Loading keystore environment variables..."
    source keystore.env
else
    print_warning "keystore.env not found, using default values..."
    export KEYSTORE_PATH="../app/keystore.jks"
    export KEYSTORE_PASSWORD="vlo2025"
    export KEY_ALIAS="vlo"
    export KEY_PASSWORD="vlo2025"
fi

print_info "Environment configuration:"
echo "   🌍 Environment: PRODUCTION"
echo "   🔗 Backend URL: $BACKEND_URL_PROD"
echo "   🐛 Debug Mode: $DEBUG_MODE"
echo "   📝 Debug Logging: $ENABLE_DEBUG_LOGGING"
echo "   🌐 Network Logging: $ENABLE_NETWORK_LOGGING"
echo ""

# Build release APK
print_info "Building release APK with production configuration..."
./gradlew clean assembleRelease --stacktrace

if [ $? -eq 0 ]; then
    print_success "Release APK built successfully!"
    
    # Check for signed APK
    SIGNED_APK="app/build/outputs/apk/release/app-release.apk"
    UNSIGNED_APK="app/build/outputs/apk/release/app-release-unsigned.apk"
    
    if [ -f "$SIGNED_APK" ]; then
        print_success "✅ Signed APK created: $SIGNED_APK"
        ls -lh "$SIGNED_APK"
    elif [ -f "$UNSIGNED_APK" ]; then
        print_warning "⚠️ Only unsigned APK found: $UNSIGNED_APK"
        ls -lh "$UNSIGNED_APK"
    else
        print_error "❌ No APK found in release directory"
    fi
    
    # Show all APKs
    echo ""
    print_info "All APK files:"
    find app/build/outputs/apk -name "*.apk" -exec ls -lh {} \;
    
else
    print_error "❌ Build failed!"
    exit 1
fi 