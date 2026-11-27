package com.iago.pdffinder.barcode.image.renderer.scaler

import kotlin.math.max

class ResolutionScaler(private val initial: Double, private val multiplier: Double) : Scaler() {
    private var current = initial

    override fun factor(width: Double, height: Double): Double = current / max(width, height)

    override fun retry() {
        current *= multiplier
    }

    override fun reset() {
        current = initial
    }
}