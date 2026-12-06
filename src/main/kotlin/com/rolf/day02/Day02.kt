package com.rolf.day02

import com.rolf.Day
import com.rolf.util.splitLine

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val program = splitLine(lines.first())
        println(totalDistance(program))
    }

    private fun totalDistance(program: List<String>): Long {
        var current = "r"
        var sum = 0L
        for (p in program) {
            val distance = findDistance(current, p)
            sum += distance
            current = p
        }
        return sum
    }

    private fun findDistance(current: String, next: String): Int {
        val path = "roygbvroygbv"
        val start = path.indexOf(current)
        val end = path.indexOf(next, startIndex = start + 1)
        return end - start
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val program = splitLine(lines.first())

        // Sort the program in the longest steps: rvbgyo
        val order = "rvbgyo"
        val sortedProgram = program.sortedBy { order.indexOf(it) }
        println(totalDistance(sortedProgram))
    }
}
