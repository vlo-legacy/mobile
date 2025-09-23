pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "TrueCaller"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":core:l10n")
include(":core:domain")
include(":core:network")
include(":core:model")
include(":core:remote")
include(":core:local")
include(":core:designsystem")
include(":core:common")
include(":core:resource")
include(":core:notification")
include(":features:auth")
include(":features:home")
//include(":features:chat")
include(":features:general_setting")
//include(":service:message")
include(":service:call")
include(":features:message")
