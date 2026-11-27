package com.iago.pdffinder.barcode.image

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.MLKitBarcodeReader
import com.iago.pdffinder.barcode.renderer.PdfiumPageRenderer
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PdfiumMLKitImageIntegrationTests: BarcodeImageIntegrationTests<Bitmap>("PdfImage+Pdfium+MLKit") {
    override fun renderer(file: ByteArray, password: String): PageRenderer<Bitmap> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return PdfiumPageRenderer(file.toFile(), password, context)
    }

    override val reader = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}