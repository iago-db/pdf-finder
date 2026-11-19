package com.iago.pdffinder.barcode.validator

internal class BankBarcodeValidator: BarcodeValidator {
    override fun validate(barcode: String): Boolean {
        if (barcode.length != 44) return false
        if (barcode.any { !it.isDigit() }) return false

        val content = barcode.removeRange(4, 5)
        val expectedDV = when (val remainder = CheckDigit.mod11(content)) {
            0, 1, 10 -> 1
            else -> 11 - remainder
        }

        return expectedDV == barcode[4].digitToInt()
    }
}