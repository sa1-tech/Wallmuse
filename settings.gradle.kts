pluginManagement {
    repositories {
        // ✅ Google's plugins (AGP, Firebase, Play Services, etc.)
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }

        // ✅ Needed for Retrofit, Glide, Room, and others
        mavenCentral()

        // ✅ Gradle plugin portal (for safe plugin resolution)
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

// ✅ Project name and module declaration
rootProject.name = "WallMuse"
include(":app")
