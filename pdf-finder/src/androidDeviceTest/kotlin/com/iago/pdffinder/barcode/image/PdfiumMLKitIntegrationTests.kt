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

class PdfiumMLKitIntegrationTests: BarcodeIntegrationTests<Bitmap>() {
    override fun renderer(file: ByteArray, password: String?): PageRenderer<Bitmap> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return PdfiumPageRenderer(context, file.toFile(), password ?: "")
    }

    override val reader = MLKitBarcodeReader()

    @Test
    fun runIntegrationTests() = runTest {
        integrationTests()
    }
}