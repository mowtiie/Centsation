import java.security.KeyStore
import java.security.MessageDigest
import java.util.Properties

plugins {
    id("com.android.application")
    id("com.google.dagger.hilt.android")
}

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

val releaseSigningProblem: String? = when {
    !keystorePropertiesFile.exists() -> "keystore.properties was not found in the project root."
    missingSigningKeys.isNotEmpty() -> "keystore.properties is missing: ${missingSigningKeys.joinToString()}."
    signingStoreFile?.exists() != true -> "The file named by storeFile in keystore.properties does not exist."
    else -> null
}

val officialCertificateSha256 = "561f3fec72e1f9878c2749d079f8b2175d02131c842955714e63365da5301baa"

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
        versionCode = 11
        versionName = "1.8"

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

val requireReleaseSigning by tasks.registering {
    val problem = releaseSigningProblem
    val checkCertificate = providers.gradleProperty("centsation.officialRelease").orNull.toBoolean()
    val expected = officialCertificateSha256
    val storeFile = signingStoreFile
    val storePassword = keystoreProperties.getProperty("storePassword")
    val keyAlias = keystoreProperties.getProperty("keyAlias")
    doLast {
        if (problem != null) {
            throw GradleException("Cannot build a signed release. $problem See \"Building from Source\" in README.md.")
        }
        if (!checkCertificate) return@doLast

        val certificate = runCatching {
            KeyStore.getInstance(storeFile!!, storePassword!!.toCharArray()).getCertificate(keyAlias)!!.encoded
        }.getOrElse {
            throw GradleException("Cannot check the signing certificate: the keystore or key alias could not be read.")
        }
        val actual = MessageDigest.getInstance("SHA-256").digest(certificate)
            .joinToString("") { "%02x".format(it) }
        if (actual != expected) {
            throw GradleException("Wrong signing key for an official release. Certificate SHA-256 is $actual, expected $expected.")
        }
    }
}

tasks.matching { it.name == "packageRelease" || it.name == "packageReleaseBundle" }.configureEach {
    dependsOn(requireReleaseSigning)
}
