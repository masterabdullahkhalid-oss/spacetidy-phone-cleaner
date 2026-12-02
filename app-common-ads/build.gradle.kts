plugins {
    id("com.android.library")
    id("projectConfig")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "${projectConfig.packageName}.common.ads"

    setupLibraryDefaults(projectConfig)

    setupModuleBuildTypes()

    buildFeatures {
        compose = true
    }

    setupCompileOptions()

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
        tasks.withType<Test> {
            useJUnitPlatform()
            setupTests()
            systemProperty("ads.repositoryRoot", rootProject.projectDir.absolutePath)
        }
    }
}

setupKotlinOptions(compose = true)

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:${Versions.Desugar.core}")
    addCoroutines()
    addCompose()

    addTesting()
    testImplementation(project(":app-common-test"))
}
