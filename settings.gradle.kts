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

rootProject.name = "AndroidSample"
include(":core")
include(":app")      // MVVM — la que se sube a Play Store
include(":app-mvi")  // mismo demo con MVI
include(":app-mvp")  // mismo demo con MVP
include(":app-fundamentals")  // los 4 componentes: Activity, Service, Broadcast, ContentProvider
include(":app-coroutines")    // coroutines, hilos, launch/async, cancelación, Job vs SupervisorJob
