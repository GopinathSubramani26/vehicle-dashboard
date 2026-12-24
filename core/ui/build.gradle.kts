plugins {
    alias(libs.plugins.vehicledashboard.android.library)
    alias(libs.plugins.vehicledashboard.android.library.compose)
}

android {
    namespace = "com.vehicledashboard.core.ui"
}

dependencies {
    api(projects.core.common)
    api(projects.core.designsystem)
    api(projects.core.model)

    implementation(libs.androidx.lifecycle.runtimeCompose)
}
