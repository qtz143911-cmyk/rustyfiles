# RustyFiles Android UI Starter (Jetpack Compose)

This starter connects directly to the `librf_android.so` native library built from `crates/rf-android`.

## Setup in Android Studio
1. Create or open an Empty Activity (Compose, Material 3) project.
2. Copy the downloaded `jniLibs/` folder from GitHub Actions (`rustyfiles-android-jniLibs`) into `app/src/main/jniLibs/`.
3. Copy `AndroidManifest.xml`, `RustyCore.kt`, and `MainActivity.kt` from this folder into your app module.
4. Build & run on an Android device (grant "All files access" for `MANAGE_EXTERNAL_STORAGE`).
