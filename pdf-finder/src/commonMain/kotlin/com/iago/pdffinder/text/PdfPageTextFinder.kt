package com.iago.pdffinder.text

import com.iago.pdffinder.PdfPageFinder
import com.iago.pdffinder.text.reader.TextReader

class PdfPageTextFinder(private val reader: TextReader): PdfPageFinder<String>() {

    override val pageCount: Int
        get() = reader.pageCount

    override suspend fun find(): String = reader.read(page)
    override fun close() = reader.close()
}