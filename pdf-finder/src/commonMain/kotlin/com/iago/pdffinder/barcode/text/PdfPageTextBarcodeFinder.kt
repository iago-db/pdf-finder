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

    override suspend fun find(): List<BarcodeResult> {
        val text = reader.read(page)
        val bank = BankDigitizableLine.findAll(text).toSet()
        val collection = CollectionDigitizableLine.findAll(text).toSet()
        return (bank + collection).mapNotNull { it.toBarcode(checksum) }.filter { !checksum || it.isValid() }
    }

    override fun close() {
        reader.close()
    }
}