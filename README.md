<div align="center">

<img src="metadata/en-US/images/icon.png" width="160" height="160" alt="Centsation app icon">

# Centsation

Centsation is the easy-to-use savings tracker that helps you reach your financial goals! Whether you're saving for a vacation, a new gadget, or an emergency fund, Centsation makes it simple and straightforward.

</div>

## Features

* **Free and Open Source:** Enjoy complete transparency and community-driven development.
* **Private and Offline:** No account, no ads, no analytics. Your savings stay on your device: they are not uploaded to cloud backup, and leave only if you export them.
* **Modern Design:** Experience a beautiful and intuitive interface with Material 3 and dynamic color support.
* **Enhanced Accessibility:** Customize the UI contrast (low, medium, or high) for optimal readability.
* **Dark Mode:** Choose a light or dark theme, save battery with the battery-saver theme, or follow your system setting.
* **Multi-Currency Support:** Pick an app-wide currency, or give each saving its own. Amounts are not converted.
* **Archived Savings:** Keep your active savings organized by archiving completed or paused goals.
* **Data Management:** Easily export and import your data using JSON files. Importing a backup adds only what is missing, so importing the same file twice never creates duplicates.
* **Transaction History:** Review a detailed log of your savings activities. Tap an entry to correct or delete it, change its date, or add a note.
* **Optional Goals:** Leave the goal empty to just track a balance.
* **Negative Balances:** Withdraw more than you have, for example to track a credit account.
* **Optional Deadlines:** Set optional deadlines for your savings and get a reminder notification at 9:00 AM on the day, even after you restart your phone.
* **Flexible Sorting:** Organize your savings by name, current amount, goal amount, or deadline, in ascending or descending order.
* **Share Notes:** Send the notes of a saving to any app.
* **Screen Privacy:** Block screenshots and screen recordings of the app.
* **Date Formats:** Choose how deadlines are displayed.
* **Crash Reports:** If the app encounters an unexpected error, a dialog on the next launch lets you send the crash details by email or save them to a file.

Requires Android 7.0 (API 24) or newer.

## Screenshots

<div align="center">
    <div>
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_1.jpg" width="30%" alt="Savings list in the light theme" />
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_2.jpg" width="30%" alt="Savings list in the dark theme" />
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_3.jpg" width="30%" alt="Dialog for creating a deposit or withdrawal" />
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_4.jpg" width="30%" alt="Form for creating a new saving" />
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_5.jpg" width="30%" alt="Transaction history of a saving" />
    <img src="metadata/en-US/images/phoneScreenshots/screenshot_6.jpg" width="30%" alt="Archive of completed savings" />
    </div>
</div>

## Downloads

Centsation is available from [GitHub Releases](https://github.com/mowtiie/Centsation/releases) and on IzzyOnDroid.

[<img height=80 alt="Get it on IzzyOnDroid"
src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png"
/>](https://apt.izzysoft.de/fdroid/index/apk/com.eipna.centsation)

## Privacy and Permissions

Centsation has no internet permission and never sends your data anywhere. Android's cloud backup includes only your settings, never your savings; use Export to keep a copy of those. Crash reports are shared only if you choose to email or save them. The app asks for just two permissions:

* **Notifications:** to remind you when a deadline arrives.
* **Run at startup:** to restore your deadline reminders after your phone restarts.

## Building from Source

You need JDK 17 or newer (21 and 25 are verified) and the Android SDK with platform 36.

Debug builds and the tests need nothing else. A **signed release build** needs a `keystore.properties` file in the project root (it is listed in `.gitignore` and must never be committed); without it, release builds stop with a message that says what is missing. Create it with a keystore of your own:

```
keytool -genkeypair -v -keystore dev.jks -alias dev -keyalg RSA -keysize 4096 -validity 10000
```

```
storeFile=dev.jks
storePassword=<your keystore password>
keyAlias=dev
keyPassword=<your key password>
```

`storeFile` is resolved relative to the `app/` folder (or use an absolute path).

**Official releases only:** add `centsation.officialRelease=true` to `gradle.properties` in your Gradle user home (`~/.gradle/`, not the project's file). Release builds then fail unless the key matches the certificate under [Verification](#verification). Then:

```
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # run the unit tests
./gradlew lintDebug            # run Android Lint
```

Debug builds use the application ID suffix `.debug`, so they install next to the release version without sharing its data.

## Verification

APK releases on GitHub are signed using my key. They can
be verified using
[apksigner](https://developer.android.com/studio/command-line/apksigner.html#options-verify):

```
apksigner verify --print-certs --verbose Centsation-<version>.apk
```

The output should look like:

```
Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Verified using v3 scheme (APK Signature Scheme v3): false
Verified using v3.1 scheme (APK Signature Scheme v3.1): false
Verified using v3.2 scheme (APK Signature Scheme v3.2): false
Verified using v4 scheme (APK Signature Scheme v4): false
```

### From v1.4 up to future releases

```
CN=Vrixzandro Eliponga
O=OSSentials
OU=Hobbyist Developer
L=Lian
ST=Batangas
C=PH
Certificate fingerprints:
   MD5:  a8a82d68a60fe6ecf45eff4550b94d6f
   SHA1: af8be376426c6725fc3bdb287abeb268bf94b768
   SHA256: 561f3fec72e1f9878c2749d079f8b2175d02131c842955714e63365da5301baa
```

These fingerprints apply only to the official releases. An APK you build and sign yourself has a different certificate.

**Warning:** Please be aware that versions 1.3 and below of this application were released without digital signatures. For the best security and to ensure you are using a genuine version of the application, I strongly recommend updating to the latest version as soon as possible.

## Mapping Files

Each GitHub release from 1.7 onward includes a `mapping-<version>.txt` file alongside the APK. This file is needed to deobfuscate stack traces from crash reports — match the file to the version shown in the crash report header and use it with `retrace` from the Android SDK. Releases before 1.7 have no mapping file.

## License

This project is licensed under the GNU General Public License v3.0. See the
[LICENSE](LICENSE) file for details.
