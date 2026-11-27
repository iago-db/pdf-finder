package com.iago.pdffinder.barcode.image

import android.graphics.Bitmap
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.MLKitBarcodeReader
import com.iago.pdffinder.barcode.renderer.PdfRendererPageRenderer
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PdfRendererMLKitImageIntegrationTests: BarcodeImageIntegrationTests<Bitmap>("PdfImage+PdfRenderer+MLKit") {
    override fun renderer(file: ByteArray, password: String): PageRenderer<Bitmap> {
        return password?.let { PdfRendererPageRenderer(file.toFile(), it) } ?: PdfRendererPageRenderer(file.toFile())
    }

    override val reader = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}