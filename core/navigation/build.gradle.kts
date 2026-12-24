plugins {
    alias(libs.plugins.vehicledashboard.android.library)
}

android {
    namespace = "com.vehicledashboard.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
}
