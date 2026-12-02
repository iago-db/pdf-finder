package com.iago.pdffinder.barcode

import com.goncalossilva.resources.Resource
import com.iago.app.profiler.profiling.Profiler
import com.iago.app.profiler.profiling.ProfilingReport
import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.utils.saveToDevice

abstract class BarcodeIntegrationTests(name: String): Profiler(name) {
    abstract suspend fun findOnFile(bytes: ByteArray, password: String): List<BarcodeResult>

    suspend fun integrationTests() {
        val reports = HashMap<String, ProfilingReport>()

        for (i in 1..23) {
            clear()
            val filename = "boleto_$i"
            val file = Resource("src/commonTest/resources/$filename.pdf").readBytes()
            val codes = findOnFile(file, "")
            reports[filename] = report()
            reports[filename]?.codes = codes.map { it.code }
        }

        saveToDevice(reportString(reports).encodeToByteArray(), "$name.json")
    }
}