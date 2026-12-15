package com.rolf.day12

import com.rolf.util.Direction
import java.util.*

class RoomGraph(
    private val template: List<String>,
    private val roomDistances: Map<String, DoorDistances>,
) {
    private val size = template.size
    private val doorsPerRoom = Direction.entries.size
    private val nodeCount = size * size * doorsPerRoom

    private fun node(row: Int, col: Int, door: Direction): Int = (row * size + col) * doorsPerRoom + door.ordinal

    fun summarise(): DoorDistances {
        val distancesPerStart = Direction.entries.associateWith { shortestDistancesFrom(listOf(middleDoorNode(it))) }
        return DoorDistances.build { from, to -> distancesPerStart.getValue(from)[middleDoorNode(to)] }
    }

    fun fewestStepsLeftToRight(): Long {
        val entrances = (0 until size).map { row -> node(row, 0, Direction.WEST) }
        val exits = (0 until size).map { row -> node(row, size - 1, Direction.EAST) }
        val distances = shortestDistancesFrom(entrances)
        return exits.minOf { distances[it] }
    }

    private fun middleDoorNode(side: Direction): Int {
        val middle = size / 2
        return when (side) {
            Direction.NORTH -> node(0, middle, side)
            Direction.SOUTH -> node(size - 1, middle, side)
            Direction.WEST -> node(middle, 0, side)
            Direction.EAST -> node(middle, size - 1, side)
        }
    }

    private class QueueEntry(val node: Int, val distance: Long) : Comparable<QueueEntry> {
        override fun compareTo(other: QueueEntry): Int = distance.compareTo(other.distance)
    }

    private fun shortestDistancesFrom(startNodes: Collection<Int>): LongArray {
        val distance = LongArray(nodeCount) { DoorDistances.UNREACHABLE }
        val queue = PriorityQueue<QueueEntry>()

        fun offer(node: Int, newDistance: Long) {
            if (newDistance < distance[node]) {
                distance[node] = newDistance
                queue.add(QueueEntry(node, newDistance))
            }
        }

        startNodes.forEach { offer(it, 0) }

        while (queue.isNotEmpty()) {
            val (node, distanceSoFar) = queue.poll().let { it.node to it.distance }
            if (distanceSoFar > distance[node]) continue // outdated queue entry

            val room = node / doorsPerRoom
            val row = room / size
            val col = room % size
            val door = Direction.entries[node % doorsPerRoom]

            // Hop to the other doors of this room.
            val distances = roomDistances.getValue(template[row][col].toString())
            for (otherDoor in Direction.entries) {
                val steps = distances.stepsBetween(door, otherDoor)
                if (otherDoor != door && steps != DoorDistances.UNREACHABLE) {
                    offer(node(row, col, otherDoor), distanceSoFar + steps)
                }
            }

            // Step through this door into the neighbouring room, if there is one.
            val (neighbourRow, neighbourCol) = when (door) {
                Direction.NORTH -> row - 1 to col
                Direction.SOUTH -> row + 1 to col
                Direction.WEST -> row to col - 1
                Direction.EAST -> row to col + 1
            }
            if (neighbourRow in 0 until size && neighbourCol in 0 until size) {
                offer(node(neighbourRow, neighbourCol, door.opposite()), distanceSoFar + 1)
            }
        }
        return distance
    }
}
