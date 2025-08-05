#!/bin/bash

echo "🔐 Creating Android Keystore for VLO App..."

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

# Keystore configuration
KEYSTORE_PATH="app/keystore.jks"
KEYSTORE_PASSWORD="vlo2025"
KEY_ALIAS="vlo"
KEY_PASSWORD="vlo2025"
VALIDITY_DAYS="365"  # 1 year

# Check if keystore already exists
if [ -f "$KEYSTORE_PATH" ]; then
    print_warning "Keystore already exists at $KEYSTORE_PATH"
    read -p "Do you want to overwrite it? (y/N): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_info "Keystore creation cancelled."
        exit 0
    fi
fi

# Create app directory if it doesn't exist
mkdir -p app

print_info "Generating keystore with the following configuration:"
echo ""
echo "📁 Keystore Path: $KEYSTORE_PATH"
echo "🔑 Keystore Password: $KEYSTORE_PASSWORD"
echo "🏷️ Key Alias: $KEY_ALIAS"
echo "🔐 Key Password: $KEY_PASSWORD"
echo "⏰ Validity: $VALIDITY_DAYS days"
echo ""

# Generate keystore using keytool
print_info "Creating keystore..."
keytool -genkey -v \
    -keystore "$KEYSTORE_PATH" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity "$VALIDITY_DAYS" \
    -storepass "$KEYSTORE_PASSWORD" \
    -keypass "$KEY_PASSWORD" \
    -dname "CN=VLO App, OU=Development, O=VLO Company, L=City, S=State, C=VN"

if [ $? -eq 0 ]; then
    print_success "Keystore created successfully!"
    
    # Verify keystore
    print_info "Verifying keystore..."
    keytool -list -v -keystore "$KEYSTORE_PATH" -storepass "$KEYSTORE_PASSWORD" | head -20
    
    # Set permissions
    chmod 600 "$KEYSTORE_PATH"
    
    # Create environment variables file
    print_info "Creating environment variables file..."
    cat > keystore.env << EOF
# Keystore Configuration for VLO Android App
KEYSTORE_PATH=$KEYSTORE_PATH
KEYSTORE_PASSWORD=$KEYSTORE_PASSWORD
KEY_ALIAS=$KEY_ALIAS
KEY_PASSWORD=$KEY_PASSWORD
EOF
    
    print_success "Environment variables saved to keystore.env"
    
    echo ""
    print_success "🎉 Keystore setup completed!"
    echo ""
    echo "📁 Keystore location: $KEYSTORE_PATH"
    echo "🔑 Keystore password: $KEYSTORE_PASSWORD"
    echo "🏷️ Key alias: $KEY_ALIAS"
    echo "🔐 Key password: $KEY_PASSWORD"
    echo ""
    echo "📋 Next steps:"
    echo "   1. Keep your keystore file secure"
    echo "   2. Backup the keystore file"
    echo "   3. Use the environment variables for signing"
    echo ""
    echo "🚀 To build signed APK:"
    echo "   source keystore.env && ./gradlew assembleRelease"
    
else
    print_error "Failed to create keystore!"
    exit 1
fi 