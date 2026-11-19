package com.iago.pdffinder.exceptions

class PdfPageNotFoundException(index: Int): Exception("PDF page at index $index not found.")