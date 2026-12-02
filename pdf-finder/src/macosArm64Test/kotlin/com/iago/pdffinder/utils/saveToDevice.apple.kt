package com.iago.pdffinder.utils

import com.iago.pdffinder.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSProcessInfo
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
actual fun saveToDevice(content: ByteArray, filename: String) {
    val path = NSProcessInfo.processInfo.environment["test_results_dir"] as? String ?: error("test_results_dir must be provided!")
    content.toNSData().writeToFile("$path/macOS-$filename", true)
}