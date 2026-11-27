package com.iago.pdffinder.barcode.image.reader

import com.iago.pdffinder.barcode.image.renderer.scaler.ResolutionScaler
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.result.BarcodeSource
import com.iago.pdffinder.exceptions.BarcodeReadingException
import com.iago.pdffinder.exceptions.InvalidBarcodeFormatException
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.autoreleasepool
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSError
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

    override fun scaler() = ResolutionScaler(1280.0, 1.5)

    @Suppress("UNCHECKED_CAST")
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override suspend fun read(image: NSData, formats: List<CodeFormat>): List<BarcodeResult> {
        return withContext(Dispatchers.Default) {
            val (scanner, image) = prepare(image, formats)

            val barcodes = run("MLKBarcodeScanner.resultsInImage") {
                memScoped {
                    val error: ObjCObjectVar<NSError?> = alloc()
                    val results = scanner.resultsInImage(image, error.ptr) as? List<MLKBarcode>
                    error.value?.let { throw BarcodeReadingException(it.localizedDescription) }
                    results
                }
            }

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
            image.orientation = uiImage.imageOrientation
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
        else -> throw InvalidBarcodeFormatException(this.toString())
    }
}