# justtrack Kotlin Multiplatform SDK

The [justtrack SDK](https://justtrack.io/) is a marketing SDK with full MMP (Mobile Measurement Partner) capabilities for your Kotlin Multiplatform app.

This library is a thin wrapper: all tracking work happens in the native justtrack Android and iOS SDKs, and the library exposes them through one Kotlin API in common code.

You can find the complete documentation at <https://docs.justtrack.io/sdk/overview/>.

## Requirements

| Property | Version |
|---|---|
| Kotlin | 2.2.21 |
| Targets | Android, `iosArm64`, `iosSimulatorArm64` |
| Android Min SDK | 21 |
| iOS Deployment Target | 12.0 |
| Xcode | 16.4 |

## Installation

In your `settings.gradle.kts`, add the justtrack Maven repository to `dependencyResolutionManagement`:

```kotlin
dependencyResolutionManagement {
    repositories {
        // ... your other repositories
        maven("https://sdk.justtrack.io/maven")
    }
}
```

Then, in the `build.gradle.kts` of your shared module, add the SDK to `commonMain` and export it in your iOS framework, so you can call it from Swift:

```kotlin
val justtrackSdk = "io.justtrack:justtrack-kotlin-multiplatform-sdk:1.0.0"

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            export(justtrackSdk)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(justtrackSdk)
        }
    }
}
```

If your shared module already has an iOS framework, as apps from the [Kotlin Multiplatform wizard](https://kmp.jetbrains.com) do, only add `export(justtrackSdk)` to it. If its `baseName` isn't `Shared`, import that name in Swift instead of `Shared`.

If the module has the `iosX64` target, remove it. The SDK doesn't support it, so Gradle can't resolve the SDK for it.

If the module also has targets the SDK doesn't support, such as desktop, add the SDK to a `mobileMain` source set for Android and iOS instead of `commonMain`, and call the SDK from there:

```kotlin
kotlin {
    applyDefaultHierarchyTemplate()

    sourceSets {
        val mobileMain = create("mobileMain") {
            dependsOn(commonMain.get())
            dependencies {
                api(justtrackSdk)
            }
        }
        androidMain.get().dependsOn(mobileMain)
        iosMain.get().dependsOn(mobileMain)
    }
}
```

### Set up your iOS app

The SDK already contains the justtrack iOS SDK. Don't add the justtrack iOS SDK or its adapters to your iOS app with CocoaPods, Carthage, or Swift Package Manager: a second copy of the iOS SDK breaks the SDK's App Tracking Transparency handling.

Apple requires a privacy manifest for the data the SDK collects. The SDK can't bring its own, so add the entries of the iOS SDK's [`PrivacyInfo.xcprivacy`](https://github.com/justtrackio/justtrack-ios-sdk/blob/v8.0.0/JustTrackSDK/JustTrackSDK/PrivacyInfo.xcprivacy) to the privacy manifest of your iOS app. If your app doesn't have one yet, copy that file into your iOS app.

## Getting Started

### Initialize the SDK

#### Android

Initialize the SDK in your `Application`:

```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        JustTrackSdk.initialize(JustTrackContext(this), "YOUR_ANDROID_API_TOKEN")
    }
}
```

If your app has no `Application` class yet, add this one and register it with the `android:name` attribute of the `<application>` element in your `AndroidManifest.xml`.

#### iOS

Initialize the SDK in your SwiftUI `App`. `Shared` is the framework of your shared module, and `JustTrackSdk.shared` is the Kotlin object `JustTrackSdk`:

```swift
import Shared
import SwiftUI

@main
struct MyApp: App {
    init() {
        do {
            try JustTrackSdk.shared.initialize(
                context: JustTrackContext(),
                apiToken: "YOUR_IOS_API_TOKEN",
                manualStart: false,
                loggingEnabled: false,
                serverUrl: nil,
                userId: nil
            )
        } catch {
            // apiToken is empty...
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for details on the project structure, prerequisites, quality checks, and contribution workflow.

## Support

If you have any problems or issues with the SDK, feel free to reach out directly via [support@justtrack.io](mailto:support@justtrack.io).

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
