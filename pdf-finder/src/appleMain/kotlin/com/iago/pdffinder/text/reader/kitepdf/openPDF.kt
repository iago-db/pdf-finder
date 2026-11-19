package com.iago.pdffinder.text.reader.kitepdf

import io.github.yuroyami.kitepdf.PdfDocument
import io.github.yuroyami.kitepdf.openFile

actual fun openPDF(path: String, password: String): PdfDocument =
    PdfDocument.openFile(path, password.encodeToByteArray())