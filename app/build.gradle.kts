plugins {
    alias(libs.plugins.android.application)
}

android {namespace = "com.example.kanghuandroid"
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
        // 对于Java项目，通常使用1.8或更高版本。11也可以。
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        // 确保ViewBinding已正确开启
        viewBinding = true
    }
}

dependencies {
    // 核心依赖 (通过版本目录 libs)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.gson)
    implementation(libs.recyclerview) // 使用版本目录中的recyclerview

    // 第三方库
    implementation("com.github.bumptech.glide:glide:5.0.5")
    implementation("com.github.CymChad:BaseRecyclerViewAdapterHelper:3.0.11")
    implementation("io.coil-kt:coil:2.6.0") // 图片加载库
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation(libs.camera.camera2.pipe)
    // 测试依赖
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // --- 已删除的重复依赖 ---
    // implementation("androidx.recyclerview:recyclerview:1.3.2") // 已通过 libs.recyclerview 引入，故删除此行
}
