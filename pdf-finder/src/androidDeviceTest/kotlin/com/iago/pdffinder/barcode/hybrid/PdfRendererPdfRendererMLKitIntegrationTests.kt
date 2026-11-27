package com.iago.pdffinder.barcode.hybrid

import android.graphics.Bitmap
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.MLKitBarcodeReader
import com.iago.pdffinder.barcode.renderer.PdfRendererPageRenderer
import com.iago.pdffinder.text.reader.PdfRendererTextReader
import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class PdfRendererPdfRendererMLKitIntegrationTests: BarcodeHybridIntegrationTests<Bitmap>("PdfText+PdfImage+PdfRenderer+PdfRenderer+MLKit") {
    override fun textReader(bytes: ByteArray, password: String): TextReader {
        return PdfRendererTextReader(bytes.toFile(), password)
    }

    override fun renderer(bytes: ByteArray, password: String): PageRenderer<Bitmap> {
        return PdfRendererPageRenderer(bytes.toFile(), password)
    }

    override val barcodeReader: BarcodeReader<Bitmap> = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}