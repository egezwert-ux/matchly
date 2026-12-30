pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven { url = java.net.URI("https://jitpack.io") }
        // Appodeal Artifactory
        maven { url = java.net.URI("https://artifactory.appodeal.com/appodeal") }
    }
}

rootProject.name = "MatchlyPredictions"
include(":app")
