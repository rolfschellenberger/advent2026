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
        val grid = parseGrid(lines)
        println(grid)
        println()

        deduct(grid)
        println(grid)

        println(totalPrintTime(grid))
    }

    private fun parseGrid(lines: List<String>): MatrixString {
        val grid = MatrixString.build(splitLines(lines))
        grid.replace(
            mapOf(
                "F" to TOP_LEFT,
                "7" to TOP_RIGHT,
                "L" to BOTTOM_LEFT,
                "J" to BOTTOM_RIGHT,
            )
        )
        return grid
    }

    private fun totalPrintTime(grid: MatrixString): Long {
        return grid.allPoints().sumOf { printTime(grid, it) }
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
        val grid = parseGrid(lines)
        val repaired = repair(grid)!!
        println(repaired)
        println(totalPrintTime(repaired))
    }

    // Backtracking search: deduce what is certain, guess one damaged tile, and recurse. A wrong guess is thrown away
    // together with its copy of the grid, so we automatically continue from the last valid layout.
    private fun repair(grid: MatrixString): MatrixString? {
        deduct(grid)
        if (!isValid(grid)) return null

        val tileToGuess = findMostConstrainedDamagedTile(grid) ?: return grid // Nothing damaged left: solved.

        for (piece in candidatePieces(grid, tileToGuess)) {
            val attempt = grid.copy()
            attempt.set(tileToGuess, piece)
            val solution = repair(attempt)
            if (solution != null) return solution
        }
        return null
    }

    private fun findMostConstrainedDamagedTile(grid: MatrixString): Point? {
        return grid.find(DAMAGED).minByOrNull { candidatePieces(grid, it).size }
    }

    private fun candidatePieces(grid: MatrixString, point: Point): List<String> {
        val reachable = Side.entries.associateWith { reachableFrom(point, it, grid) }
        return CONNECTIONS.keys.filter { piece -> fits(piece, reachable) }
    }

    private fun fits(piece: String, reachable: Map<Side, TileType>): Boolean {
        val sides = CONNECTIONS.getValue(piece)
        return Side.entries.all { side ->
            val type = reachable.getValue(side)
            if (side in sides) type != TileType.NOT_AVAILABLE else type != TileType.AVAILABLE_ROAD
        }
    }

    private fun reachableFrom(point: Point, side: Side, grid: MatrixString): TileType {
        val (toTop, toBottom, toLeft, toRight) = canMoveTo(point, grid)
        return when (side) {
            Side.TOP -> toTop
            Side.BOTTOM -> toBottom
            Side.LEFT -> toLeft
            Side.RIGHT -> toRight
        }
    }

    private fun isValid(grid: MatrixString): Boolean {
        return hasNoBrokenConnections(grid) &&
                everyDamagedTileHasCandidate(grid) &&
                hasNoPrematureLoop(grid)
    }

    // Every trace must connect to a neighbour that is either still damaged or connects back to it.
    private fun hasNoBrokenConnections(grid: MatrixString): Boolean {
        return traces(grid).all { point ->
            connectionsOf(grid.get(point)).all { side ->
                val neighbour = neighbour(grid, point, side)
                neighbour != null && isDamagedOrConnectsBack(grid.get(neighbour), side)
            }
        }
    }

    private fun isDamagedOrConnectsBack(neighbourTile: String, side: Side): Boolean {
        return neighbourTile == DAMAGED || side.opposite() in connectionsOf(neighbourTile)
    }

    private fun everyDamagedTileHasCandidate(grid: MatrixString): Boolean {
        return grid.find(DAMAGED).all { candidatePieces(grid, it).isNotEmpty() }
    }

    // A closed loop that does not contain every non-obstruction tile can never become a single circuit.
    private fun hasNoPrematureLoop(grid: MatrixString): Boolean {
        val tilesNeeded = grid.allPoints().count { grid.get(it) != OBSTRUCTION }
        return closedLoops(grid).all { it.size == tilesNeeded }
    }

    private fun closedLoops(grid: MatrixString): List<Set<Point>> {
        val loops = mutableListOf<Set<Point>>()
        val visited = mutableSetOf<Point>()
        for (start in traces(grid)) {
            if (start in visited) continue
            val chain = collectChain(grid, start)
            visited.addAll(chain)
            if (isClosed(grid, chain)) loops.add(chain)
        }
        return loops
    }

    // All traces that are directly connected to each other, starting at the given trace.
    private fun collectChain(grid: MatrixString, start: Point): Set<Point> {
        val chain = mutableSetOf(start)
        val todo = ArrayDeque(listOf(start))
        while (todo.isNotEmpty()) {
            val point = todo.removeLast()
            for (next in connectedTraces(grid, point)) {
                if (chain.add(next)) todo.add(next)
            }
        }
        return chain
    }

    private fun isClosed(grid: MatrixString, chain: Set<Point>): Boolean {
        return chain.all { connectedTraces(grid, it).size == 2 }
    }

    private fun connectedTraces(grid: MatrixString, point: Point): List<Point> {
        return connectionsOf(grid.get(point))
            .mapNotNull { neighbour(grid, point, it) }
            .filter { grid.get(it) in CONNECTIONS }
    }

    private fun traces(grid: MatrixString): List<Point> {
        return grid.allPoints().filter { grid.get(it) in CONNECTIONS }
    }

    private fun connectionsOf(tile: String): Set<Side> = CONNECTIONS[tile] ?: emptySet()

    private fun neighbour(grid: MatrixString, point: Point, side: Side): Point? {
        return when (side) {
            Side.TOP -> grid.getUp(point)
            Side.BOTTOM -> grid.getDown(point)
            Side.LEFT -> grid.getLeft(point)
            Side.RIGHT -> grid.getRight(point)
        }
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

        val CONNECTIONS = mapOf(
            TOP_LEFT to setOf(Side.BOTTOM, Side.RIGHT),
            TOP_RIGHT to setOf(Side.BOTTOM, Side.LEFT),
            BOTTOM_LEFT to setOf(Side.TOP, Side.RIGHT),
            BOTTOM_RIGHT to setOf(Side.TOP, Side.LEFT),
            HORIZONTAL to setOf(Side.LEFT, Side.RIGHT),
            VERTICAL to setOf(Side.TOP, Side.BOTTOM),
        )

        val AVAILABLE_TILES = setOf(TileType.AVAILABLE, TileType.AVAILABLE_ROAD)
        val UNAVAILABLE_TILES = setOf(TileType.NOT_AVAILABLE)
    }

    enum class TileType {
        NOT_AVAILABLE,
        AVAILABLE,
        AVAILABLE_ROAD,
    }

    enum class Side {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

        fun opposite(): Side = when (this) {
            TOP -> BOTTOM
            BOTTOM -> TOP
            LEFT -> RIGHT
            RIGHT -> LEFT
        }
    }
}
