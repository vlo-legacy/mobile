plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.ksp)
}

android {
    namespace = "com.f19.network"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://api6-vlo.osdev.cloud/\"")
        }

        create("qa") {
            buildConfigField("String", "BASE_URL", "\"https://api6-vlo.osdev.cloud/\"")
            matchingFallbacks.add("release")
        }

        release {
            buildConfigField("String", "BASE_URL", "\"https://api.vlo.mobi/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.retrofit)
    implementation (libs.converter.gson)
    implementation("com.squareup.retrofit2:converter-scalars:2.11.0")
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    implementation (libs.squareup.okhttp3)
    implementation(libs.squareup.okhttp3.logging.interceptor)
    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
//// Gson
//    implementation("com.google.code.gson:gson:2.13.1")
//// OkHttp Logging Interceptor (đã có trong NetworkModule)
//    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:local"))
}

kapt {
    correctErrorTypes = true
}