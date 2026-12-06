package com.rolf.day03

import com.rolf.Day
import com.rolf.util.MatrixString
import com.rolf.util.Point
import com.rolf.util.splitLines

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val matrix = MatrixString.build(splitLines(lines))
        val corners = matrix.find("#").toSet()
        println(corners.sumOf { point ->
            countSquares(point, corners)
        })
    }

    private fun countSquares(point: Point, corners: Set<Point>): Int {
        // This point (x, y) is the top left corner of a square when:
        // There is a corner with higher x and y value (a, b)
        // And a corner exists with (x, b) and (a, y)
        var sum = 0
        for ((x, y) in corners) {
            if (x > point.x && y > point.y) {
                val xDiff = x - point.x
                val yDiff = y - point.y
                if (xDiff == yDiff) {
                    if (corners.contains(Point(point.x, y))
                        && corners.contains(Point(x, point.y))
                    ) {
                        sum++
                    }
                }
            }
        }
        return sum
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val matrix = MatrixString.build(splitLines(lines))
        val corners = matrix.find("#").toSet()
        println(corners.sumOf { point ->
            countSquares2(point, corners)
        })
    }

    private fun countSquares2(point: Point, corners: Set<Point>): Int {
        // This point (x, y) is the top left corner of a square when:
        // There is a corner with higher or equal x and higher y value (a, b)
        // This is the top right corner of the square
        // Two more corners need to exist with:
        // (x-yDiff, y+xDiff)
        // (a-yDiff, b+xDiff)
        var sum = 0
        for ((x, y) in corners) {
            if (x >= point.x && y > point.y) {
                val xDiff = x - point.x
                val yDiff = y - point.y
                val bottomRight = Point(point.x - yDiff, point.y + xDiff)
                val bottomLeft = Point(x - yDiff, y + xDiff)
                if (corners.contains(bottomRight)
                    && corners.contains(bottomLeft)
                ) {
                    sum++
                }
            }
        }
        return sum
    }
}
