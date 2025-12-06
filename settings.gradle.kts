pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()  // 使用这个简写形式，Gradle会自动解析正确地址
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "KangHuAndroid"
include(":app")