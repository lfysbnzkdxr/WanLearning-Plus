plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.wanlearning.plus.core.testing"
    compileSdk = 34

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":core:common"))
    api(project(":core:model"))
    api(project(":core:network"))
    implementation(project(":core:database"))

    api(libs.junit)
    api(libs.mockk)
    api(libs.turbine)
    api(libs.coroutines.test)
    api(libs.room.testing)
}
