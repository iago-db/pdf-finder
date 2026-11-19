package com.iago.pdffinder.exceptions

class InvalidPdfException(cause: Throwable? = null): Exception("The given file is invalid.", cause)