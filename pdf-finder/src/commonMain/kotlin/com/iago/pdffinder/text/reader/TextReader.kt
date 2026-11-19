package com.iago.pdffinder.text.reader

import com.iago.app.profiler.profiling.Profiler

abstract class TextReader: AutoCloseable, Profiler("TextReader") {
    abstract val pageCount: Int
    abstract fun read(index: Int): String
}