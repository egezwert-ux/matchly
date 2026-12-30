pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = java.net.URI("https://jitpack.io") }
        // ironSource SDK deposu
        maven { url = java.net.URI("https://android-sdk.is.com/") }
    }
}

rootProject.name = "MatchlyPredictions"
include(":app")
project(":app").projectDir = file("android/app")
