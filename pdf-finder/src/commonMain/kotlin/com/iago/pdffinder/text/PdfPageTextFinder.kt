package com.iago.pdffinder.text

import com.iago.pdffinder.PdfPageFinder
import com.iago.pdffinder.text.reader.TextReader

class PdfPageTextFinder(private val reader: TextReader): PdfPageFinder<String>() {

    override val pageCount: Int
        get() = reader.pageCount

    init {
        addChild { reader }
    }

    override suspend fun find(): String = run("${reader.name}.read") { reader.read(page) }

    override fun close() {
        run("${reader.name}.close") { reader.close() }
    }
}