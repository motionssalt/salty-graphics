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

rootProject.name = "salty-graphics"
include(":ui-core")
include(":ui-scaffold")
project(":ui-scaffold").projectDir = file("libs/ui-scaffold")
project(":ui-core").projectDir = file("libs/ui-core")
include(":history")
project(":history").projectDir = file("libs/history")
include(":engine")
include(":ui-kit")
include(":app")
