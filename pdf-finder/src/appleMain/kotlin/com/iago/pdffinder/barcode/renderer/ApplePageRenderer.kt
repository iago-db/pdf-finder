package com.iago.pdffinder.barcode.renderer

import com.iago.pdffinder.barcode.image.renderer.PageRenderer
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.autoreleasepool
import platform.Foundation.NSData
import platform.Foundation.NSLock

abstract class ApplePageRenderer: PageRenderer<NSData>() {
    private val lock = NSLock()

    @OptIn(BetaInteropApi::class)
    protected fun <T> locked(block: () -> T): T {
        lock.lock()

        try {
            return autoreleasepool { block() }
        } finally {
            lock.unlock()
        }
    }

    override fun close() {}
}