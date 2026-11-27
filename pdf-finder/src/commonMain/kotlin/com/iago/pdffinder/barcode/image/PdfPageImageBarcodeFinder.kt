package com.iago.pdffinder.barcode.image

import com.iago.pdffinder.PdfPageFinder
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.exceptions.ScalingMaxPixelsReached

class PdfPageImageBarcodeFinder<T>(private val renderer: PageRenderer<T>, private val reader: BarcodeReader<T>): PdfPageFinder<List<BarcodeResult>>() {
    var formats = BarcodeReader.CodeFormat.entries.toList()
    var scaler: Scaler = reader.scaler()
    var checksum = true

    override val pageCount: Int
        get() = renderer.pageCount

    override var page: Int
        get() = super.page
        set(value) {
            super.page = value
            scaler.reset()
        }

    init {
        name = "PdfPageBarcodeFinder"
        addChild { renderer }
        addChild { reader }
    }

    override suspend fun find(): List<BarcodeResult> = try {
        val image = run("${renderer.name}.render") { renderer.render(page, scaler) }
        val results = launch("${reader.name}.read") { reader.read(image, formats) }.toSet()
        results.filter { !checksum || run("BarcodeResult.isValid") { it.isValid() } }
    } catch (e: ScalingMaxPixelsReached) {
        emptyList()
    }

    override suspend fun retry(): List<BarcodeResult> {
        scaler.retry()
        return find()
    }

    override fun close() {
        run("${renderer.name}.close") { renderer.close() }
    }
}