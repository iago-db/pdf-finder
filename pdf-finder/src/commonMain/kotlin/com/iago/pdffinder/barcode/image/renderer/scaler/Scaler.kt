package com.iago.pdffinder.barcode.image.renderer.scaler

import com.iago.pdffinder.exceptions.ScalingMaxPixelsReached
import kotlin.math.sqrt

abstract class Scaler {
    protected abstract fun factor(width: Double, height: Double): Double
    abstract fun retry()
    abstract fun reset()

    fun scale(width: Double, height: Double, maxPixels: Double = 40_000_000.0): Size {
        val factor = factor(width, height)
        val limit = sqrt(maxPixels / (width * height))
        if (factor > limit) throw ScalingMaxPixelsReached(maxPixels)
        return Size.of(width, height, factor)
    }

    data class Size(val width: Double, val height: Double) {
        companion object {
            fun of(width: Double, height: Double, factor: Double): Size {
                return Size(width * factor, height * factor)
            }
        }
    }
}