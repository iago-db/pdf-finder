package com.iago.pdffinder.barcode.validator

internal interface BarcodeValidator {
    fun isValid(barcode: String): Boolean
}