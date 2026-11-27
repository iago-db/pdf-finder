package com.iago.pdffinder.barcode.text

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.iago.pdffinder.text.reader.PdfiumTextReader
import com.iago.pdffinder.text.reader.TextReader
import com.iago.pdffinder.utils.toFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class PdfiumIntegrationTests: BarcodeTextIntegrationTests("PdfText+Pdfium") {
    override fun reader(bytes: ByteArray, password: String): TextReader {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return PdfiumTextReader(bytes.toFile(), password, context)
    }

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}