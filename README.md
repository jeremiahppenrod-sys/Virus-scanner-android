# Android Security Scanner

Choose one file through Android's system picker and calculate its SHA-256 fingerprint. The app opens the chosen document as a stream and hashes its contents on a background thread. It requests no broad storage or network permissions. A cloud-backed file may require the provider to download it.

A fingerprint can help confirm that two files have the same contents when compared with a trusted reference digest. This app contains no malware signature database and gives no safety verdict.

## Build on GitHub

Commit the extracted files to the root of the repository, including `.github/workflows/build-apk.yml`. A push to `main` starts **Build APK**. You can also start it from the **Actions** tab. After a successful run, download **security-scanner-apk** from the run's artifacts and extract `app-debug.apk`.

## Build locally

With JDK 17, Gradle 8.9, Android SDK Platform 35, and Android SDK Build Tools 34.0.0 configured, run `gradle :app:assembleDebug`. The debug APK appears at `app/build/outputs/apk/debug/app-debug.apk`. The minimum supported Android version is Android 6.0 (API 23).

The workflow runs the dependency-free Java tests in `tests/` before building. The cases cover empty input, a known text digest, multiple chunks, and a simulated read failure.
