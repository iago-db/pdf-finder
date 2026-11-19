package com.iago.pdffinder.barcode.image.reader

import com.iago.app.profiler.profiling.Profiler
import com.iago.pdffinder.barcode.result.BarcodeResult

abstract class BarcodeReader<T>(name: String): Profiler(name) {

    abstract suspend fun read(image: T, formats: List<CodeFormat>): List<BarcodeResult>

    enum class CodeFormat {
        ITF,
        CODE_128,
        QR_CODE
    }

    class DecodingException(reason: String): Exception("Could not decode. Reason: $reason.")
    class InvalidFormatException(format: String): Exception("Received an invalid barcode format: $format.")
}