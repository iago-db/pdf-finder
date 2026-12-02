package com.iago.pdffinder.text.reader

import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import platform.Foundation.NSData
import platform.PDFKit.PDFDocument

class PDFKitTextReader(private val data: NSData, password: String): TextReader() {
    val document = try {
        PDFDocument(data)
    } catch (e: Throwable) {
        throw InvalidPdfException(e)
    }

    override val pageCount: Int
        get() = document.pageCount.toInt()

    init {
        if (document.isLocked && !document.unlockWithPassword(password)) {
            throw IncorrectPasswordException()
        }
    }

    override fun read(index: Int): String {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)
        return document.pageAtIndex(index.toULong())?.string ?: ""
    }

    override fun close() {}
}