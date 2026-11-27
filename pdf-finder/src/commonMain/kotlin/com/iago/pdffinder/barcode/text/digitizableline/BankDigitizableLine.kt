package com.iago.pdffinder.barcode.text.digitizableline

import com.iago.pdffinder.barcode.result.BarcodeResult
import com.iago.pdffinder.barcode.result.BarcodeSource
import com.iago.pdffinder.barcode.validator.CheckDigit

internal class BankDigitizableLine(override val line: String): DigitizableLine() {
    override fun toBarcode(checksum: Boolean): BarcodeResult? {
        if (checksum && !this.isValid()) return null

        val code = buildString {
            append(line.substring(0, 4))
            append(line.substring(32, 47))
            append(line.substring(4, 9))
            append(line.substring(10, 20))
            append(line.substring(21, 31))
        }

        return BarcodeResult(code, BarcodeSource.DIGITIZABLE_LINE)
    }

    override fun isValid(): Boolean {
        if (line.length != 47) return false

        val fields = listOf(
            line.substring(0, 9) to line[9],
            line.substring(10, 20) to line[20],
            line.substring(21, 31) to line[31]
        )

        return !fields.any { (content, digit) -> CheckDigit.mod10(content) != digit.digitToInt() }
    }

    companion object {
        private val regex = Regex("(?<![0-9])\\d{5}[.\\s]?\\d{5}\\s+\\d{5}[.\\s]?\\d{6}\\s+\\d{5}[.\\s]?\\d{6}\\s+\\d\\s+\\d{14}(?![0-9])")

        fun findAll(text: String): List<DigitizableLine> {
            val lines = regex.findAll(text).map { it.value }
            val sanitized = lines.map { line -> line.filter { it.isDigit() } }.toSet()
            return sanitized.map { BankDigitizableLine(it) }
        }
    }
}