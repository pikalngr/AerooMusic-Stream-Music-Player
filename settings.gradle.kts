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
        maven("https://jitpack.io")
    }
}

rootProject.name = "Aeroomusic"
include(
    ":bitchord",
    ":app",
    ":core:model",
    ":core:designsystem",
    ":core:ui",
    ":core:datastore",
    ":core:database",
    ":domain:provider",
    ":domain:queue",
    ":data:lastfm",
    ":provider:ytmusic",
    ":feature:onboarding",
    ":feature:home",
    ":feature:search",
    ":feature:library",
    ":feature:detail",
    ":feature:nowplaying",
    ":feature:queue",
    ":feature:settings",
)
