package com.iago.pdffinder.barcode.validator

internal class CollectionBarcodeValidator: BarcodeValidator {
    override fun validate(barcode: String): Boolean {
        if (barcode.length != 44) return false
        if (!barcode.startsWith("8")) return false
        if (barcode.any { !it.isDigit() }) return false

        val content = barcode.removeRange(3, 4)

        val expectedDV = when (barcode[2]) {
            '6', '7' -> CheckDigit.mod10(content)

            '8', '9' -> {
                when (val remainder = CheckDigit.mod11(content)) {
                    0, 1 -> 0
                    10 -> 1
                    else -> 11 - remainder
                }
            }

            else -> return false
        }

        return expectedDV == barcode[3].digitToInt()
    }
}