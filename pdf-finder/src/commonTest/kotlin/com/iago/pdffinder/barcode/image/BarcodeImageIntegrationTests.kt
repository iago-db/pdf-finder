package com.iago.pdffinder.barcode.image

import com.iago.pdffinder.barcode.BarcodeIntegrationTests
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.result.BarcodeResult

abstract class BarcodeImageIntegrationTests<T>(name: String): BarcodeIntegrationTests(name) {
    abstract fun renderer(file: ByteArray, password: String): PageRenderer<T>
    abstract val reader: BarcodeReader<T>

    override suspend fun findOnFile(bytes: ByteArray, password: String): List<BarcodeResult> {
        val finder = addChild { PdfPageImageBarcodeFinder(renderer(bytes, ""), reader) }

        return finder.use { finder ->
            var results = emptyList<BarcodeResult>()

            while (finder.hasNext() && results.isEmpty()) {
                results = finder.next()

                for (i in 0..3) {
                    if (results.isNotEmpty()) break
                    results = finder.retry()
                }
            }

            results
        }
    }
}