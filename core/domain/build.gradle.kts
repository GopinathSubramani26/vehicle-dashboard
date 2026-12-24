plugins {
    alias(libs.plugins.vehicledashboard.android.library)
}

android {
    namespace = "com.vehicledashboard.core.domain"
}

dependencies {
    api(projects.core.data)

    implementation(libs.javax.inject)

    testImplementation(projects.core.testing)
}
