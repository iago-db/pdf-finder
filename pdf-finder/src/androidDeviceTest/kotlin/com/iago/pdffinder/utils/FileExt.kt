package com.iago.pdffinder.utils

import java.io.File
import kotlin.io.path.createTempFile
import kotlin.io.path.writeBytes

fun ByteArray.toFile(): File {
    val path = createTempFile().apply { writeBytes(this@toFile) }
    return File(path.toString())
}