package com.iago.pdffinder.barcode.image

import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.reader.MLKitBarcodeReader
import com.iago.pdffinder.barcode.renderer.PDFKitPageRenderer
import com.iago.pdffinder.toNSData
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSData
import kotlin.test.Test

class PDFKitMLKitImageIntegrationTests: BarcodeImageIntegrationTests<NSData>("PdfImage+PDFKit+MLKit") {
    override fun renderer(file: ByteArray, password: String): PageRenderer<NSData> {
        return PDFKitPageRenderer(file.toNSData(), password)
    }

    override val reader = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}