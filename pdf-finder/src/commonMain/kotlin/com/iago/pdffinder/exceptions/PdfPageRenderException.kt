package com.iago.pdffinder.exceptions

class PdfPageRenderException(index: Int, reason: String): Exception("Could not render PDF page $index. Error: $reason.")