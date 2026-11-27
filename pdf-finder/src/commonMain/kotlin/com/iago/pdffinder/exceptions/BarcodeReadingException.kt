package com.iago.pdffinder.exceptions

class BarcodeReadingException(reason: String): Exception("Could not read. Reason: $reason.")