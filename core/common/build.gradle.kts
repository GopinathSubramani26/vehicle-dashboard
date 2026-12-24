plugins {
    alias(libs.plugins.vehicledashboard.jvm.library)
    alias(libs.plugins.vehicledashboard.hilt)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
