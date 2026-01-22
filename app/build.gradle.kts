/**
 * build.gradle.kts (App Module)
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - API Key Security + Network Dependencies
 *
 * Beschreibung: App-Level Build-Konfiguration fuer PromptNote
 * Enthaelt alle Dependencies fuer MVVM + Room + Navigation + DataStore + OpenAI
 */

import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// =============================================================================
// MARK: - Load local.properties for API Keys
// =============================================================================

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}

android {
    namespace = "de.codequadrat.promptnote"
    compileSdk = 35

    defaultConfig {
        applicationId = "de.codequadrat.promptnote"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // =====================================================================
        // MARK: - BuildConfig Fields for API Keys
        // =====================================================================
        
        // OpenAI API Key (aus local.properties)
        buildConfigField(
            "String",
            "OPENAI_API_KEY",
            "\"${localProperties.getProperty("OPENAI_API_KEY", "")}\""
        )
        
        // OpenAI Model
        buildConfigField(
            "String",
            "OPENAI_MODEL",
            "\"${localProperties.getProperty("OPENAI_MODEL", "gpt-4o")}\""
        )
        
        // OpenAI Base URL
        buildConfigField(
            "String",
            "OPENAI_BASE_URL",
            "\"${localProperties.getProperty("OPENAI_BASE_URL", "https://api.openai.com/v1")}\""
        )
    }

    buildTypes {
        debug {
            // Debug-spezifische Konfiguration
            buildConfigField("Boolean", "DEBUG_MODE", "true")
        }
        
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("Boolean", "DEBUG_MODE", "false")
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
        buildConfig = true  // BuildConfig generieren aktivieren
    }
}

dependencies {
    // =========================================================================
    // MARK: - Core Android
    // =========================================================================
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // =========================================================================
    // MARK: - Compose
    // =========================================================================
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation("androidx.compose.material:material-icons-extended")

    // =========================================================================
    // MARK: - Navigation
    // =========================================================================
    implementation(libs.androidx.navigation.compose)

    // =========================================================================
    // MARK: - Room Database
    // =========================================================================
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.compose.material3)
    ksp(libs.androidx.room.compiler)

    // =========================================================================
    // MARK: - DataStore
    // =========================================================================
    implementation(libs.androidx.datastore.preferences)

    // =========================================================================
    // MARK: - WorkManager (fuer Reminder + AI Background Jobs)
    // =========================================================================
    implementation(libs.androidx.work.runtime.ktx)

    // =========================================================================
    // MARK: - Coroutines
    // =========================================================================
    implementation(libs.kotlinx.coroutines.android)
    // Play Services Coroutines (fuer ML Kit await())
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    
    // =========================================================================
    // MARK: - Network (OpenAI API)
    // =========================================================================
    
    // Retrofit fuer HTTP Requests
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    
    // OkHttp fuer Logging und Interceptors
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Gson fuer JSON Serialization
    implementation("com.google.code.gson:gson:2.10.1")
    
    // =========================================================================
    // MARK: - ML Kit (PII Detection)
    // =========================================================================
    
    // Entity Extraction fuer PII Detection
    implementation("com.google.mlkit:entity-extraction:16.0.0-beta5")
    
    // =========================================================================
    // MARK: - Testing
    // =========================================================================
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    
    // =========================================================================
    // MARK: - Debug
    // =========================================================================
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
