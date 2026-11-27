package com.iago.pdffinder.barcode.text

import com.iago.pdffinder.text.reader.PdfRendererTextReader
import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class PdfRendererIntegrationTests: BarcodeTextIntegrationTests("PdfText+PdfRenderer") {
    override fun reader(bytes: ByteArray, password: String): TextReader {
        return PdfRendererTextReader(bytes.toFile(), password)
    }

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}