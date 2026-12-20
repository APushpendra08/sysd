plugins {
    alias(libs.plugins.android.library)
    "maven-publish"
}

android {
    namespace = "com.ap.sysd.hello.networklib"
    compileSdk = 37
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}