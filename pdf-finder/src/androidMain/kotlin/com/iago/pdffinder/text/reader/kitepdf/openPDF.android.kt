package com.iago.pdffinder.text.reader.kitepdf

import io.github.yuroyami.kitepdf.PdfDocument
import java.io.File

actual fun openPDF(path: String, password: String): PdfDocument {
    val file = File(path)
    return PdfDocument.open(file.readBytes(), password)
}