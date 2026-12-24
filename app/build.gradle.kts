plugins {
    alias(libs.plugins.vehicledashboard.android.application)
    alias(libs.plugins.vehicledashboard.android.application.compose)
    alias(libs.plugins.vehicledashboard.hilt)
}

android {
    namespace = "com.vehicledashboard"

    defaultConfig {
        applicationId = "com.vehicledashboard"
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Lets anyone who clones the project run the release build.
            signingConfig = signingConfigs.named("debug").get()
        }
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)
    implementation(projects.feature.vehicledetails.impl)
    implementation(projects.feature.vehicles.api)
    implementation(projects.feature.vehicles.impl)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewModel.navigation3)
    implementation(libs.androidx.navigation3.ui)
}
