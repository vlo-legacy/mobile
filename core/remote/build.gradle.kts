plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.kapt)
}

android {
    namespace = "com.f19.remote"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
    }

    buildTypes {
        create("qa") {
            matchingFallbacks.add("release")
        }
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
    kapt(libs.hilt.android.compiler)
    implementation("com.google.code.gson:gson:2.13.1")
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation (libs.squareup.okhttp3)

    //Paging3
    implementation(libs.paging)
}

kapt {
    correctErrorTypes = true
}

