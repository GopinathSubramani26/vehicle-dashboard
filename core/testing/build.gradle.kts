plugins {
    alias(libs.plugins.vehicledashboard.jvm.library)
}

dependencies {
    api(projects.core.data)
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
