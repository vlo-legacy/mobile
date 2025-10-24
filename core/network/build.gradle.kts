import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.apollo)
}

val prop = Properties().apply {
    load(FileInputStream(File(rootProject.projectDir, "local.properties")))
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

    // Apollo GraphQL
    implementation(libs.apollo.runtime)
    implementation(libs.apollo.normalized.cache.sqlite)

    // Keep Retrofit for gradual migration
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation("com.squareup.retrofit2:converter-scalars:2.11.0")

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.squareup.okhttp3)
    implementation(libs.squareup.okhttp3.logging.interceptor)

    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:local"))
}

apollo {
    val accessToken = prop.getProperty("APOLLO_ACCESS_TOKEN").toString()
    // info-svc
    service("info") {
        packageName.set("com.f19.network.info.graphql")
        srcDir("src/main/graphql/info")

        introspection {
            endpointUrl.set("https://api6-vlo.osdev.cloud/info/graphql")
            schemaFile.set(file("src/main/graphql/info/schema.graphqls"))
            headers.put("Authorization", "Bearer $accessToken")
        }
    }

    // user-svc
    service("user") {
        packageName.set("com.f19.network.user.graphql")
        srcDir("src/main/graphql/user")

        introspection {
            endpointUrl.set("https://api6-vlo.osdev.cloud/user/graphql")
            schemaFile.set(file("src/main/graphql/user/schema.graphqls"))
            headers.put("Authorization", "Bearer $accessToken")
        }
    }

    // notification-svc
    service("notification") {
        packageName.set("com.f19.network.notification.graphql")
        srcDir("src/main/graphql/notification")

        introspection {
            endpointUrl.set("https://api6-vlo.osdev.cloud/notification/graphql")
            schemaFile.set(file("src/main/graphql/notification/schema.graphqls"))
            headers.put("Authorization", "Bearer $accessToken")
        }
    }

    //report-svc
    service("report") {
        packageName.set("com.f19.network.report.graphql")
        srcDir("src/main/graphql/report")

        introspection {
            endpointUrl.set("https://api6-vlo.osdev.cloud/report/graphql")
            schemaFile.set(file("src/main/graphql/report/schema.graphqls"))
            headers.put("Authorization", "Bearer $accessToken")
        }
    }

    // file-svc
    service("file") {
        packageName.set("com.f19.network.file.graphql")
        srcDir("src/main/graphql/file")
        mapScalarToUpload("Upload")

        introspection {
            endpointUrl.set("https://api6-vlo.osdev.cloud/file/graphql")
            schemaFile.set(file("src/main/graphql/file/schema.graphqls"))
            headers.put("Authorization", "Bearer $accessToken")
        }
    }
}

tasks.register("downloadAllApolloSchemas") {
    group = "apollo"
    description = "Downloads all Apollo GraphQL schemas"

    dependsOn(
        "downloadInfoApolloSchemaFromIntrospection",
        "downloadUserApolloSchemaFromIntrospection",
        "downloadNotificationApolloSchemaFromIntrospection",
        "downloadReportApolloSchemaFromIntrospection",
        "downloadFileApolloSchemaFromIntrospection"
    )
}

tasks.register("generateAllApolloSources") {
    group = "apollo"
    description = "Generates all Apollo GraphQL sources"

    dependsOn(
        "generateInfoApolloSources",
        "generateUserApolloSources",
        "generateNotificationApolloSources",
        "generateReportApolloSources",
        "generateFileApolloSources"
    )
}

tasks.register("downloadApolloSchemasAndGenerateSources") {
    group = "apollo"
    description = "Downloads all Apollo GraphQL schemas and generates sources"

    dependsOn(
        "downloadAllApolloSchemas",
        "generateAllApolloSources"
    )
}