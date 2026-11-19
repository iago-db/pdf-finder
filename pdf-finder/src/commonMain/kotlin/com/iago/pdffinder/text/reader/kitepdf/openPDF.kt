package com.iago.pdffinder.text.reader.kitepdf

import io.github.yuroyami.kitepdf.PdfDocument

expect fun openPDF(path: String, password: String): PdfDocument