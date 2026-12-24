plugins {
    alias(libs.plugins.vehicledashboard.jvm.library)
}

dependencies {
    api(projects.core.data)

    implementation(libs.javax.inject)

    testImplementation(projects.core.testing)
}
