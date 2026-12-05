import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Versioning: OTA updates compare versionCode, so it must increase on every release.
// CI can override with -PversionCode=NN -PversionName=X.Y.Z (or LINKGUARD_VERSION_CODE env).
val linkGuardVersionCode: Int =
    (findProperty("versionCode") as String?)?.toIntOrNull()
        ?: System.getenv("LINKGUARD_VERSION_CODE")?.toIntOrNull()
        ?: 10001
val linkGuardVersionName: String =
    (findProperty("versionName") as String?)
        ?: System.getenv("LINKGUARD_VERSION_NAME")
        ?: "1.0.1"

// Optional local override for the OTA update feed (local.properties).
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val otaFeedUrl: String =
    (findProperty("LINKGUARD_OTA_FEED") as String?)
        ?: localProperties.getProperty("linkguard.otaFeedUrl")
        ?: "https://api.github.com/repos/f0uri/linkguard/releases/latest"
val otaRepo: String =
    (findProperty("LINKGUARD_OTA_REPO") as String?)
        ?: localProperties.getProperty("linkguard.otaRepo")
        ?: "f0uri/linkguard"

android {
    namespace = "com.f0uri.linkguard"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.f0uri.linkguard"
        minSdk = 26
        targetSdk = 35
        versionCode = linkGuardVersionCode
        versionName = linkGuardVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "OTA_FEED_URL", "\"$otaFeedUrl\"")
        buildConfigField("String", "OTA_REPO", "\"$otaRepo\"")
    }

    signingConfigs {
        // Release signing is optional: CI injects these via env vars / gradle properties.
        // Without them a debug-signed release APK is produced so OTA installs still work.
        create("linkguardRelease") {
            val storePath = System.getenv("LINKGUARD_KEYSTORE_PATH")
                ?: (findProperty("linkguard.keystorePath") as String?)
            if (!storePath.isNullOrBlank() && file(storePath).exists()) {
                storeFile = file(storePath)
                storePassword = System.getenv("LINKGUARD_KEYSTORE_PASSWORD")
                    ?: (findProperty("linkguard.keystorePassword") as String?)
                keyAlias = System.getenv("LINKGUARD_KEY_ALIAS")
                    ?: (findProperty("linkguard.keyAlias") as String?)
                    ?: "linkguard"
                keyPassword = System.getenv("LINKGUARD_KEY_PASSWORD")
                    ?: (findProperty("linkguard.keyPassword") as String?)
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val releaseSigning = signingConfigs.getByName("linkguardRelease")
            signingConfig = if (releaseSigning.storeFile != null) {
                releaseSigning
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
