plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "com.f19.domain"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.hilt.android)
    implementation(libs.play.services.basement)
    kapt(libs.hilt.android.compiler)

    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:remote"))
    implementation(project(":core:local"))
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
// Gson
    implementation("com.google.code.gson:gson:2.13.1")
// OkHttp Logging Interceptor (đã có trong NetworkModule)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
}