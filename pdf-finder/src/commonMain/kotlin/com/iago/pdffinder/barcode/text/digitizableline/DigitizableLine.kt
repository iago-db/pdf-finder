package com.iago.pdffinder.barcode.text.digitizableline

import com.iago.pdffinder.barcode.result.BarcodeResult

internal abstract class DigitizableLine {
    abstract val line: String

    abstract fun toBarcode(checksum: Boolean): BarcodeResult?
    protected abstract fun isValid(): Boolean
}