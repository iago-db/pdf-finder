package com.iago.pdffinder.barcode.text

import com.iago.pdffinder.PdfPageFinder
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.text.digitizableline.BankDigitizableLine
import com.iago.pdffinder.barcode.text.digitizableline.CollectionDigitizableLine
import com.iago.pdffinder.text.reader.TextReader

class PdfPageTextBarcodeFinder(val reader: TextReader): PdfPageFinder<List<BarcodeResult>>() {
    var checksum = true

    override val pageCount: Int
        get() = reader.pageCount

    init {
        name = "PdfPageBarcodeTextFinder"
        addChild { reader }
    }

    override suspend fun find(): List<BarcodeResult> {
        val text = run("${reader.name}.read") { reader.read(page) }
        val bank = run("BankDigitizableLine.findAll") { BankDigitizableLine.findAll(text) }
        val collection = run("CollectionDigitizableLine.findAll") { CollectionDigitizableLine.findAll(text) }
        return (bank + collection).toSet().mapNotNull { it.toBarcode(checksum) }.filter { !checksum || run("BarcodeResult.isValid") { it.isValid() } }
    }

    override fun close() {
        run("${reader.name}.close") { reader.close() }
    }
}