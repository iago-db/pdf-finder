package com.iago.pdffinder.text.reader

import android.graphics.pdf.LoadParams
import android.graphics.pdf.PdfRendererPreV
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresExtension
import com.iago.pdffinder.exceptions.IncorrectPasswordException
import com.iago.pdffinder.exceptions.InvalidPdfException
import com.iago.pdffinder.exceptions.PdfPageNotFoundException
import com.shockwave.pdfium.PdfPasswordException
import java.io.File
import java.io.IOException

@RequiresApi(Build.VERSION_CODES.R)
@RequiresExtension(Build.VERSION_CODES.S, 13)
class PdfRendererTextReader: TextReader {
    private val descriptor: ParcelFileDescriptor
    private val renderer: PdfRendererPreV
    override val pageCount: Int
        get() = renderer.pageCount

    constructor(file: File, password: String? = null): super() {
        try {
            val params = LoadParams.Builder().setPassword(password).build()
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRendererPreV(descriptor, params)
        }  catch (e: PdfPasswordException) {
            throw IncorrectPasswordException(e)
        } catch (e: IOException) {
            throw InvalidPdfException(e)
        }
    }

    override fun read(index: Int): String {
        if (index !in 0..pageCount) throw PdfPageNotFoundException(index)

        return renderer.openPage(index).use { page ->
            page.textContents.joinToString(" ") { it.text }
        }
    }

    override fun close() {
        renderer.close()
        descriptor.close()
    }
}