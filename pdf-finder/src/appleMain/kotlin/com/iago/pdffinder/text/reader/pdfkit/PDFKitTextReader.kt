package com.iago.pdffinder.text.reader.pdfkit

import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.text.reader.TextReader
import platform.Foundation.NSData
import platform.PDFKit.PDFDocument

class PDFKitTextReader(private val data: NSData, password: String): TextReader() {
    val document = allocate {
        try {
            PDFDocument(data)
        } catch (e: Throwable) {
            throw InvalidPdfException(e)
        }
    }

    override val pageCount: Int
        get() = document.pageCount.toInt()

    init {
        name = "PDFKitTextReader"

        if (document.isLocked && !document.unlockWithPassword(password)) {
            throw IncorrectPasswordException()
        }
    }

    override fun read(index: Int): String = run("$name.read") {
        document.pageAtIndex(index.toULong())?.string ?: ""
    }

    override fun close() {}
}