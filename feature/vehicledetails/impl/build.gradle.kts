plugins {
    alias(libs.plugins.vehicledashboard.android.feature.impl)
}

android {
    namespace = "com.vehicledashboard.feature.vehicledetails.impl"
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.feature.vehicledetails.api)

    testImplementation(projects.core.testing)
}
