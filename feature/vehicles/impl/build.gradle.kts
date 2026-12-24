plugins {
    alias(libs.plugins.vehicledashboard.android.feature.impl)
}

android {
    namespace = "com.vehicledashboard.feature.vehicles.impl"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.feature.vehicledetails.api)
    implementation(projects.feature.vehicles.api)

    testImplementation(projects.core.testing)
}
