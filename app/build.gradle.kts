import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties()
if (keystorePropsFile.exists()) {
    keystoreProps.load(FileInputStream(keystorePropsFile))
}

android {
    namespace = "com.ahmed.coursaty"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ahmed.coursaty"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    // Checklist §هـ (FreeLLMAPI incident): the release signing config is only
    // CREATED and ASSIGNED when keystore.properties exists. An assigned-but-empty
    // signing config makes AGP fail at :app:packageRelease; no file = unsigned APK.
    if (keystorePropsFile.exists()) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Deliberately minimal (checklist §أ): framework Android APIs + Kotlin stdlib
    // only. No AndroidX, no Material, no network libraries — persistence is
    // SharedPreferences + org.json (framework), UI is hand-built Views with
    // glass drawables, so the whole surface is auditable and unit-testable.
    // junit 4.13.2 verified present in the local Gradle cache before adoption.
    testImplementation("junit:junit:4.13.2")
    // Real org.json for local unit tests only (the android.jar stub throws);
    // on-device the framework org.json is used. Test scope only, not shipped.
    testImplementation("org.json:json:20230618")
}
