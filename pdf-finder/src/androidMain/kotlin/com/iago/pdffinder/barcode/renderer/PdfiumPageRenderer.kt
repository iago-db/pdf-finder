package com.iago.pdffinder.barcode.renderer

import android.content.Context
import android.graphics.Bitmap
import com.iago.pdffinder.barcode.image.renderer.PdfBackground
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import com.shockwave.pdfium.PdfDocument
import com.shockwave.pdfium.PdfPasswordException
import com.shockwave.pdfium.PdfiumCore
import java.io.File
import java.io.IOException

class PdfiumPageRenderer(file: File, password: String, context: Context): AndroidPageRenderer(file) {
    private val core = PdfiumCore(context)
    val document: PdfDocument = try {
        core.newDocument(descriptor, password)
    } catch (e: PdfPasswordException) {
        throw IncorrectPasswordException(e)
    } catch (e: IOException) {
        throw InvalidPdfException(e)
    }

    override val pageCount: Int
        get() = core.getPageCount(document)

    override fun render(index: Int, scaler: Scaler, background: PdfBackground): Bitmap = synchronized {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)
        core.openPage(document, index)

        val (width, height) = run {
            val size = core.getPageSize(document, index)
            val scaled = scaler.scale(size.width.toDouble(), size.height.toDouble())
            scaled.width.toInt() to scaled.height.toInt()
        }

        bitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            eraseColor(background.toColor())
            core.renderPageBitmap(document, this, index, 0, 0, width, height)
        }
    }

    override fun close() {
        core.closeDocument(document)
        descriptor.close()
        super.close()
    }
}