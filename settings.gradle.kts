rootProject.name = "3apps"

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":backend")
include(":shared")
include(":app-getmystuff:composeApp")
include(":app-groceries:composeApp")
include(":app-opennow:composeApp")
