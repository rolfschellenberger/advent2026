package com.rolf.day04

import com.rolf.Day

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>) {
        println(
            lines.sumOf { barcode ->
                shortestPattern(barcode)
            }
        )
    }

    private fun shortestPattern(barcode: String): Int {
        for (i in 1..barcode.length) {
            if (canProduce(barcode, i)) {
                return i
            }
        }
        return Int.MAX_VALUE
    }

    private fun canProduce(barcode: String, length: Int): Boolean {
        // In order to produce the barcode with a pattern of length `length`, every `length` letter should be the same
        // or be a `?`
        for (i in 0 until length) {
            val uniqueChars = uniqueChars(barcode, i, length).filter { it != '?' }
            // When there are more than 1 unique character, it does not match
            if (uniqueChars.size > 1) return false
        }
        return true
    }

    private fun uniqueChars(barcode: String, start: Int, mod: Int): Set<Char> {
        val uniqueChars = mutableSetOf<Char>()
        for (i in start until barcode.length step mod) {
            uniqueChars.add(barcode[i])
        }
        return uniqueChars
    }

    override fun solve2(lines: List<String>) {
        val barcode = lines.joinToString("")
        println(
            shortestPattern(barcode)
        )
    }
}
