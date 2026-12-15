package com.rolf.day12

import com.rolf.util.Direction
import com.rolf.util.MatrixString
import com.rolf.util.Point
import com.rolf.util.splitLines

data class Room(
    val id: String,
    val template: List<String>,
    val shape: List<String>,
    val distances: Map<Pair<Direction, Direction>, Long>,
) {
    fun distance(from: Direction, to: Direction): Long {
        return distances[from to to] ?: -1
    }

    companion object {
        fun parse(groupedLines: List<List<String>>): Room {
            assert(groupedLines.size == 4)
            val id = parseId(groupedLines)
            val template = groupedLines[1]
            val shape = groupedLines[2]
            val possibleDistances = findPossibleDistances(shape)
            return Room(
                id,
                template,
                shape,
                possibleDistances,
            )
        }

        // When inspecting the shape, the entrance and exits are always in the centre of the grid.
        // This means that we can calculate the distance from any side to all other sides.
        private fun findPossibleDistances(shape: List<String>): Map<Pair<Direction, Direction>, Long> {
            val grid = MatrixString.build(splitLines(shape))
            val notAllowed = grid.find("#").toSet()
            val center = grid.center()
            val lastPos = grid.width() - 1
            val edges = listOf(
                Point(center.x, 0) to Direction.NORTH,
                Point(lastPos, center.y) to Direction.EAST,
                Point(center.x, lastPos) to Direction.SOUTH,
                Point(0, center.y) to Direction.WEST,
            )

            val moves = mutableMapOf<Pair<Direction, Direction>, Long>()
            for ((aPoint, aDirection) in edges) {
                for ((bPoint, bDirection) in edges) {
                    if (aPoint != bPoint) {
                        val path = grid.findPath(aPoint, bPoint, notAllowed)
                        if (path.isNotEmpty()) {
                            // A path lists every cell it visits, including the start. Steps = cells - 1.
                            moves[aDirection to bDirection] = (path.size - 1).toLong()
                        }
                    }
                }
            }
            return moves
        }

        private fun parseId(groupedLines: List<List<String>>): String {
            return groupedLines[0][0].split("\"")[1]
        }
    }
}
