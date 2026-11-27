package com.iago.pdffinder.barcode.text

import com.iago.pdffinder.barcode.BarcodeIntegrationTests
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.text.reader.TextReader

abstract class BarcodeTextIntegrationTests(name: String): BarcodeIntegrationTests(name) {
    abstract fun reader(bytes: ByteArray, password: String): TextReader

    override suspend fun findOnFile(bytes: ByteArray, password: String): List<BarcodeResult> {
        val finder = addChild { PdfPageTextBarcodeFinder(reader(bytes, "")) }

        return finder.use {
            var results = emptyList<BarcodeResult>()

            while (finder.hasNext() && results.isEmpty()) {
                results = finder.next()
            }

            results
        }
    }
}