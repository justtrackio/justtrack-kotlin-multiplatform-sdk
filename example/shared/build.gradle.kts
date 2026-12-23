import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

val localProperties =
    providers
        .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText
        .map { text -> Properties().apply { load(text.reader()) } }

fun localProperty(key: String): Provider<String> = localProperties.map { it.getProperty(key) }

/** Writes the API token and the server URL from `local.properties` into `ExampleConfig.kt`. */
abstract class GenerateExampleConfig : DefaultTask() {
    @get:Input
    @get:Optional
    abstract val apiToken: Property<String>

    @get:Input
    @get:Optional
    abstract val serverUrl: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        fun literal(value: Property<String>) = value.orNull?.let { "\"" + it.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\"" }
        val file = outputDir.file("io/justtrack/kmp/example/ExampleConfig.kt").get().asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package io.justtrack.kmp.example
            |
            |/** Generated from `local.properties`. A value is null when its key is missing. */
            |object ExampleConfig {
            |    val apiToken: String? = ${literal(apiToken)}
            |    val serverUrl: String? = ${literal(serverUrl)}
            |}
            |
            """.trimMargin(),
        )
    }
}

fun registerExampleConfig(platform: String, tokenKey: String) = tasks.register<GenerateExampleConfig>("generate${platform}ExampleConfig") {
    apiToken.set(localProperty(tokenKey))
    serverUrl.set(localProperty("JUSTTRACK_SANDBOX_ROOT"))
    outputDir.set(layout.buildDirectory.dir("generated/exampleConfig/$platform"))
}

kotlin {
    androidLibrary {
        namespace = "io.justtrack.kmp.example.shared"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // Linking Compose for release takes minutes per target, so only Xcode's Release configuration does it.
    val frameworkType = NativeBuildType.valueOf(providers.environmentVariable("CONFIGURATION").getOrElse("Debug").uppercase())
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework(listOf(frameworkType)) {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":justtrack-kotlin-multiplatform-sdk"))
            implementation(compose.foundation)
            implementation(compose.material3)
        }
        androidMain {
            kotlin.srcDir(registerExampleConfig("Android", "token-android"))
        }
        iosMain {
            kotlin.srcDir(registerExampleConfig("Ios", "token-ios"))
        }
    }
}

ktlint {
    version.set(libs.versions.ktlint)
}

detekt {
    config.setFrom(rootProject.layout.projectDirectory.file("sdk/detekt.yml"))
    buildUponDefaultConfig = true
    source.setFrom("src")
}
