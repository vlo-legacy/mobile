plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.f19.common"
    compileSdk = 35

    defaultConfig {
        minSdk = 28

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures{
        buildConfig = true
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Kotlin Serialization
    implementation(libs.kotlinx.serialization.json)

    implementation("androidx.biometric:biometric:1.2.0-alpha05")
    implementation(libs.androidx.biometric)
    //UI
    implementation(libs.material3)
    implementation(libs.androidx.lifecycle.viewmodel.android)
    //
    implementation(libs.net.openhft)
    
    // Firebase Crashlytics
//    implementation(platform(libs.firebase.bom.v3270))
    implementation(libs.firebase.crashlytics.ndk)
    implementation(platform(libs.firebase.bom.v3270))
    
    // AdMob
    implementation(libs.play.services.ads)
    implementation(libs.androidx.appcompat)
    // Phone number santization
    implementation(libs.googlecode.libphonenumber)
    implementation(project(":core:l10n"))
    implementation(project(":core:model"))

    testImplementation(libs.junit)
}