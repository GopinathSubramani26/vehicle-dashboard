plugins {
    alias(libs.plugins.vehicledashboard.android.library)
}

android {
    namespace = "com.vehicledashboard.core.testing"
}

dependencies {
    api(projects.core.data)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
