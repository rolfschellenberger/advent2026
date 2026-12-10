package com.rolf.day10

/**
 * Stores the cell of every robot together in one Long, a few bits per robot.
 * That keeps the millions of states in the search small and cheap to compare.
 */
class RobotPositions(private val areas: List<RobotArea>) {
    private val bitsPerRobot = bitsNeededFor(areas.maxOf { it.size })
    private val robotMask = (1L shl bitsPerRobot) - 1

    init {
        require(bitsPerRobot * areas.size <= Long.SIZE_BITS) { "Too many robots to store in one Long" }
    }

    fun start(): Long {
        return pack(areas.map { 0 })
    }

    fun cellOf(positions: Long, robot: Int): Int {
        return ((positions ushr (robot * bitsPerRobot)) and robotMask).toInt()
    }

    fun allInShelters(positions: Long): Boolean {
        return areas.indices.all { robot -> areas[robot].isShelter(cellOf(positions, robot)) }
    }

    // Every robot gets the same instruction.
    fun moveAll(positions: Long, direction: Int): Long {
        return pack(areas.indices.map { robot -> areas[robot].move(cellOf(positions, robot), direction) })
    }

    private fun pack(cells: List<Int>): Long {
        return cells.withIndex().sumOf { (robot, cell) -> cell.toLong() shl (robot * bitsPerRobot) }
    }

    private fun bitsNeededFor(cellCount: Int): Int {
        return maxOf(1, Int.SIZE_BITS - Integer.numberOfLeadingZeros(cellCount - 1))
    }
}
