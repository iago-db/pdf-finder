package com.iago.pdffinder.utils

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

actual fun saveToDevice(content: ByteArray, filename: String) {
    val dir = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: error("additionalTestOutputDir must be provided!")
    File(dir).resolve("Emulator-Android=$filename").writeBytes(content)
}