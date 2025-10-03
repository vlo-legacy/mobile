plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics.gradle)

}

android {
    namespace = "mobi.vlo.callerid"
    compileSdk = 35

    defaultConfig {
        applicationId = "mobi.vlo.callerid"
        minSdk = 28
        targetSdk = 35
        versionCode = 27
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        create("release") {
            storeFile = file("upload-keystore.jks")
            storePassword = "contrast24h"
            keyAlias = "upload"
            keyPassword = "contrast24h"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release") // Liên kết signing config với bản release
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
        }
        create("qa") {
            initWith(getByName("release"))
            matchingFallbacks.add("debug")
            isDebuggable = true
        }
    }

    firebaseCrashlytics {
        mappingFileUploadEnabled = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true // Bật desugaring
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs) // Cập nhật lên 2.1.3

    // Common
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.material3)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.material3.adaptive.navigation.suite)

    // Support Auto Store Locale for android 12 and lower
    implementation(libs.androidx.appcompat)

    // Hilt - DI
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    
    // Hilt WorkManager
    implementation(libs.androidx.hilt.work)

    // Firebase
    implementation(platform(libs.firebase.bom.v3270))
    implementation(libs.firebase.crashlytics.ndk)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config.ktx)

    // Google Play Core - App Update
    implementation(libs.app.update)
    implementation(libs.app.update.ktx)

    // Google AdMob
    implementation(libs.play.services.ads)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Splash
    implementation(libs.splash.screen)

    implementation(libs.androidx.hilt.work)

    implementation(libs.mmkv)

    // Modules
    implementation(project(":core:designsystem"))
    implementation(project(":core:common"))
    implementation(project(":core:l10n"))
    implementation(project(":core:domain"))
    implementation(project(":core:model"))
    implementation(project(":core:remote"))
    implementation(project(":core:local"))
    implementation(project(":core:notification"))
    implementation(project(":core:network"))
    implementation(project(":features:home"))
//    implementation(project(":features:chat"))
    implementation(project(":features:auth"))
    implementation(project(":features:general_setting"))
    implementation(project(":features:message"))
//    implementation(project(":service:message"))
    implementation(project(":service:call"))
    implementation(libs.firebase.messaging)
}

kapt {
    correctErrorTypes = true
}