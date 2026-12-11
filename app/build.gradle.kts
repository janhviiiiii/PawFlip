import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// PawFlip API address. Override per machine in local.properties (not committed):
//   pawflip.apiBaseUrl=http://192.168.1.5:8081/api/
// Default 10.0.2.2 is the host PC as seen from the Android emulator.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val apiBaseUrl: String = (localProperties.getProperty("pawflip.apiBaseUrl")
    ?: providers.gradleProperty("pawflip.apiBaseUrl").orNull
    ?: "http://192.168.0.102:8081/api/")
    .trim()
    .let { if (it.endsWith("/")) it else "$it/" }

android {
    namespace = "com.pawflip.memorymatch"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.pawflip.memorymatch"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            // Off: optimizing only kotlin/androidx renamed Kotlin classes that
            // OkHttp (outside the scope) subclasses -> IllegalAccessError at
            // runtime. The app also has no keep rules for its Gson models.
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.recyclerview)
    implementation(libs.gson)
    implementation(libs.lifecycle.process)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
}