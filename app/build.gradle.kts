import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.tablas"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tablas.multiplicar"
        minSdk = 26
        targetSdk = 35
        versionCode = 11
        versionName = "2.4.1"
    }

    // Llave persistente en el repo: las actualizaciones se instalan encima
    // conservando las estrellitas del niño.
    signingConfigs {
        create("tablas") {
            storeFile = file("tablas.keystore")
            storePassword = "tablas123"
            keyAlias = "tablas"
            keyPassword = "tablas123"
        }
    }

    buildTypes {
        release {
            // Release optimizada desde el inicio: el APK debug de Compose
            // es notoriamente lento (lección de MAREA).
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("tablas")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            signingConfig = signingConfigs.getByName("tablas")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")
}
