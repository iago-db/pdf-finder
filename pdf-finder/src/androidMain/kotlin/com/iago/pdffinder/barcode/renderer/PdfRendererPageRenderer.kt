package com.iago.pdffinder.barcode.renderer

import android.graphics.Bitmap
import android.graphics.pdf.LoadParams
import android.graphics.pdf.PdfRenderer
import android.os.Build
import androidx.annotation.RequiresApi
import com.iago.pdffinder.barcode.image.renderer.PdfBackground
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import java.io.File
import java.io.IOException

class PdfRendererPageRenderer: AndroidPageRenderer {
    private val renderer: PdfRenderer

    override val pageCount: Int
        get() = renderer.pageCount

    constructor(file: File) : super(file) {
        renderer = createRenderer { PdfRenderer(descriptor) }
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    constructor(file: File, password: String) : super(file) {
        renderer = createRenderer {
            val params = LoadParams.Builder().setPassword(password).build()
            PdfRenderer(descriptor, params)
        }
    }

    init {
        name = "PdfRendererPageRasterizer"
    }

    private fun createRenderer(block: () -> PdfRenderer): PdfRenderer {
        return try {
            allocate { block() }
        }  catch (e: SecurityException) {
            throw IncorrectPasswordException(e)
        } catch (e: IOException) {
            throw InvalidPdfException(e)
        }
    }

    override fun render(index: Int, scaler: Scaler, background: PdfBackground): Bitmap = synchronized {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)

        renderer.openPage(index).use { page ->
            val size = scaler.scale(page.width.toDouble(), page.height.toDouble())

            bitmap(size.width.toInt(), size.height.toInt(), Bitmap.Config.ARGB_8888).apply {
                run("eraseColor") { eraseColor(background.toColor()) }

                run("PdfRenderer.Page.render") {
                    page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                }
            }
        }
    }

    override fun close() = synchronized {
        run("PdfRenderer.close") { renderer.close() }
        run("ParcelFileDescriptor.close") { descriptor.close() }
        super.close()
    }
}