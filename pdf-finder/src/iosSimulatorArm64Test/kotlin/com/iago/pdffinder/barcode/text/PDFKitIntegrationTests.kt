package com.iago.pdffinder.barcode.text

import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.text.reader.pdfkit.PDFKitTextReader
import com.iago.pdffinder.toNSData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class PDFKitIntegrationTests: BarcodeTextIntegrationTests("PdfText+PDFKit") {
    override fun reader(bytes: ByteArray, password: String): TextReader {
        return PDFKitTextReader(bytes.toNSData(), password)
    }

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}