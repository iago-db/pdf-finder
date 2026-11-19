@file:OptIn(ExperimentalKotlinGradlePluginApi::class)
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.kotlinx.resources)
}

group = "com.iago"
version = "1.0.0"

kotlin {
    android {
        namespace = "com.iago.pdffinder"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        withDeviceTestBuilder { sourceSetTreeName = "test" }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    listOf(iosSimulatorArm64(), iosArm64(), macosArm64()).forEach { target ->
        target.binaries.configureEach {
            linkerOpts("-ObjC", "-all_load")
        }
    }

    swiftPMDependencies {
        swiftPackage(
            url = url("https://github.com/d-date/google-mlkit-swiftpm"),
            version = from("9.0.2"),
            products = listOf(
                product("MLKitBarcodeScanning", platforms = setOf(iOS()))
            ),
        )
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kitepdf)
            implementation(libs.app.profiler)
        }

        androidMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.kotlinx.coroutines.play.services)
            implementation(libs.pdfium)
            implementation(libs.mlkit.android)
            implementation(libs.app.profiler)
        }

        iosMain.dependencies {
            implementation(libs.app.profiler)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.resources)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
        }
    }

    compilerOptions {
        languageVersion.set(KotlinVersion.KOTLIN_2_1)
        apiVersion.set(KotlinVersion.KOTLIN_2_1)
    }
}


mavenPublishing {
    coordinates(group.toString(), "pdf-finder", version.toString())

    pom {
        name = "PDFFinder"
        description = "A library."
        inceptionYear = "2024"
        url = "https://github.com/kotlin/multiplatform-library-template/"
        licenses {
            license {
                name = "XXX"
                url = "YYY"
                distribution = "ZZZ"
            }
        }
        developers {
            developer {
                id = "XXX"
                name = "YYY"
                url = "ZZZ"
            }
        }
        scm {
            url = "XXX"
            connection = "YYY"
            developerConnection = "ZZZ"
        }
    }
}