package com.rolf.day10

const val UNREACHABLE = Int.MAX_VALUE

/**
 * Lower bound for the number of instructions still needed to get all robots into shelters.
 *
 * For every pair of robots we know exactly how many instructions that pair alone needs.
 * All robots together need at least as many as the most demanding pair.
 */
class PairHeuristic(private val areas: List<RobotArea>, private val positions: RobotPositions) {
    private val pairs: List<RobotPair> = areas.indices.flatMap { first ->
        (first + 1 until areas.size).map { second -> RobotPair(first, second, areas[first], areas[second]) }
    }

    fun estimate(state: Long): Int {
        return pairs.maxOfOrNull { it.distance(positions.cellOf(state, it.first), positions.cellOf(state, it.second)) } ?: 0
    }
}

/**
 * Exact number of instructions needed to get two robots into shelters, from every combination of cells.
 * Found by searching backwards from the goal: both robots standing in a shelter.
 */
private class RobotPair(val first: Int, val second: Int, private val firstArea: RobotArea, private val secondArea: RobotArea) {
    private val distances = IntArray(firstArea.size * secondArea.size) { UNREACHABLE }

    init {
        searchBackwardsFromGoal()
    }

    fun distance(firstCell: Int, secondCell: Int): Int = distances[indexOf(firstCell, secondCell)]

    private fun searchBackwardsFromGoal() {
        val queue = ArrayDeque<Int>()
        for (firstCell in 0 until firstArea.size) {
            for (secondCell in 0 until secondArea.size) {
                if (firstArea.isShelter(firstCell) && secondArea.isShelter(secondCell)) {
                    distances[indexOf(firstCell, secondCell)] = 0
                    queue.add(indexOf(firstCell, secondCell))
                }
            }
        }
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val firstCell = current / secondArea.size
            val secondCell = current % secondArea.size
            for (direction in DIRECTIONS.indices) {
                for (previousFirst in firstArea.cellsLeadingTo(firstCell, direction)) {
                    for (previousSecond in secondArea.cellsLeadingTo(secondCell, direction)) {
                        val previous = indexOf(previousFirst, previousSecond)
                        if (distances[previous] == UNREACHABLE) {
                            distances[previous] = distances[current] + 1
                            queue.add(previous)
                        }
                    }
                }
            }
        }
    }

    private fun indexOf(firstCell: Int, secondCell: Int): Int = firstCell * secondArea.size + secondCell
}
