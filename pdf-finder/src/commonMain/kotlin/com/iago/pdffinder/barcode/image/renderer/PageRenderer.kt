package com.iago.pdffinder.barcode.image.renderer

import com.iago.app.profiler.profiling.Profiler
import com.iago.pdffinder.barcode.image.renderer.scaler.Scaler

abstract class PageRenderer<T>: Profiler("PageRenderer") {
    abstract val pageCount: Int

    abstract fun render(index: Int, scaler: Scaler, background: PdfBackground = PdfBackground.WHITE): T

    abstract fun close()
}