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
    }
}

check(JavaVersion.current() >= JavaVersion.VERSION_25) {
    "Run Gradle with Java 25 or later (found ${JavaVersion.current()})."
}

rootProject.name = "android-app"
include(":domain")
include(":application")
include(":infrastructure-system")
include(":infrastructure-ui")
include(":main")
include(":architecture-tests")
