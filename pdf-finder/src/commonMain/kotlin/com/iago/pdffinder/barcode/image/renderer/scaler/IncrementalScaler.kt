package com.iago.pdffinder.barcode.image.renderer.scaler

class IncrementalScaler(private val initial: Double = 1.0) : Scaler() {
    private var current = initial

    override fun factor(width: Double, height: Double): Double = current

    override fun retry() {
        current++
    }

    override fun reset() {
        current = initial
    }
}