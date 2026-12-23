import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

android {
    namespace = "io.justtrack.kmp.example"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        // The native test apps' ID, so their API tokens work.
        applicationId = "io.justtrack.testapp"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.compileSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":example:shared"))
    implementation(libs.androidx.activity.compose)
}

ktlint {
    version.set(libs.versions.ktlint)
}

detekt {
    config.setFrom(rootProject.layout.projectDirectory.file("sdk/detekt.yml"))
    buildUponDefaultConfig = true
}
