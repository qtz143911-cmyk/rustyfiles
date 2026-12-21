# rf-android — Android JNI Bridge for `rf-core`

This crate wraps the platform-independent `rf-core` crate into a `cdylib` (`librf_android.so`) for Android apps.

## Build Instructions (on a machine with Rust + Android NDK)

1. Install Android targets and `cargo-ndk`:
   ```bash
   rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
   cargo install cargo-ndk
   ```

2. Build `.so` libraries directly into your Android app's `jniLibs/`:
   ```bash
   cargo ndk -t arm64-v8a -t armeabi-v7a -t x86_64 \
     -o app/src/main/jniLibs \
     build --release --manifest-path crates/rf-android/Cargo.toml
   ```

3. Copy `kotlin/RustyCore.kt` into `app/src/main/java/com/rustyfiles/core/RustyCore.kt`.

4. Add storage permission in `AndroidManifest.xml` (for full file-manager access):
   ```xml
   <uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />
   ```
