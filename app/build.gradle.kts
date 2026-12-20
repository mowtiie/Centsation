import java.util.Properties

plugins {
    id("com.android.application")
    id("com.google.dagger.hilt.android")
}

// Release signing comes from keystore.properties (git-ignored, never committed). Debug builds and
// tests work without it; building a release without valid credentials fails with a clear message.
val keystorePropertiesFile: File = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

val missingSigningKeys = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
    .filter { keystoreProperties.getProperty(it).isNullOrBlank() }
val signingStoreFile: File? = keystoreProperties.getProperty("storeFile")
    ?.takeIf { it.isNotBlank() }
    ?.let { file(it) }

// Describes what is wrong without ever including a value from the file.
val releaseSigningProblem: String? = when {
    !keystorePropertiesFile.exists() -> "keystore.properties was not found in the project root."
    missingSigningKeys.isNotEmpty() -> "keystore.properties is missing: ${missingSigningKeys.joinToString()}."
    signingStoreFile?.exists() != true -> "The file named by storeFile in keystore.properties does not exist."
    else -> null
}

android {
    namespace = "com.eipna.centsation"
    compileSdk = 36

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    defaultConfig {
        applicationId = "com.eipna.centsation"
        minSdk = 24
        targetSdk = 36
        versionCode = 10
        versionName = "1.7.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        manifestPlaceholders["appIcon"] = "@mipmap/ic_launcher"
        manifestPlaceholders["appRoundIcon"] = "@mipmap/ic_launcher_round"
    }
    signingConfigs {
        if (releaseSigningProblem == null) {
            create("release") {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storeFile = signingStoreFile
                storePassword = keystoreProperties.getProperty("storePassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            manifestPlaceholders["appIcon"] = "@mipmap/ic_launcher_debug"
            manifestPlaceholders["appRoundIcon"] = "@mipmap/ic_launcher_debug_round"
            isMinifyEnabled = false
            isShrinkResources = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }
    buildFeatures {
        viewBinding = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("androidx.preference:preference:1.2.1")
    implementation("androidx.activity:activity:1.13.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.11.1")
    implementation("androidx.lifecycle:lifecycle-livedata:2.11.1")
    implementation("com.google.dagger:hilt-android:2.61")
    annotationProcessor("com.google.dagger:hilt-compiler:2.61")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20261213")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}

// Without this, a release build with no signing config would quietly produce an unsigned APK.
val requireReleaseSigning by tasks.registering {
    val problem = releaseSigningProblem
    doLast {
        if (problem != null) {
            throw GradleException("Cannot build a signed release. $problem See \"Building from Source\" in README.md.")
        }
    }
}

tasks.matching { it.name == "packageRelease" || it.name == "packageReleaseBundle" }.configureEach {
    dependsOn(requireReleaseSigning)
}
