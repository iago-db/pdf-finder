package com.iago.pdffinder.exceptions

class IncorrectPasswordException(cause: Throwable? = null): Exception("The given password is incorrect.", cause)