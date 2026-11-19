package com.iago.pdffinder.barcode.reader

import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.result.BarcodeSource
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.autoreleasepool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.UIKit.UIImage
import swiftPMImport.com.iago.pdf.finder.MLKBarcode
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeFormatAll
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeFormatCode128
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeFormatITF
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeFormatQRCode
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeScanner
import swiftPMImport.com.iago.pdf.finder.MLKBarcodeScannerOptions
import swiftPMImport.com.iago.pdf.finder.MLKVisionImage

class MLKitBarcodeReader: BarcodeReader<NSData>("iOSMLKitBarcodeDecoder") {

    @Suppress("UNCHECKED_CAST")
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun read(image: NSData, formats: List<CodeFormat>): List<BarcodeResult> {
        return withContext(Dispatchers.Default) {
            val (scanner, image) = prepare(image, formats)
            val barcodes = run("MLKBarcodeScanner.resultsInImage") { scanner.resultsInImage(image, null) as? List<MLKBarcode> }

            barcodes.orEmpty().mapNotNull {
                val code = it.rawValue ?: return@mapNotNull null
                BarcodeResult(code, it.format.toBarcodeSource())
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun prepare(data: NSData, formats: List<CodeFormat>): Pair<MLKBarcodeScanner, MLKVisionImage> {
        return autoreleasepool {
            val options = allocate { MLKBarcodeScannerOptions(formats.toMLKitFormat()) }
            val scanner = allocate { MLKBarcodeScanner.barcodeScannerWithOptions(options) }
            val uiImage = allocate { UIImage(data) }
            val image = allocate { MLKVisionImage(uiImage) }
            scanner to image
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun List<CodeFormat>.toMLKitFormat(): Long {
        if (this.isEmpty()) return MLKBarcodeFormatAll

        return this.map {
            when (it) {
                CodeFormat.ITF -> MLKBarcodeFormatITF
                CodeFormat.CODE_128 -> MLKBarcodeFormatCode128
                CodeFormat.QR_CODE -> MLKBarcodeFormatQRCode
            }
        }.reduce(Long::or)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun Long.toBarcodeSource(): BarcodeSource = when(this) {
        MLKBarcodeFormatITF -> BarcodeSource.ITF
        MLKBarcodeFormatCode128 -> BarcodeSource.CODE_128
        MLKBarcodeFormatQRCode -> BarcodeSource.QR_CODE
        else -> throw InvalidFormatException(this.toString())
    }
}