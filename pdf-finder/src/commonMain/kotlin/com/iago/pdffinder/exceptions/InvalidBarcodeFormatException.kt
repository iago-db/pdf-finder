package com.iago.pdffinder.exceptions

class InvalidBarcodeFormatException(format: String): Exception("Received an invalid barcode format: $format.")