package com.iago.pdffinder.barcode.hybrid

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.MLKitBarcodeReader
import com.iago.pdffinder.barcode.renderer.PdfRendererPageRenderer
import com.iago.pdffinder.barcode.renderer.PdfiumPageRenderer
import com.iago.pdffinder.text.reader.PdfRendererTextReader
import com.iago.pdffinder.text.reader.PdfiumTextReader
import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class PdfRendererPdfiumMLKitIntegrationTests: BarcodeHybridIntegrationTests<Bitmap>("PdfText+PdfImage+PdfRenderer+Pdfium+MLKit") {
    override fun textReader(bytes: ByteArray, password: String): TextReader {
        return PdfRendererTextReader(bytes.toFile(), password)
    }

    override fun renderer(bytes: ByteArray, password: String): PageRenderer<Bitmap> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return PdfiumPageRenderer(bytes.toFile(), password, context)
    }

    override val barcodeReader: BarcodeReader<Bitmap> = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}