package com.iago.pdffinder.barcode.reader

import com.iago.pdffinder.barcode.image.reader.BarcodeReader
import com.iago.pdffinder.barcode.image.renderer.scaler.IncrementalScaler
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
import platform.Vision.VNBarcodeObservation
import platform.Vision.VNBarcodeSymbology
import platform.Vision.VNBarcodeSymbologyCode128
import platform.Vision.VNBarcodeSymbologyI2of5
import platform.Vision.VNBarcodeSymbologyQR
import platform.Vision.VNDetectBarcodesRequest
import platform.Vision.VNImageRequestHandler

class VisionBarcodeReader: BarcodeReader<NSData>("VisionBarcodeDecoder") {

    override fun scaler() = IncrementalScaler()

    override suspend fun read(image: NSData, formats: List<CodeFormat>): List<BarcodeResult> {
        return withContext(Dispatchers.Default) {
            decodeSync(image, formats)
        }
    }

    @Suppress("UNCHECKED_CAST")
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    private fun decodeSync(data: NSData, formats: List<CodeFormat>): List<BarcodeResult> {
        return autoreleasepool {
            val requestHandler = allocate { VNImageRequestHandler(data, emptyMap<Any?, Any>()) }
            val request = allocate { VNDetectBarcodesRequest() }
            request.symbologies = formats.toSymbologies()

            memScoped {
                val error: ObjCObjectVar<NSError?> = alloc()

                run("VNImageRequestHandler.performRequests") {
                    requestHandler.performRequests(listOf(request), error.ptr)
                }

                error.value?.let { throw BarcodeReadingException(it.localizedDescription) }
            }

            val results = request.results.orEmpty() as List<VNBarcodeObservation>

            results.mapNotNull {
                val code = it.payloadStringValue ?: return@mapNotNull null
                BarcodeResult(code, it.symbology.toBarcodeSource())
            }
        }
    }

    private fun List<CodeFormat>.toSymbologies(): List<VNBarcodeSymbology> {
        return map {
            when (it) {
                CodeFormat.ITF -> VNBarcodeSymbologyI2of5
                CodeFormat.CODE_128 -> VNBarcodeSymbologyCode128
                CodeFormat.QR_CODE -> VNBarcodeSymbologyQR
            }
        }
    }

    private fun VNBarcodeSymbology.toBarcodeSource(): BarcodeSource = when(this) {
        VNBarcodeSymbologyI2of5 -> BarcodeSource.ITF
        VNBarcodeSymbologyCode128 -> BarcodeSource.CODE_128
        VNBarcodeSymbologyQR -> BarcodeSource.QR_CODE
        else -> throw InvalidBarcodeFormatException(this.toString())
    }
}