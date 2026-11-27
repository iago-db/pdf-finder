package com.iago.pdffinder.barcode.hybrid

import com.iago.pdffinder.barcode.BarcodeIntegrationTests
import com.iago.pdffinder.barcode.image.PdfPageImageBarcodeFinder
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.text.PdfPageTextBarcodeFinder
import com.iago.pdffinder.text.reader.TextReader

abstract class BarcodeHybridIntegrationTests<T>(name: String): BarcodeIntegrationTests(name) {
    abstract fun textReader(bytes: ByteArray, password: String): TextReader
    abstract fun renderer(bytes: ByteArray, password: String): PageRenderer<T>
    abstract val barcodeReader: BarcodeReader<T>

    override suspend fun findOnFile(bytes: ByteArray, password: String): List<BarcodeResult> {
        return findViaText(bytes, password) ?: findViaImage(bytes, password)
    }

    suspend fun findViaText(bytes: ByteArray, password: String): List<BarcodeResult>? {
        val finder = addChild { PdfPageTextBarcodeFinder(textReader(bytes, password)) }

        return finder.use { finder ->
            while (finder.hasNext()) {
                val codes = finder.next()
                if (codes.isNotEmpty()) return@use codes
            }

            null
        }
    }

    suspend fun findViaImage(bytes: ByteArray, password: String): List<BarcodeResult> {
        val finder = addChild { PdfPageImageBarcodeFinder(renderer(bytes, password), barcodeReader) }

        return finder.use { finder ->
            var codes = emptyList<BarcodeResult>()

            while (codes.isEmpty() && finder.hasNext()) {
                codes = finder.next()

                for (i in 0..3) {
                    if (codes.isNotEmpty()) break
                    codes = finder.retry()
                }
            }

            codes
        }
    }
}