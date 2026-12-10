package com.rolf.day10

import com.rolf.util.MatrixString
import java.util.PriorityQueue

/**
 * Finds the fewest broadcast instructions that bring every robot of a region into a shelter at the same time.
 * This is an A* search over the positions of all robots together.
 */
class BroadcastSearch(grid: MatrixString) {
    private val areas = grid.find("@").map { RobotArea(grid, it) }
    private val positions = RobotPositions(areas)
    private val heuristic = PairHeuristic(areas, positions)

    fun fewestInstructions(): Int {
        val start = positions.start()
        val cheapestKnown = hashMapOf(start to 0)
        val queue = PriorityQueue<SearchNode>(compareBy { it.estimatedTotal })
        queue.add(SearchNode(start, 0, heuristic.estimate(start)))

        while (queue.isNotEmpty()) {
            val node = queue.poll()
            if (node.instructions > cheapestKnown.getValue(node.state)) continue // found a cheaper way meanwhile
            if (positions.allInShelters(node.state)) return node.instructions

            for (direction in DIRECTIONS.indices) {
                val next = positions.moveAll(node.state, direction)
                val instructions = node.instructions + 1
                if (instructions >= (cheapestKnown[next] ?: UNREACHABLE)) continue

                val remaining = heuristic.estimate(next)
                if (remaining == UNREACHABLE) continue // from here the robots can never all reach a shelter

                cheapestKnown[next] = instructions
                queue.add(SearchNode(next, instructions, instructions + remaining))
            }
        }
        error("No way to get all robots into shelters")
    }

    private class SearchNode(val state: Long, val instructions: Int, val estimatedTotal: Int)
}
