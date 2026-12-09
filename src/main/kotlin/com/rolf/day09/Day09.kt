package com.rolf.day09

import com.rolf.Day
import com.rolf.util.MatrixString
import com.rolf.util.Point
import com.rolf.util.splitLines

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val grid = MatrixString.build(splitLines(lines))
        grid.replace(
            mapOf(
                "F" to TOP_LEFT,
                "7" to TOP_RIGHT,
                "L" to BOTTOM_LEFT,
                "J" to BOTTOM_RIGHT,
            )
        )
        println(grid)
        println()

        deduct(grid)
        println(grid)

        var sum = 0L
        for (point in grid.allPoints()) {
            sum += printTime(grid, point)
        }
        println(sum)
    }

    private fun deduct(grid: MatrixString) {
        var updated = true
        while (updated) {
            updated = false
            for (point in grid.allPoints()) {
                if (grid.get(point) == DAMAGED) {
                    // Find to what locations it can move
                    val (toTop, toBottom, toLeft, toRight) = canMoveTo(point, grid)
                    // Find the piece to put at this point
                    val piece = getPiece(toTop, toBottom, toLeft, toRight)
                    if (piece != null) {
                        grid.set(point, piece)
                        updated = true
                    }
                }
            }
        }
    }

    private fun canMoveTo(point: Point, grid: MatrixString): List<TileType> {
        val top = grid.getUp(point)?.let { grid.get(it) }
        val bottom = grid.getDown(point)?.let { grid.get(it) }
        val left = grid.getLeft(point)?.let { grid.get(it) }
        val right = grid.getRight(point)?.let { grid.get(it) }

        val toTop = when (top) {
            DAMAGED -> TileType.AVAILABLE
            TOP_LEFT -> TileType.AVAILABLE_ROAD
            TOP_RIGHT -> TileType.AVAILABLE_ROAD
            VERTICAL -> TileType.AVAILABLE_ROAD
            else -> TileType.NOT_AVAILABLE
        }

        val toBottom = when (bottom) {
            DAMAGED -> TileType.AVAILABLE
            BOTTOM_LEFT -> TileType.AVAILABLE_ROAD
            BOTTOM_RIGHT -> TileType.AVAILABLE_ROAD
            VERTICAL -> TileType.AVAILABLE_ROAD
            else -> TileType.NOT_AVAILABLE
        }

        val toLeft = when (left) {
            DAMAGED -> TileType.AVAILABLE
            TOP_LEFT -> TileType.AVAILABLE_ROAD
            BOTTOM_LEFT -> TileType.AVAILABLE_ROAD
            HORIZONTAL -> TileType.AVAILABLE_ROAD
            else -> TileType.NOT_AVAILABLE
        }

        val toRight = when (right) {
            DAMAGED -> TileType.AVAILABLE
            TOP_RIGHT -> TileType.AVAILABLE_ROAD
            BOTTOM_RIGHT -> TileType.AVAILABLE_ROAD
            HORIZONTAL -> TileType.AVAILABLE_ROAD
            else -> TileType.NOT_AVAILABLE
        }

        return listOf(toTop, toBottom, toLeft, toRight)
    }

    private fun getPiece(
        toTop: TileType,
        toBottom: TileType,
        toLeft: TileType,
        toRight: TileType,
    ): String? {
        // Check for each piece if we can put it down.
        val pieces = listOf(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, HORIZONTAL, VERTICAL)
        for (piece in pieces) {
            when (piece) {
                TOP_LEFT -> {
                    if (toBottom == TileType.AVAILABLE_ROAD && toRight == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (UNAVAILABLE_TILES.contains(toTop) &&
                        AVAILABLE_TILES.contains(toBottom) &&
                        UNAVAILABLE_TILES.contains(toLeft) &&
                        AVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }

                TOP_RIGHT -> {
                    if (toBottom == TileType.AVAILABLE_ROAD && toLeft == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (UNAVAILABLE_TILES.contains(toTop) &&
                        AVAILABLE_TILES.contains(toBottom) &&
                        AVAILABLE_TILES.contains(toLeft) &&
                        UNAVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }

                BOTTOM_LEFT -> {
                    if (toTop == TileType.AVAILABLE_ROAD && toRight == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (AVAILABLE_TILES.contains(toTop) &&
                        UNAVAILABLE_TILES.contains(toBottom) &&
                        UNAVAILABLE_TILES.contains(toLeft) &&
                        AVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }

                BOTTOM_RIGHT -> {
                    if (toTop == TileType.AVAILABLE_ROAD && toLeft == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (AVAILABLE_TILES.contains(toTop) &&
                        UNAVAILABLE_TILES.contains(toBottom) &&
                        AVAILABLE_TILES.contains(toLeft) &&
                        UNAVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }

                HORIZONTAL -> {
                    if (toLeft == TileType.AVAILABLE_ROAD && toRight == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (UNAVAILABLE_TILES.contains(toTop) &&
                        UNAVAILABLE_TILES.contains(toBottom) &&
                        AVAILABLE_TILES.contains(toLeft) &&
                        AVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }

                VERTICAL -> {
                    if (toTop == TileType.AVAILABLE_ROAD && toBottom == TileType.AVAILABLE_ROAD) {
                        return piece
                    }
                    if (AVAILABLE_TILES.contains(toTop) &&
                        AVAILABLE_TILES.contains(toBottom) &&
                        UNAVAILABLE_TILES.contains(toLeft) &&
                        UNAVAILABLE_TILES.contains(toRight)
                    ) {
                        return piece
                    }
                }
            }
        }

        // Nothing possible
        return null
    }

    private fun printTime(grid: MatrixString, point: Point): Long {
        val basePrintTime = getBasePrintTime(grid.get(point))
        return basePrintTime * (1L + point.y + (1000 * point.x))
    }

    private fun getBasePrintTime(value: String): Int {
        return when (value) {
            VERTICAL -> 2
            HORIZONTAL -> 3
            TOP_LEFT -> 5
            TOP_RIGHT -> 7
            BOTTOM_LEFT -> 11
            BOTTOM_RIGHT -> 13
            else -> 0
        }
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        // I can reuse part 1 to get to the most complete automated state.

        // When nothing changes, I will pick the first place with a . and try all pieces that do not lead to a closed
        // loop.
    }

    companion object {
        const val TOP_LEFT = "┌"
        const val TOP_RIGHT = "┐"
        const val BOTTOM_LEFT = "└"
        const val BOTTOM_RIGHT = "┘"
        const val OBSTRUCTION = "#"
        const val DAMAGED = "."
        const val VERTICAL = "|"
        const val HORIZONTAL = "-"

        val AVAILABLE_TILES = setOf(TileType.AVAILABLE, TileType.AVAILABLE_ROAD)
        val UNAVAILABLE_TILES = setOf(TileType.NOT_AVAILABLE)
    }

    enum class TileType {
        NOT_AVAILABLE,
        AVAILABLE,
        AVAILABLE_ROAD,
    }
}
