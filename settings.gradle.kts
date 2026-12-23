pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://sdk.justtrack.io/maven")
    }
}

rootProject.name = "justtrack-kotlin-multiplatform-sdk-root"

// The project name becomes the Maven artifact ID, io.justtrack:justtrack-kotlin-multiplatform-sdk.
include(":justtrack-kotlin-multiplatform-sdk")
project(":justtrack-kotlin-multiplatform-sdk").projectDir = file("sdk")

include(":example:shared", ":example:androidApp")
