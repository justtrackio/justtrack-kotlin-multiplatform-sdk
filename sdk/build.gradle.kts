import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.HostManager
import org.jetbrains.kotlin.konan.target.KonanTarget
import java.util.Properties

plugins {
    `maven-publish`
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

fun rootProperties(fileName: String): Provider<Properties> = providers
    .fileContents(rootProject.layout.projectDirectory.file(fileName))
    .asText
    .map { text -> Properties().apply { load(text.reader()) } }

val sdkVersion: String = providers
    .gradleProperty("sdkVersion")
    .orElse(rootProperties("version.properties").map { "${it["VERSION_MAJOR"]}.${it["VERSION_MINOR"]}.${it["VERSION_PATCH"]}${it["VERSION_TYPE"]}" })
    .get()

group = "io.justtrack"
version = sdkVersion

// scripts/release.sh sets sdkVersion. What it publishes has no paths of this Mac in it, local builds keep them for the debugger.
val isPublishing = providers.gradleProperty("sdkVersion").isPresent

val iosLibrariesDir = layout.buildDirectory.dir("ios/libraries")

val buildIosLibraries by tasks.registering(Exec::class) {
    description = "Builds the static JustTrackSDK and JustTrackKmpShim libraries for the iOS targets."
    val script = file("ios/build-libraries.sh")
    val iosSdkVersion = libs.versions.justtrackIosSdk.get()
    val xcodeVersion = libs.versions.xcode.get()
    inputs.file(script)
    inputs.dir("ios/JustTrackKmpShim")
    inputs.property("iosSdkVersion", iosSdkVersion)
    inputs.property("xcodeVersion", xcodeVersion)
    inputs.property("isPublishing", isPublishing)
    outputs.dir(iosLibrariesDir)
    // Skipped in the IDE sync, so a Mac without the iOS setup can still sync. KGP lets the cinterop fail there.
    val ideSync = providers.systemProperty("idea.sync.active").map { it.toBoolean() }.orElse(false)
    onlyIf { HostManager.hostIsMac && !ideSync.get() }
    commandLine(
        "bash",
        script.path,
        iosSdkVersion,
        xcodeVersion,
        iosLibrariesDir.get().asFile.path,
        layout.buildDirectory.dir("ios/work").get().asFile.path,
        isPublishing.toString(),
    )
}

kotlin {
    explicitApi()

    compilerOptions {
        // Opts in to expect classes such as JustTrackContext, which Kotlin 2.2.21 still marks as Beta (KT-61573).
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    androidLibrary {
        namespace = "io.justtrack.kmp"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        aarMetadata {
            // From AGP 9 on, the default is compileSdk, which would force apps onto compileSdk 36.
            minCompileSdk = 1
        }
        withHostTestBuilder {}
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    iosArm64()
    iosSimulatorArm64()

    targets.withType<KotlinNativeTarget>().configureEach {
        if (isPublishing) {
            compilerOptions.freeCompilerArgs.add("-Xklib-relative-path-base=$rootDir")
        }
        val sdk = if (konanTarget == KonanTarget.IOS_ARM64) "iphoneos" else "iphonesimulator"
        compilations.getByName("main").cinterops.create("JustTrackKmpShim") {
            definitionFile.set(file("src/nativeInterop/cinterop/JustTrackKmpShim.def"))
            packageName("io.justtrack.kmp.internal.shim")
            includeDirs(iosLibrariesDir.map { it.dir("$sdk/include") })
            extraOpts("-libraryPath", iosLibrariesDir.get().dir(sdk).asFile.path)
            // The klib embeds the libraries, so the cinterop task reruns when they change.
            tasks.named(interopProcessingTaskName) { inputs.files(buildIosLibraries) }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.justtrack.android.sdk)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.runner)
        }
        matching { it.name.startsWith("ios") }.configureEach {
            languageSettings.optIn("kotlinx.cinterop.ExperimentalForeignApi")
            languageSettings.optIn("kotlinx.cinterop.BetaInteropApi")
        }
    }
}

ktlint {
    version.set(libs.versions.ktlint)
}

detekt {
    config.setFrom("detekt.yml")
    buildUponDefaultConfig = true
    // The default, src/main and src/test, misses the KMP source sets.
    source.setFrom("src")
}

// The version picks the repository, so a dev build never reaches /maven.
val mavenUrlKey = when {
    sdkVersion.matches(Regex("""\d+\.\d+\.\d+(-rc\d+)?""")) -> "mavenPublicUrl"
    sdkVersion.matches(Regex("""\d+\.\d+\.\d+-dev-[\w-]+-\d+""")) -> "mavenPublicTestUrl"
    else -> throw GradleException("Can't publish version $sdkVersion: it must be X.Y.Z, X.Y.Z-rc<n> or X.Y.Z-dev-<topic>-<n>.")
}
val mavenUrl: String? = rootProperties("local.properties").map { it.getProperty(mavenUrlKey) }.orNull

publishing {
    repositories {
        // Only the Macs that publish have the URLs. Everything else also works without them.
        if (mavenUrl != null) {
            maven(mavenUrl) {
                name = "justtrack"
                authentication { create<AwsImAuthentication>("aws") }
            }
        }
    }

    publications.withType<MavenPublication>().configureEach {
        artifact(rootProject.file("LICENSE")) {
            classifier = "license"
            extension = "txt"
        }
        pom {
            name = "justtrack Kotlin Multiplatform SDK"
            description = "justtrack is AppLike Group's next level attribution & UA automation platform - " +
                "built by app publishers for app publishers."
            url = "https://justtrack.io/"
            licenses {
                license {
                    name = "MIT License"
                    url = provider { "https://sdk.justtrack.io/maven/io/justtrack/$artifactId/$version/$artifactId-$version-license.txt" }
                    distribution = "repo"
                }
            }
        }
    }
}

tasks.register("printMavenUrl") {
    description = "Prints the URL of the Maven repository this version is published to, for scripts/release.sh."
    doLast { println(mavenUrl ?: throw GradleException("$mavenUrlKey is missing in local.properties.")) }
}
