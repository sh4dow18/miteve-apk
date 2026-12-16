import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

// Firebase solo si existe google-services.json (se crea en la consola de Firebase).
// Sin ese archivo el build sigue verde y el crash reporting queda en Logcat.
val hasGoogleServices = rootProject.file("app/google-services.json").exists()
if (hasGoogleServices) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

android {
    namespace = "app.vercel.miteve.twa"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.vercel.miteve.twa"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storeFileProp = localProps.getProperty("store.file")
            if (!storeFileProp.isNullOrBlank()) {
                storeFile = rootProject.file(storeFileProp)
                storePassword = localProps.getProperty("store.password")
                keyAlias = localProps.getProperty("key.alias")
                keyPassword = localProps.getProperty("key.password")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (localProps.getProperty("store.file").isNullOrBlank()) {
                println("WARNING: release keys missing in local.properties, signing with debug key")
                signingConfigs.getByName("debug")
            } else {
                signingConfigs.getByName("release")
            }
        }
    }

    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            // Override local con api.host.dev / stream.host.dev en local.properties.
            // 10.0.2.2 solo existe dentro del emulador: en hardware real es
            // inalcanzable y ExoPlayer falla con 2001/2002, por eso el default
            // es el stream público de ddnsfree (igual que prod).
            buildConfigField("String", "API_HOST", "\"${(localProps.getProperty("api.host.dev") ?: "").ifBlank { "https://dev-api.miteve.vercel.app" }}\"")
            buildConfigField("String", "STREAM_HOST", "\"${(localProps.getProperty("stream.host.dev") ?: "").ifBlank { "https://miteve.ddnsfree.com/stream" }}\"")
            buildConfigField("String", "TMDB_API_KEY", "\"${localProps.getProperty("tmdb.api.key").orEmpty()}\"")
        }
        create("prod") {
            dimension = "env"
            // ddnsfree: el nginx recorta un /new-api al proxear, por eso API_HOST incluye /new-api.
            // Si se corrige el proxy_pass del servidor, quitar el sufijo /new-api de API_HOST.
            buildConfigField("String", "API_HOST", "\"https://miteve.ddnsfree.com/new-api\"")
            buildConfigField("String", "STREAM_HOST", "\"https://miteve.ddnsfree.com/stream\"")
            buildConfigField("String", "TMDB_API_KEY", "\"${localProps.getProperty("tmdb.api.key").orEmpty()}\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    implementation(libs.tv.foundation)
    implementation(libs.tv.material)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.ui)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.datastore.preferences)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.hilt.android)
    implementation(libs.coil.compose)
    implementation(libs.coroutines.core)
    implementation(libs.coroutines.android)
    implementation(libs.workmanager.ktx)
    ksp(libs.room.compiler)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.work.compiler)

    if (hasGoogleServices) {
        implementation(platform(libs.firebase.bom))
        implementation(libs.firebase.crashlytics)
        implementation(libs.firebase.analytics)
    }

    testImplementation(libs.junit)
    testImplementation(libs.turbine)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.room.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.test.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.test.ext.junit)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
