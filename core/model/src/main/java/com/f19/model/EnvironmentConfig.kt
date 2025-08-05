package com.f19.model

/**
 * Environment configuration for the app
 * Supports different environments: development, staging, production
 */
object EnvironmentConfig {
    
    // Environment types
    enum class Environment {
        DEVELOPMENT,
        STAGING,
        PRODUCTION
    }
    
    // Current environment detection - simplified for library module
    val currentEnvironment: Environment
        get() = when {
            isDebugMode() -> Environment.DEVELOPMENT
            else -> Environment.PRODUCTION
        }
    
    // Backend URLs
    val backendUrl: String
        get() = when (currentEnvironment) {
            Environment.DEVELOPMENT -> {
                System.getenv("BACKEND_URL_DEV") ?: System.getenv("BACKEND_URL") ?: "https://api6-vlo.osdev.cloud"
            }
            Environment.STAGING -> {
                System.getenv("BACKEND_URL_STAGING") ?: System.getenv("BACKEND_URL") ?: "https://api6-vlo.osdev.cloud"
            }
            Environment.PRODUCTION -> {
                System.getenv("BACKEND_URL_PROD") ?: System.getenv("BACKEND_URL") ?: "https://api-vlo-test.osdev.cloud"
            }
        }
    
    // API Configuration
    val apiTimeout: Long
        get() = System.getenv("API_TIMEOUT")?.toLongOrNull() ?: 30000L
    
    val apiRetryCount: Int
        get() = System.getenv("API_RETRY_COUNT")?.toIntOrNull() ?: 3
    
    // Firebase Configuration
    val firebaseProjectId: String
        get() = System.getenv("FIREBASE_PROJECT_ID") ?: "vlo-app"
    
    val firebaseApiKey: String
        get() = System.getenv("FIREBASE_API_KEY") ?: ""
    
    // App Configuration - simplified for library module
    val appVersion: String
        get() = System.getenv("APP_VERSION") ?: "1.0.0"
    
    val buildNumber: String
        get() = System.getenv("BUILD_NUMBER") ?: "1"
    
    // Feature Flags
    val enableDebugLogging: Boolean
        get() = System.getenv("ENABLE_DEBUG_LOGGING")?.toBoolean() ?: isDebugMode()
    
    val enableCrashReporting: Boolean
        get() = System.getenv("ENABLE_CRASH_REPORTING")?.toBoolean() ?: true
    
    val enableAnalytics: Boolean
        get() = System.getenv("ENABLE_ANALYTICS")?.toBoolean() ?: true
    
    // Network Configuration
    val enableNetworkLogging: Boolean
        get() = System.getenv("ENABLE_NETWORK_LOGGING")?.toBoolean() ?: isDebugMode()
    
    val networkCacheSize: Int
        get() = System.getenv("NETWORK_CACHE_SIZE")?.toIntOrNull() ?: 10 * 1024 * 1024 // 10MB
    
    // Security Configuration
    val enableCertificatePinning: Boolean
        get() = System.getenv("ENABLE_CERTIFICATE_PINNING")?.toBoolean() ?: true
    
    val enableBiometricAuth: Boolean
        get() = System.getenv("ENABLE_BIOMETRIC_AUTH")?.toBoolean() ?: true
    
    // Performance Configuration
    val enableImageCaching: Boolean
        get() = System.getenv("ENABLE_IMAGE_CACHING")?.toBoolean() ?: true
    
    val imageCacheSize: Int
        get() = System.getenv("IMAGE_CACHE_SIZE")?.toIntOrNull() ?: 50 * 1024 * 1024 // 50MB
    
    // Helper function to detect debug mode without BuildConfig
    private fun isDebugMode(): Boolean {
        return try {
            // Try to get debug flag from environment
            System.getenv("DEBUG_MODE")?.toBoolean() ?: false
        } catch (e: Exception) {
            // Default to false if not set
            false
        }
    }
    
    // Debug Information
    fun getDebugInfo(): Map<String, String> {
        return mapOf(
            "Environment" to currentEnvironment.name,
            "Backend URL" to backendUrl,
            "API Timeout" to apiTimeout.toString(),
            "API Retry Count" to apiRetryCount.toString(),
            "Firebase Project ID" to firebaseProjectId,
            "App Version" to appVersion,
            "Build Number" to buildNumber,
            "Debug Logging" to enableDebugLogging.toString(),
            "Crash Reporting" to enableCrashReporting.toString(),
            "Analytics" to enableAnalytics.toString(),
            "Network Logging" to enableNetworkLogging.toString(),
            "Certificate Pinning" to enableCertificatePinning.toString(),
            "Biometric Auth" to enableBiometricAuth.toString(),
            "Image Caching" to enableImageCaching.toString()
        )
    }
} 