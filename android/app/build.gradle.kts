import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.rafiq.quran"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rafiq.quran"
        minSdk = 26
        targetSdk = 35
        versionCode = 270
        versionName = "2.7.0"

        val githubRepo = (System.getenv("GITHUB_REPOSITORY") ?: "")
            .trim()
            .ifEmpty { "mamdouh78/APP-QURAN" }
        buildConfigField("String", "GITHUB_REPOSITORY", "\"$githubRepo\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resourceConfigurations += listOf("ar", "en")
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    flavorDimensions += "channel"
    productFlavors {
        create("prod") {
            dimension = "channel"
            buildConfigField("boolean", "IS_BETA", "false")
        }
        create("beta") {
            dimension = "channel"
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
            buildConfigField("boolean", "IS_BETA", "true")
        }
    }

    signingConfigs {
        val keystorePropsFile = rootProject.file("keystore.properties")
        val props = Properties()
        if (keystorePropsFile.exists()) {
            FileInputStream(keystorePropsFile).use { props.load(it) }
        }
        val resolvedPath: String? = System.getenv("RELEASE_KEYSTORE_PATH")
            ?.takeIf { it.isNotBlank() }
            ?: props.getProperty("storeFile")?.takeIf { it.isNotBlank() }
        val resolvedStoreFile = resolvedPath?.let { rootProject.file(it) }
        val resolvedStoreType: String? = System.getenv("RELEASE_STORE_TYPE")
            ?.takeIf { it.isNotBlank() }
            ?: props.getProperty("storeType")?.takeIf { it.isNotBlank() }
            ?: if (
                resolvedStoreFile != null &&
                (resolvedStoreFile.name.endsWith(".p12", ignoreCase = true) ||
                    resolvedStoreFile.name.endsWith(".pfx", ignoreCase = true))
            ) {
                "PKCS12"
            } else {
                null
            }
        val resolvedStorePassword: String? = System.getenv("RELEASE_STORE_PASSWORD")
            ?.takeIf { it.isNotBlank() }
            ?: props.getProperty("storePassword")?.takeIf { it.isNotBlank() }
        val resolvedKeyAlias: String? = System.getenv("RELEASE_KEY_ALIAS")
            ?.takeIf { it.isNotBlank() }
            ?: props.getProperty("keyAlias")?.takeIf { it.isNotBlank() }
        val resolvedKeyPassword: String? = System.getenv("RELEASE_KEY_PASSWORD")
            ?.takeIf { it.isNotBlank() }
            ?: props.getProperty("keyPassword")?.takeIf { it.isNotBlank() }

        create("release") {
            if (resolvedStoreFile != null && resolvedStoreFile.exists()) {
                storeFile = resolvedStoreFile
                if (resolvedStoreType != null) {
                    storeType = resolvedStoreType
                }
                if (resolvedStorePassword != null) {
                    storePassword = resolvedStorePassword
                }
                if (resolvedKeyAlias != null) {
                    keyAlias = resolvedKeyAlias
                }
                if (resolvedKeyPassword != null) {
                    keyPassword = resolvedKeyPassword
                }
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "DebugProbesKt.bin",
                "kotlin-tooling-metadata.json"
            )
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
