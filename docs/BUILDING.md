# Building Centsation

## Debug builds

You need JDK 17 or newer (21 and 25 are verified) and the Android SDK with platform 36. The app runs on Android 7.0 (API 24) and later.

```sh
./gradlew assembleDebug        # debug APK in app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # unit tests
./gradlew lintDebug            # Android Lint
```

Debug builds use the application ID suffix `.debug`, so they install next to the release version without sharing its data.

## Release builds

`./gradlew assembleRelease` shrinks the app with R8 and signs it. To sign it, create a key once:

```sh
keytool -genkeypair -v -keystore dev.jks -alias dev -keyalg RSA -keysize 4096 -validity 10000
```

and describe it in `keystore.properties` at the root of the project:

```properties
storeFile=dev.jks
storePassword=your-password
keyAlias=dev
keyPassword=your-password
```

`storeFile` is resolved relative to the `app/` folder; use forward slashes if it is a full path. Both files are ignored by git and must never be committed. Without them, release builds stop with a message that says what is missing. Keep a copy somewhere safe: an installed app can only be updated by a build signed with the same key.

**Official releases only:** add `centsation.officialRelease=true` to `gradle.properties` in your Gradle user home (`~/.gradle/`, not the project's file). Release builds then fail unless the key matches the certificate under [Verification](../README.md#verification).

## Crash reports

Each release from 1.7 onward includes a `mapping-<version>.txt` file next to the APK. To read a stack trace, pick the file that matches the version in the crash report header and use it with `retrace` from the Android SDK.
