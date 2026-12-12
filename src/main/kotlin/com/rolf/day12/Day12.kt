package com.rolf.day12

import com.rolf.Day
import com.rolf.util.groupLines

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val rooms = parseRooms(lines)
//        rooms.forEach { println(it) }

        println(rooms["T"])
    }

    private fun parseRooms(lines: List<String>): Map<String, Room> {
        val groups = groupLines(lines, "")
        return groups.chunked(4)
            .map { Room.parse(it) }
            .associateBy { it.id }
    }

    override fun solve2(lines: List<String>, test: Boolean) {
    }
}
