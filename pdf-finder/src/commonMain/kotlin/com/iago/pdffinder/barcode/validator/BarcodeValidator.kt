package com.iago.pdffinder.barcode.validator

internal interface BarcodeValidator {
    fun validate(barcode: String): Boolean
}