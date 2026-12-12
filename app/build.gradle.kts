plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sudra.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sudra.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 89
        versionName = "0.16.10"
    }

    signingConfigs {
        create("release") {
            val storeFileEnv = System.getenv("SUDRA_STORE_FILE")
            if (storeFileEnv != null) {
                storeFile = file(storeFileEnv)
                storeType = "PKCS12"
                storePassword = System.getenv("SUDRA_STORE_PASSWORD")
                keyAlias = System.getenv("SUDRA_KEY_ALIAS") ?: "sudra"
                keyPassword = System.getenv("SUDRA_STORE_PASSWORD")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (System.getenv("SUDRA_STORE_FILE") != null) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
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
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.05.00"))
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.core:core-ktx:1.13.1")
}
