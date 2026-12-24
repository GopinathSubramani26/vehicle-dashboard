plugins {
    alias(libs.plugins.vehicledashboard.android.library)
    alias(libs.plugins.vehicledashboard.android.library.compose)
}

android {
    namespace = "com.vehicledashboard.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
}
