# Manto Android app

This is a native Android app written in Java. It does not use a WebView.

## Add to the MANTO repository

Copy the `mobile/` directory and `.github/workflows/android-apk.yml` into the root of your existing repository, keeping the directory structure.

## Build automatically on GitHub

1. Push the files to the `main` branch.
2. Open the repository's Actions tab.
3. Select Build Manto Android APK.
4. Wait for the build to finish.
5. Open the successful run and download Manto-Android-APK under Artifacts.

To publish a GitHub Release with the APK attached, create and push a version tag such as `v1.0.0`.

## Build locally

Requires JDK 17, Android SDK platform 35, and Gradle 8.9:

    gradle -p mobile :app:assembleDebug

APK output:

    mobile/app/build/outputs/apk/debug/app-debug.apk

## Current assistant capabilities

- Native chat interface
- Basic school-level explanations
- Arithmetic with parentheses and operator precedence
- Notes saved locally on the device
- No account or API key required

This first Android version is still a small offline educational assistant, not a large language model. It deliberately says when it does not know something rather than inventing an answer. A genuinely more capable AI requires connecting a model through a secure backend; never put a private API key directly in the APK.
