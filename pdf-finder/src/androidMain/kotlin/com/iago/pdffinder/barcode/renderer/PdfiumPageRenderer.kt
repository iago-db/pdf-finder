package com.iago.pdffinder.barcode.renderer

import android.content.Context
import android.graphics.Bitmap
import com.iago.pdffinder.barcode.image.renderer.PdfBackground
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import com.shockwave.pdfium.PdfDocument
import com.shockwave.pdfium.PdfPasswordException
import com.shockwave.pdfium.PdfiumCore
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

class PdfiumPageRenderer(context: Context, file: File, password: String): AndroidPageRenderer(file) {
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
        name = "PdfiumPageRasterizer"
    }

    override fun render(index: Int, resolution: Double, background: PdfBackground): Bitmap = synchronized {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)
        run("PdfiumCore.openPage") { core.openPage(document, index) }

        val (width, height) = run("PdfiumCore.getPageSize") {
            val size = core.getPageSize(document, index)
            val scale = scale(size.width, size.height, resolution)
            val width = (size.width * scale).roundToInt()
            val height = (size.height * scale).roundToInt()
            width to height
        }

        bitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            eraseColor(background.toColor())

            run("PdfiumCore.renderPageBitmap") {
                core.renderPageBitmap(document, this, index, 0, 0, width, height)
            }
        }
    }

    override fun close() {
        core.closeDocument(document)
        descriptor.close()
        super.close()
    }
}