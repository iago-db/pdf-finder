import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import org.jetbrains.kotlin.konan.target.HostManager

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

            managedDevices {
                localDevices {
                    @Suppress("UnstableApiUsage")
                    create("emulator") {
                        device = "Pixel 2"
                        apiLevel = 37
                        systemImageSource = "google"
                    }
                }
            }
        }
    }

    if (HostManager.hostIsMac) {
        val xcf = XCFramework()

        listOf(iosArm64(), macosArm64()).forEach { target ->
            target.binaries.framework {
                baseName = "PDFFinder"
                xcf.add(this)
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }

        androidMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.kotlinx.coroutines.play.services)
            implementation(libs.pdfium)
            implementation(libs.mlkit.android)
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
}

mavenPublishing {
    coordinates(group.toString(), "pdf-finder", version.toString())

    pom {
        name = "PDF Finder"
        description = "Kotlin Multiplatform library for PDF barcode detection."
    }
}