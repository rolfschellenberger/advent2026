package com.rolf.day10

import com.rolf.util.MatrixString
import com.rolf.util.Point

val DIRECTIONS = listOf(Point(0, -1), Point(0, 1), Point(-1, 0), Point(1, 0))

/**
 * The part of the map a single robot can walk around in.
 * Crystals separate the robots, so every robot has an area of its own.
 *
 * Cells are numbered 0 until [size], so the rest of the code can work with small numbers instead of points.
 * The cell the robot starts on is always number 0.
 */
class RobotArea(grid: MatrixString, start: Point) {
    private val cells: List<Point> = findReachableCells(grid, start)
    private val cellNumbers: Map<Point, Int> = cells.withIndex().associate { it.value to it.index }
    private val shelters: Set<Point> = cells.filter { grid.get(it) == "S" }.toSet()

    // destinations[direction][cell] is the cell a robot ends on when it is told to move in that direction.
    private val destinations: List<IntArray> = DIRECTIONS.indices.map { direction ->
        IntArray(size) { cell -> destinationOf(cell, direction) }
    }

    // sources[direction][cell] are all cells from which that direction leads to the given cell.
    private val sources: List<List<List<Int>>> = DIRECTIONS.indices.map { direction ->
        (0 until size).groupBy { destinations[direction][it] }.let { byDestination ->
            (0 until size).map { byDestination[it] ?: emptyList() }
        }
    }

    val size: Int get() = cells.size

    fun isShelter(cell: Int): Boolean = cells[cell] in shelters

    fun move(cell: Int, direction: Int): Int = destinations[direction][cell]

    fun cellsLeadingTo(cell: Int, direction: Int): List<Int> = sources[direction][cell]

    // A robot walks onto the next cell, unless that is a crystal. Then it stays where it is.
    private fun destinationOf(cell: Int, direction: Int): Int {
        val step = DIRECTIONS[direction]
        val target = cells[cell].move(step.x, step.y)
        return cellNumbers[target] ?: cell
    }

    private fun findReachableCells(grid: MatrixString, start: Point): List<Point> {
        val reached = mutableListOf(start)
        val seen = mutableSetOf(start)
        var next = 0
        while (next < reached.size) {
            val current = reached[next++]
            for ((x, y) in DIRECTIONS) {
                val neighbour = current.move(x, y)
                if (grid.get(neighbour) != "#" && seen.add(neighbour)) {
                    reached.add(neighbour)
                }
            }
        }
        return reached
    }
}
