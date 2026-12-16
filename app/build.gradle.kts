plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}



android {
    namespace = "com.example.skytrack"
    compileSdk = 37


    defaultConfig {
        applicationId = "com.example.skytrack"
        minSdk = 37
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "OPENSKY_CLIENT_ID",
            "\"${providers.gradleProperty("OPENSKY_CLIENT_ID").orElse("").get()}\""
        )

        buildConfigField(
            "String",
            "OPENSKY_CLIENT_SECRET",
            "\"${providers.gradleProperty("OPENSKY_CLIENT_SECRET").orElse("").get()}\""
        )

        buildConfigField(
            "String",
            "AVIATIONSTACK_ACCESS_KEY",
            "\"${providers.gradleProperty("AVIATIONSTACK_ACCESS_KEY").orElse("").get()}\""
        )

        buildConfigField(
            "String",
            "AIRLABS_API_KEY",
            "\"${providers.gradleProperty("AIRLABS_API_KEY").orElse("").get()}\""
        )
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true

    }
}
kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.navigation.compose)
    // Retrofit
        implementation(libs.retrofit)
        implementation(libs.retrofit.gson)

    // Lifecycle Compose
        implementation(libs.androidx.lifecycle.viewmodel.compose)
        implementation(libs.androidx.lifecycle.runtime.compose)

    implementation("org.maplibre.gl:android-sdk:13.6.1")
    // Room database
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.coil.compose)
}