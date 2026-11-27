package com.iago.pdffinder.exceptions

class ScalingMaxPixelsReached(pixels: Double): Exception("Max of $pixels reached in scaling.")