package com.iago.pdffinder.text.reader

import android.content.Context
import android.graphics.RectF
import android.os.ParcelFileDescriptor
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.shockwave.pdfium.PdfDocument
import com.shockwave.pdfium.PdfPasswordException
import com.shockwave.pdfium.PdfiumCore
import java.io.File
import java.io.IOException

class PdfiumTextReader(file: File, password: String, context: Context): TextReader() {
    private val descriptor: ParcelFileDescriptor = allocate {  ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) }
    private val core = allocate { PdfiumCore(context) }

    val document: PdfDocument = run("PdfiumCore.newDocument") {
        try {
            core.newDocument(descriptor, password)
        } catch (e: PdfPasswordException) {
            throw IncorrectPasswordException(e)
        } catch (e: IOException) {
            throw InvalidPdfException(e)
        }
    }

    override val pageCount: Int
        get() = core.getPageCount(document)

    init {
        name = "PdfiumTextReader"
    }

    override fun read(index: Int): String = run("$name.read") {
        try {
            core.openTextPage(document, index)
            val length = core.textPageCountChars(document, index)
            if (length <= 0) return@run ""
            val count = core.textPageCountRects(document, index, 0, length)
            if (count <= 0) return@run ""

            val rects = (0 until count).map { core.textPageGetRect(document, index, it) }

            val first = rects.first()
            val topFirst = first.top >= first.bottom
            val left = rects.minOf { it.left }
            val right = rects.maxOf { it.right }
            val top = rects.maxOf { maxOf(it.top, it.bottom) }
            val bottom = rects.minOf { minOf(it.top, it.bottom) }
            val rect = if (topFirst) RectF(left, top, right, bottom) else RectF(left, top, right, bottom)

            core.textPageGetBoundedText(document, index, rect, length + 1).orEmpty()
        } finally {
            core.closeTextPage(document, index)
        }
    }

    override fun close() {
        run("PdfiumCore.closeDocument") { core.closeDocument(document) }
        run("ParcelFileDescriptor.close") { descriptor.close() }
    }
}