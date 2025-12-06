plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.kanghuandroid"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.kanghuandroid"
        minSdk = 24
        targetSdk = 36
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
    buildFeatures {
        viewBinding; true
    }
}

dependencies {
    implementation("com.github.CymChad:BaseRecyclerViewAdapterHelper:3.0.11")
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // 图片加载库，如Glide或Coil，用于加载网络图片
    implementation ("io.coil-kt:coil:2.6.0")
    // 或者 implementation 'com.github.bumptech.glide:glide:4.16.0'

    // 用于简化RecyclerView列表创建的Adapter库（非必须，但强烈推荐）

    // 可折叠工具栏布局
    implementation ("androidx.appcompat:appcompat:1.6.1")
    implementation ("com.google.android.material:material:1.11.0")
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation ("androidx.recyclerview:recyclerview:1.3.2")
}