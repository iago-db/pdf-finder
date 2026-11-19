package com.iago.pdffinder.barcode.renderer

import android.graphics.Bitmap
import android.graphics.Color
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.image.renderer.PdfBackground
import java.io.File

abstract class AndroidPageRenderer(protected val file: File): PageRenderer<Bitmap>() {
    protected val descriptor: ParcelFileDescriptor = allocate {  ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) }
    private var bitmap: Bitmap? = null

    override fun close() {
        bitmap?.recycle()
        bitmap = null
    }

    @Synchronized
    protected fun <T> synchronized(block: () -> T): T = block()

    protected fun bitmap(width: Int, height: Int, config: Bitmap.Config): Bitmap {
        bitmap?.let {
            if (it.isValid(width, height, config)) return it

            run("Bitmap.recycle") {
                it.recycle()
            }

            bitmap = null
        }

        return run("createBitmap") {
            createBitmap(width, height, config).also {
                bitmap = it
            }
        }
    }

    private fun Bitmap.isValid(width: Int, height: Int, config: Bitmap.Config): Boolean {
        return !this.isRecycled && this.width == width && this.height == height && this.config == config
    }

    protected fun PdfBackground.toColor(): Int = when(this) {
        PdfBackground.WHITE -> Color.WHITE
    }
}