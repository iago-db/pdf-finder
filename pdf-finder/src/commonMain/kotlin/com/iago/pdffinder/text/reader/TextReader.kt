package com.iago.pdffinder.text.reader

abstract class TextReader: AutoCloseable {
    abstract val pageCount: Int
    abstract fun read(index: Int): String
}