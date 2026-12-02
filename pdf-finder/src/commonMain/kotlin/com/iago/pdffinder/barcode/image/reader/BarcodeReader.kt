package com.iago.pdffinder.barcode.image.reader

import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.barcode.result.BarcodeResult

abstract class BarcodeReader<T>(name: String) {

    internal abstract fun scaler(): Scaler
    abstract suspend fun read(image: T, formats: List<CodeFormat>): List<BarcodeResult>

    enum class CodeFormat {
        ITF,
        CODE_128,
        QR_CODE
    }
}