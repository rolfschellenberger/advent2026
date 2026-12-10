package com.rolf.day10

import com.rolf.Day
import com.rolf.util.MatrixString
import com.rolf.util.groupLines
import com.rolf.util.splitLines

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val mazes = groupLines(lines, "")
        val distances = mutableListOf<Long>()
        for (maze in mazes) {
            var sum = 0L
            val grid = MatrixString.build(splitLines(maze))

            val robots = grid.find("@")
            val shelters = grid.find("S")
            val crystals = grid.find("#").toSet()
            for (robot in robots) {
                for (shelter in shelters) {
                    val path = grid.findPath(robot, shelter, crystals, diagonal = false)
                    if (path.size > 1) {
                        sum += path.size - 1
                    }
                }
            }
            distances.add(sum)
        }
        println(distances.reduce { acc, n -> acc * n })
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val regions = groupLines(lines, "").map { MatrixString.build(splitLines(it)) }
        val fewestInstructions = regions.map { BroadcastSearch(it).fewestInstructions().toLong() }
        println(fewestInstructions.reduce { acc, n -> acc * n })
    }
}
