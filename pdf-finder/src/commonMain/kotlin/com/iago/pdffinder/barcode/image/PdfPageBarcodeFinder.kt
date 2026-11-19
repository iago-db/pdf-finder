package com.iago.pdffinder.barcode.image

import com.iago.pdffinder.PdfPageFinder
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import com.iago.pdffinder.barcode.result.BarcodeResult

class PdfPageBarcodeFinder<T>(private val renderer: PageRenderer<T>, private val reader: BarcodeReader<T>): PdfPageFinder<List<BarcodeResult>>() {
    var formats = BarcodeReader.CodeFormat.entries.toList()
    var resolution = 1600.0
    val multiplier = 1.5

    private var currentResolution = resolution

    override val pageCount: Int
        get() = renderer.pageCount

    override var page: Int = -1
        set(value) {
            field = value
            currentResolution = resolution
        }

    init {
        name = "PdfPageBarcodeFinder"
        addChild { renderer }
        addChild { reader }
    }

    override suspend fun find(): List<BarcodeResult> {
        val image = run("${renderer.name}.render") { renderer.render(page, currentResolution) }
        return launch("${reader.name}.read") { reader.read(image, formats)}.toSet().filter { run("BarcodeResult.validate") { it.validate() } }
    }

    override suspend fun retry(): List<BarcodeResult> = launch("PdfPageBarcodeFinder.retry") {
        currentResolution *= multiplier
        find()
    }

    override fun close() {
        run("${renderer.name}.close") { renderer.close() }
    }
}