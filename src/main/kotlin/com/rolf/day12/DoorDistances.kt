package com.rolf.day12

import com.rolf.util.Direction

class DoorDistances(private val steps: Array<LongArray>) {

    fun stepsBetween(from: Direction, to: Direction): Long = steps[from.ordinal][to.ordinal]

    companion object {
        const val UNREACHABLE = Long.MAX_VALUE

        fun build(stepsBetween: (from: Direction, to: Direction) -> Long): DoorDistances {
            val sides = Direction.entries
            return DoorDistances(Array(sides.size) { from ->
                LongArray(sides.size) { to -> stepsBetween(sides[from], sides[to]) }
            })
        }

        fun ofMundaneRoom(room: Room): DoorDistances = build { from, to ->
            if (from == to) 0 else room.distances[from to to] ?: UNREACHABLE
        }
    }
}
