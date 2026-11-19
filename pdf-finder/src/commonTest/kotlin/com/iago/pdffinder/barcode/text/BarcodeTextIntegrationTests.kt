package com.iago.pdffinder.barcode.text

import com.goncalossilva.resources.Resource
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.text.reader.TextReader

abstract class BarcodeTextIntegrationTests {
    abstract fun reader(bytes: ByteArray, password: String? = null): TextReader

    suspend fun integrationTests() {
        for (i in 1..23) {
            val bytes = Resource("boleto_$i.pdf").readBytes()
            val finder = PdfPageBarcodeTextFinder(reader(bytes))

            finder.use {
                var results = emptyList<BarcodeResult>()

                while (finder.hasNext() && results.isEmpty()) {
                    results = finder.next()
                }

                println("Boleto $i results: $results")
            }
        }
    }
}