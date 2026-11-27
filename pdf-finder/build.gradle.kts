@file:OptIn(ExperimentalKotlinGradlePluginApi::class, KotlinNativeCacheApi::class)
import com.android.build.gradle.internal.tasks.ManagedDeviceInstrumentationTestTask
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeCacheApi
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest
import org.jetbrains.kotlin.konan.target.HostManager
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.moveTo
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.toJavaInstant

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

        listOf(iosArm64(), iosSimulatorArm64(), macosArm64()).forEach { target ->
            target.binaries.configureEach {
                linkerOpts("-ObjC", "-all_load")
            }

            target.binaries.framework {
                baseName = "PDFFinder"
                xcf.add(this)
            }
        }

        swiftPMDependencies {
            iosMinimumDeploymentTarget = "15.5"

            swiftPackage(
                url = url("https://github.com/d-date/google-mlkit-swiftpm"),
                version = from("9.0.2"),
                products = listOf(
                    product("MLKitBarcodeScanning", platforms = setOf(iOS()))
                ),
            )
        }
    }


    sourceSets {
        commonMain.dependencies {
            implementation(libs.app.profiler)
        }

        androidMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.kotlinx.coroutines.play.services)
            implementation(libs.pdfium)
            implementation(libs.mlkit.android)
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

        if (HostManager.hostIsMac) {
            iosMain.dependencies {
                implementation(libs.app.profiler)
            }
        }
    }

    compilerOptions {
        languageVersion.set(KotlinVersion.KOTLIN_2_1)
        apiVersion.set(KotlinVersion.KOTLIN_2_1)
    }
}

tasks {
    @OptIn(ExperimentalTime::class)
    val testResultsTarget: File by lazy {
        val instant = Clock.System.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss-SSS").withZone(ZoneId.systemDefault())
        val folder = formatter.format(instant.toJavaInstant())
        layout.projectDirectory.dir("src/commonTest/results/$folder").asFile
    }

    val appleSource by lazy {
        layout.buildDirectory.asFile.get().resolve("outputs/apple_test_results")
    }

    fun moveToTestResultsDir(file: File) {
        if (!file.exists()) return
        testResultsTarget.mkdirs()

        file.toPath().listDirectoryEntries().forEach {
            val path = testResultsTarget.toPath().resolve(it.fileName)
            it.moveTo(path, overwrite = true)
        }
    }

    configureEach {
        when {
            this is ManagedDeviceInstrumentationTestTask -> {
                outputs.upToDateWhen { false }
                val target = getAdditionalTestOutputDir().asFile
                doLast { moveToTestResultsDir(target.get()) }
            }

            this is KotlinNativeTest -> {
                outputs.upToDateWhen { false }

                val name = if (this is KotlinNativeSimulatorTest) {
                    "SIMCTL_CHILD_test_results_dir"
                } else {
                    "test_results_dir"
                }

                environment(name, appleSource.absolutePath)
                doFirst { appleSource.mkdirs() }
                doLast { moveToTestResultsDir(appleSource) }
            }

            name == "allTests" -> dependsOn("emulatorAndroidDeviceTest")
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