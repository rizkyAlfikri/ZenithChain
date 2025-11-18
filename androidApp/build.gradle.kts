plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    // Add Crashlytics plugin (uncomment after adding to libs.versions.toml)
    // alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.alfikri.rizky.zenithchain.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.alfikri.rizky.zenithchain.android"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            // Enable code shrinking, obfuscation, and optimization
            isMinifyEnabled = true
            isShrinkResources = true

            // Use ProGuard rules
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // Signing config (configure this with your keystore)
            // signingConfig = signingConfigs.getByName("release")
        }

        getByName("debug") {
            // Optionally enable minification for debug builds to catch issues early
            isMinifyEnabled = false

            // Use same ProGuard rules for consistency
            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)

    // Firebase Crashlytics (uncomment after testing)
    // implementation("com.google.firebase:firebase-crashlytics-ktx")
    // implementation("com.google.firebase:firebase-analytics-ktx")

    // Image Loading
    implementation(libs.coil.compose)

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Icons
    implementation("androidx.compose.material:material-icons-extended:1.7.6")

    debugImplementation(libs.compose.ui.tooling)
}