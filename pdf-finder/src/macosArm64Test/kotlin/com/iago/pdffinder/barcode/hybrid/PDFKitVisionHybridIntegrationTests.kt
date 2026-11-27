package com.iago.pdffinder.barcode.hybrid

import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.VisionBarcodeReader
import com.iago.pdffinder.barcode.renderer.PDFKitPageRenderer
import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.text.reader.pdfkit.PDFKitTextReader
import com.iago.pdffinder.toNSData
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSData
import kotlin.test.Test

class PDFKitVisionHybridIntegrationTests: BarcodeHybridIntegrationTests<NSData>("PdfText+PdfImage+PDFKit+Vision") {
    override fun textReader(bytes: ByteArray, password: String): TextReader {
        return PDFKitTextReader(bytes.toNSData(), password)
    }

    override fun renderer(bytes: ByteArray, password: String): PageRenderer<NSData> {
        return PDFKitPageRenderer(bytes.toNSData(), password)
    }

    override val barcodeReader: BarcodeReader<NSData> = VisionBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}