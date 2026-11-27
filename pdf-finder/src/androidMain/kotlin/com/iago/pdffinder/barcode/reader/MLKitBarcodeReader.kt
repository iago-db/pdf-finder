package com.iago.pdffinder.barcode.reader

import android.graphics.Bitmap
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.scaler.ResolutionScaler
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.result.BarcodeSource
import com.iago.pdffinder.exceptions.InvalidBarcodeFormatException
import kotlinx.coroutines.tasks.await

class MLKitBarcodeReader: BarcodeReader<Bitmap>("AndroidMLKitBarcodeDecoder") {

    override fun scaler() = ResolutionScaler(1600.0, 1.5)

    @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
    override suspend fun read(bitmap: Bitmap, formats: List<CodeFormat>): List<BarcodeResult> {
        val options = allocate { BarcodeScannerOptions.Builder().setBarcodeFormats(formats.toMLKitFormats()).build() }
        val image = allocate { InputImage.fromBitmap(bitmap, 0) }
        val scanner = allocate { BarcodeScanning.getClient(options) }

        return launch("$name.decode(): scanner.process()") {
            val codes = scanner.process(image).await()

            codes.mapNotNull {
                val code = it.rawValue ?: return@mapNotNull null
                BarcodeResult(code, it.format.toBarcodeSource())
            }
        }
    }

    private fun List<CodeFormat>.toMLKitFormats(): Int {
        return map {
            when (it) {
                CodeFormat.ITF -> Barcode.FORMAT_ITF
                CodeFormat.CODE_128 -> Barcode.FORMAT_CODE_128
                CodeFormat.QR_CODE -> Barcode.FORMAT_QR_CODE
            }
        }.reduce(Int::or)
    }

    private fun Int.toBarcodeSource(): BarcodeSource = when (this) {
        Barcode.FORMAT_ITF -> BarcodeSource.ITF
        Barcode.FORMAT_CODE_128 -> BarcodeSource.CODE_128
        Barcode.FORMAT_QR_CODE -> BarcodeSource.QR_CODE
        else -> throw InvalidBarcodeFormatException(this.toString())
    }
}