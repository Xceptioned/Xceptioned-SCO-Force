plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.xceptioned.scoforce"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.xceptioned.scoforce"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }
}

kotlin { jvmToolchain(17) }
