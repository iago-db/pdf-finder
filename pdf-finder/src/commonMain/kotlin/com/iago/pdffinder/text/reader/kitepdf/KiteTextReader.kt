package com.iago.pdffinder.text.reader.kitepdf

import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import com.iago.pdffinder.text.reader.TextReader
import io.github.yuroyami.kitepdf.PdfDocument
import io.github.yuroyami.kitepdf.core.KiteWrongPasswordException
import io.github.yuroyami.kitepdf.core.PdfFormatException

class KiteTextReader: TextReader {
    private val document: PdfDocument

    override val pageCount: Int
        get() = document.pageCount

    constructor(path: String, password: String) {
        try {
            document = run("openPDF") { openPDF(path, password) }
        } catch(e: KiteWrongPasswordException) {
            throw IncorrectPasswordException(e)
        } catch (e: PdfFormatException) {
            throw InvalidPdfException(e)
        }
    }

    constructor(bytes: ByteArray, password: String) {
        try {
            document = run("PdfDocument.open") { PdfDocument.open(bytes, password) }
        } catch(e: KiteWrongPasswordException) {
            throw IncorrectPasswordException(e)
        } catch (e: PdfFormatException) {
            throw InvalidPdfException(e)
        }
    }

    override fun read(index: Int): String {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)
        return run("PdfPage.extractText") { document.pages[index].extractText() }
    }

    override fun close() {}
}