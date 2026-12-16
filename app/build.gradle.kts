plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
//    alias(libs.plugins.devtools.ksp)
//    alias(libs.plugins.com.google.dagger)
    alias(libs.plugins.kotlinx.serialization)
    id("kotlin-parcelize")
}

android {
    namespace = "com.pmdm.recetas"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.pmdm.recetas"
        minSdk = 28
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.pmdm.ies.balmis.components)
    implementation(libs.pmdm.ies.balmis.utilities)
    implementation(libs.androidx.compose.material.icons.extended)

//    implementation(libs.dagger.hilt.android)
//    implementation(libs.androidx.hilt.navigation.compose)
//    ksp(libs.dagger.hilt.android.compiler)
//    kspAndroidTest(libs.dagger.hilt.android.compiler)
//
//    implementation(libs.compose.navigation)
//    implementation(libs.kotlinx.serializarion.json)
//
//    implementation(libs.androidx.room.ktx)
//    ksp(libs.androidx.room.compiler)

//    implementation(libs.com.squareup.retrofit2.converter.gson)
//    implementation(libs.com.squareup.retrofit2.retrofit)
//    implementation(platform(libs.com.squareup.okhttp3.okhttp.bom))
//    implementation(libs.com.squareup.okhttp3.okhttp)
//    implementation(libs.com.squareup.okhttp3.logging.interceptor)

    implementation(libs.kotlinx.datetime)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // La BOM de Compose no se aplica a la configuración androidTest: se añade aquí para
    // resolver androidx-ui-test-junit4 (sin versión propia en libs.versions.toml).
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

}