plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.google.services)
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.f19.truecaller"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.f19.truecaller"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        create("release") {
            storeFile = file("/Users/vuluan/Documents/source_project/mobile/app/upload-keystore.jks")
   //         storeFile = file("/Volumes/SDCARD/Flutter/upload-keystore-contrast.jks") // Đường dẫn keystore
            storePassword = "contrast24h" // Mật khẩu keystore của bạn
            keyAlias = "upload" // Alias của key
            keyPassword = "contrast24h"
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release") // Liên kết signing config với bản release
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Enable Crashlytics for release builds
            firebaseCrashlytics {
                mappingFileUploadEnabled = true
            }
        }
        debug {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Enable Crashlytics for debug builds
            firebaseCrashlytics {
                mappingFileUploadEnabled = false
            }
        }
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

//    dynamicFeatures.add(":dynamicfeature:df1")

    androidResources {
        generateLocaleConfig = true
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.3") // Cập nhật lên 2.1.3

    // Common
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.material3)
    implementation(libs.androidx.ui)
//    implementation(libs.androidx.material3)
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

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation("com.google.firebase:firebase-config-ktx")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    // Google Play Core - App Update
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    // Google AdMob
    implementation("com.google.android.gms:play-services-ads:22.6.0")

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Splash
    implementation(libs.splash.screen)

    implementation(libs.androidx.hilt.work)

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
    implementation(project(":features:chat"))
    implementation(project(":features:auth"))
    implementation(project(":features:general_setting"))
    implementation(project(":features:quotes"))
    implementation(project(":features:quotedetail"))
    implementation(project(":features:favorite"))
    implementation(project(":features:profile"))
//    implementation(project(":features:callscreening"))
    implementation(project(":service:message"))
    implementation(project(":service:call"))
    implementation("com.google.firebase:firebase-messaging:24.1.1")
//    implementation(project(":dynamicfeature:df1"))
}

kapt {
    correctErrorTypes = true
}