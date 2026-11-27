package com.iago.pdffinder.barcode.result

import com.iago.pdffinder.barcode.validator.BankBarcodeValidator
import com.iago.pdffinder.barcode.validator.CollectionBarcodeValidator

data class BarcodeResult(val code: String, val source: BarcodeSource) {
    fun isValid(): Boolean {
        return when {
            source == BarcodeSource.QR_CODE -> true
            code.length != 44 -> false
            code.startsWith("8") -> collectionValidator.isValid(code)
            else -> bankValidator.isValid(code)
        }
    }

    companion object {
        private val bankValidator by lazy { BankBarcodeValidator() }
        private val collectionValidator by lazy { CollectionBarcodeValidator() }
    }
}