# Contributing to the justtrack Kotlin Multiplatform SDK

Thank you for your interest in contributing to the justtrack SDK. This document provides guidelines and instructions for contributing to this project.

## Project Structure

- `sdk/` - The library. `src/commonMain/` has the public API, `src/androidMain/` and `src/iosMain/` connect it to the native SDKs
- `sdk/ios/` - Swift shim over the native iOS SDK and the script that builds both for the iOS targets
- `example/` - Example app: `shared/` has the screen in Compose Multiplatform, `androidApp/` and `iosApp/` show it
- `gradle/libs.versions.toml` - Versions of the native SDKs, the build tools and all dependencies

## Prerequisites

- JDK 17
- Android SDK
- Gradle (wrapper included in the project)

## Setup

1. Set the path of your Android SDK as `sdk.dir` in `local.properties`. Android Studio does this when you open the project.
2. Run the example app on a connected Android device or emulator:

   ```bash
   ./gradlew :example:androidApp:installDebug
   ```

The iOS targets only build at justtrack, because they need internal sources. On Linux, `./gradlew build` skips them. On a Mac, it fails, so use the commands below.

## Code Quality

Before submitting changes, make sure your code passes all quality checks:

### Linting

```bash
./gradlew ktlintCheck detekt
```

### Formatting

```bash
./gradlew ktlintFormat
```

### Running Tests

Unit tests:

```bash
./gradlew testAndroidHostTest
```

Device tests (requires a connected Android device or emulator):

```bash
./gradlew connectedAndroidDeviceTest
```

## How to Contribute

1. Fork the repository.
2. Create a feature branch from `main`:

   ```bash
   git checkout -b feature/your-feature-name
   ```

3. Make your changes.
4. Ensure all linting, formatting, and tests pass.
5. Commit your changes with a clear, descriptive commit message.
6. Push your branch and open a pull request.

## Reporting Issues

If you find a bug or have a feature request, please open an issue with:

- A clear and descriptive title
- Steps to reproduce the issue (for bugs)
- Expected vs actual behavior
- SDK version, Kotlin version, and platform (Android/iOS)

## License

By contributing to this project, you agree that your contributions will be licensed under the [MIT License](LICENSE).
