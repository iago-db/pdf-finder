package com.iago.pdffinder.barcode.text.digitizableline

import com.iago.pdffinder.barcode.result.BarcodeResult

internal abstract class DigitizableLine {
    abstract val line: String

    abstract fun toBarcode(): BarcodeResult?
    protected abstract fun validate(): Boolean
}