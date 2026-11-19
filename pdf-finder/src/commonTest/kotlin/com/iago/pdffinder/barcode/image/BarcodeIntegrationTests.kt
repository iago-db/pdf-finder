package com.iago.pdffinder.barcode.image

import com.goncalossilva.resources.Resource
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.result.BarcodeResult

abstract class BarcodeIntegrationTests<T> {
    abstract fun renderer(file: ByteArray, password: String? = null): PageRenderer<T>
    abstract val reader: BarcodeReader<T>

    suspend fun integrationTests() {
        for (i in 1..23) {
            val file = Resource("boleto_$i.pdf").readBytes()
            val finder = PdfPageBarcodeFinder(renderer(file), reader)
            finder.formats = listOf(BarcodeReader.CodeFormat.ITF)

            finder.use {
                var results = emptyList<BarcodeResult>()

                while (finder.hasNext() && results.isEmpty()) {
                    results = finder.next()

                    for (attempt in 1..3) {
                        if (results.isNotEmpty()) break

                        println("[READER] Retry $attempt/3")
                        results = finder.retry()
                    }
                }

                println("Boleto $i results: $results")
            }
        }
    }
}