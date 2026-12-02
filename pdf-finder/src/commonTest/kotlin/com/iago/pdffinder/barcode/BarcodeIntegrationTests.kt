package com.iago.pdffinder.barcode

import com.goncalossilva.resources.Resource
import com.iago.pdffinder.barcode.result.BarcodeResult

abstract class BarcodeIntegrationTests {
    abstract suspend fun findOnFile(bytes: ByteArray, password: String): List<BarcodeResult>

    suspend fun integrationTests() {
        for (i in 1..23) {
            val filename = "boleto_$i"
            val file = Resource("src/commonTest/resources/$filename.pdf").readBytes()
            val codes = findOnFile(file, "")
            print("Boleto $i: $codes")
        }
    }
}