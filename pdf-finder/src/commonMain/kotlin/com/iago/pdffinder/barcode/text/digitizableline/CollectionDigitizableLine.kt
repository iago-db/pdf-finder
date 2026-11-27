package com.iago.pdffinder.barcode.text.digitizableline

import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.result.BarcodeSource
import com.iago.pdffinder.barcode.validator.CheckDigit

internal class CollectionDigitizableLine(override val line: String): DigitizableLine() {
    override fun toBarcode(checksum: Boolean): BarcodeResult? {
        if (checksum && !isValid()) return null

        val code = buildString {
            for (index in 0 until 4) {
                append(line.substring(index * 12, index * 12 + 11))
            }
        }

        return BarcodeResult(code, BarcodeSource.DIGITIZABLE_LINE)
    }

    override fun isValid(): Boolean {
        if (!line.startsWith("8")) return false
        if (line.length != 48) return false

        val calculateDV: (String) -> Int = when (line[2]) {
            '6', '7' -> CheckDigit::mod10

            '8', '9' -> { content ->
                when (val remainder = CheckDigit.mod11(content)) {
                    0, 1 -> 0
                    10 -> 1
                    else -> 11 - remainder
                }
            }

            else -> return false
        }

        for (index in 0 until 4) {
            val start = index * 12
            val content = line.substring(start, start + 11)
            val dv = line[start + 11].digitToInt()

            if (calculateDV(content) != dv) {
                return false
            }
        }

        return true
    }

    companion object {
        private val regex = Regex("(?<![0-9])(?:\\d{11}[\\s-]*\\d\\s+){3}\\d{11}[\\s-]*\\d(?![0-9])")

        fun findAll(text: String): List<DigitizableLine> {
            val lines = regex.findAll(text).map { it.value }
            val sanitized = lines.map { line -> line.filter { it.isDigit() } }.toSet()
            return sanitized.map { CollectionDigitizableLine(it) }
        }
    }
}