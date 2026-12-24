plugins {
    alias(libs.plugins.vehicledashboard.jvm.library)
    alias(libs.plugins.vehicledashboard.hilt)
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)

    implementation(projects.core.network)

    testImplementation(libs.kotlinx.coroutines.test)
}
