package com.iago.pdffinder.barcode.validator

internal object CheckDigit {
    /**
     * Calculates the Modulo 10 check digit.
     *
     * Applies alternating weights of 2 and 1, starting from
     * right to left. When a product has two digits, its digits
     * are summed.
     *
     * @param value Numeric string used in the calculation.
     * @return The calculated check digit (0–9).
     */
    fun mod10(value: String): Int {
        var sum = 0
        var multiplier = 2

        for (digit in value.reversed()) {
            val product = digit.digitToInt() * multiplier
            sum += product / 10 + product % 10
            multiplier = if (multiplier == 2) 1 else 2
        }

        return (10 - sum % 10) % 10
    }

    /**
     * Calculates the Modulo 11 remainder.
     *
     * Applies weights from 2 to 9, repeating from right to left.
     *
     * @param value Numeric string used in the calculation.
     * @return The remainder of the division by 11.
     *
     * Note: This method returns the remainder, not the final
     * check digit. The conversion to a check digit depends on
     * the barcode format.
     */
    fun mod11(value: String): Int {
        var sum = 0
        var weight = 2

        for (digit in value.reversed()) {
            sum += digit.digitToInt() * weight
            weight = if (weight == 9) 2 else weight + 1
        }

        return sum % 11
    }
}