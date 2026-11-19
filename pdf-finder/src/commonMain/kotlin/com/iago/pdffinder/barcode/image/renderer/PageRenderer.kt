package com.iago.pdffinder.barcode.image.renderer

import com.iago.app.profiler.profiling.Profiler
import kotlin.math.max

abstract class PageRenderer<T>: Profiler("PageRenderer") {
    abstract val pageCount: Int

    abstract fun render(index: Int, resolution: Double, background: PdfBackground = PdfBackground.WHITE): T
    protected fun scale(width: Int, height: Int, resolution: Double): Double = resolution / max(width, height)

    abstract fun close()

    class PageRenderException(index: Int, reason: String): Exception("Could not render PDF page $index. Error: $reason.")
}