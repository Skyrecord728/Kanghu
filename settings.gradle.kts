pluginManagement {
    repositories {
        // 移除了 content 块以简化配置并提高兼容性
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // 用于支持 BaseRecyclerViewAdapterHelper 等 GitHub 库
        maven { url = uri("https://jitpack.io") }
    }
}

// 建议将项目名称与文件夹名称保持一致
rootProject.name = "KangHuAndroid2"
include(":app")
