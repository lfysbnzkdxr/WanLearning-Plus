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
    }
}

rootProject.name = "WanLearning-Plus"

// Core modules
include(":core:common")
include(":core:model")
include(":core:network")
include(":core:database")
include(":core:ui")
include(":core:testing")

// Feature modules
include(":feature:home")
include(":feature:project")
include(":feature:wechat")
include(":feature:mine")
include(":feature:search")
include(":feature:article")

// App module
include(":app")
