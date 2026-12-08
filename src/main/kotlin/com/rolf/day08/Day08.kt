package com.rolf.day08

import com.rolf.Day
import kotlin.math.sqrt

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        var password = lines[0].split(": ")[1]
        val passwordStart = lines[1].split(": ")[1].toInt()
        val passwordLength = lines[2].split(": ")[1].toInt()

        var iteration = 0
        while (password.length < passwordStart + passwordLength) {
            password += password.substring(iteration, iteration + iteration + 1).reversed()
            iteration++
        }
        println(password.substring(passwordStart - 1, passwordStart - 1 + passwordLength))
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val seed = lines[0].split(": ")[1]
        val passwordStart = lines[1].split(": ")[1].toInt() + 100000000000000
        val passwordLength = lines[2].split(": ")[1].toInt()
        println(findPassword(seed, passwordStart, passwordLength))
    }

    private fun findPassword(seed: String, start: Long, length: Int): String {
        // In order to find the letter at each position from start till start + length, we need to
        // trace it back to the letter of the original seed.
        // In order to do this, we need to jump back to the reversed source and repeat this
        // until we are back at the first N letters of the seed.
        return (start until start + length)
            .map { position -> findLetterAt(seed, position) }
            .joinToString("")
    }

    private fun findLetterAt(seed: String, position: Long): Char {
        // We track it back to the seed position
        val seedPosition = traceBackToSeed(position, seed.length)
        return letterInSeed(seed, seedPosition)
    }

    private fun traceBackToSeed(position: Long, seedLength: Int): Long {
        var current = position
        // While the position is not in the seed length range, keep jumping back
        while (!isInSeed(current, seedLength)) {
            current = findSourcePosition(current, seedLength)
        }
        return current
    }

    private fun isInSeed(position: Long, seedLength: Int): Boolean {
        return position <= seedLength
    }

    // We assume the position is checked and < seed length before calling this function
    private fun letterInSeed(seed: String, position: Long): Char {
        return seed[(position - 1).toInt()]
    }

    // Returns the earlier position that this letter was copied from.
    private fun findSourcePosition(position: Long, seedLength: Int): Long {
        val appendedIndex = position - seedLength
        val step = findStepThatAppended(appendedIndex)
        val indexInBlock = appendedIndex - lettersAppendedAfter(step - 1)
        return mirrorInCopiedRange(step, indexInBlock)
    }

    // The first step N for which lettersAppendedAfter(N) >= appendedIndex.
    fun findStepThatAppended(appendedIndex: Long): Long {
        var step = sqrt(2.0 * appendedIndex).toLong()   // N²/2 is roughly appendedIndex
        while (lettersAppendedAfter(step) < appendedIndex) step++
        while (lettersAppendedAfter(step - 1) >= appendedIndex) step--
        return step
    }

    // After N steps, 1 + 2 + ... + N letters have been appended.
    private fun lettersAppendedAfter(step: Long): Long {
        return step * (step + 1) / 2
    }

    // Step N copies positions N..2N-1 in reverse, so index 1 comes from 2N-1.
    private fun mirrorInCopiedRange(step: Long, indexInBlock: Long): Long {
        return 2 * step - indexInBlock
    }
}
