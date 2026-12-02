plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "store.schoolm.ohanyan"
    compileSdk = 37

    defaultConfig {
        applicationId = "store.schoolm.ohanyan.parent"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.2"

        // Base URL of the school portal API. The {lang} segment is baked in here.
        // Change the host to point the app at a different school instance.
        buildConfigField("String", "API_BASE_URL", "\"https://ohanyan.schoolm.store/api/am/\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Signed with the debug key so the release build installs directly on a phone.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
}
