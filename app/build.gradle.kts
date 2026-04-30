plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.personalfinancetracker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.personalfinancetracker"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.gridlayout)
    implementation(libs.androidx.biometric)
    
    // Lifecycle
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.livedata)
    
    // Room
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // RecyclerView explicit dependency (Added to fix resolution issues)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // Retrofit for API
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    
    // Google Auth
    implementation(libs.google.auth)
    
    // Glide for Image Loading
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)
    
    // uCrop for image cropping
    implementation(libs.ucrop)
    
    // PDF Export
    implementation(libs.itext.core)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
