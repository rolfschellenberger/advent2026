package com.rolf.day01

import com.rolf.Day

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val numbers = lines.map { it.toInt() }
        val counts = numbers.groupingBy { it }.eachCount()
        val sorted = counts.entries.sortedBy { it.value }
        val topN = sorted.takeLast(3).map { it.key }
        val multiply = topN.reduce { acc, n -> acc * n }
        println(multiply)
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val numbers = lines.map { it.toInt() }
        val counts = numbers.groupingBy { it }.eachCount()
        val sorted = counts.entries.sortedBy { it.value }
        val topN = sorted.take(3).map { it.key }
        val multiply = topN.reduce { acc, n -> acc * n }
        println(multiply)
    }
}
