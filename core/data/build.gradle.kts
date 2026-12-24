plugins {
    alias(libs.plugins.vehicledashboard.android.library)
    alias(libs.plugins.vehicledashboard.hilt)
}

android {
    namespace = "com.vehicledashboard.core.data"
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)

    implementation(projects.core.database)
    implementation(projects.core.network)

    testImplementation(libs.kotlinx.coroutines.test)
}
