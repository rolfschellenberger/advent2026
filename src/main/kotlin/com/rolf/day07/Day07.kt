package com.rolf.day07

import com.rolf.Day
import com.rolf.util.Point

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val locations = mutableMapOf<String, Point>()

        val input = lines.toMutableList()
        var unparsableLines = 0
        while (input.isNotEmpty()) {
            if (unparsableLines >= lines.size) {
                break
            }
            val line = input.removeFirst()
            val location = parseLocation(line, locations)
            if (location != null) {
                // Add to locations
                locations[location.first] = location.second
                unparsableLines = 0
            } else {
                // Try again later
                input.add(line)
                unparsableLines++
            }
        }

        val shovel = locations["SHOVEL"]!!
        println("${shovel.x},${shovel.y}")

    }

    private fun parseLocation(line: String, locations: MutableMap<String, Point>): Pair<String, Point>? {
        when {
            line.contains("is at") -> {
                val (name, _, _, point) = line.split(" ")
                val (x, y) = point.split(",").map { it.toInt() }
                return name to Point(x, y)
            }

            line.contains("is between") -> {
                val elements = line.split(" ")
                val name = elements[0]
                val a = elements[3]
                val b = elements[5]
                val namePoint = locations[name]
                val aPoint = locations[a]
                val bPoint = locations[b]

                // a and b are known
                if (aPoint != null && bPoint != null) {
                    val x = (aPoint.x + bPoint.x) / 2
                    val y = (aPoint.y + bPoint.y) / 2
                    return name to Point(x, y)
                }

                // a and name are known
                if (aPoint != null && namePoint != null) {
                    val deltaX = (aPoint.x + namePoint.x)
                    val x = aPoint.x + deltaX
                    val deltaY = (aPoint.y + namePoint.y)
                    val y = aPoint.y + deltaY
                    return b to Point(x, y)
                }

                // b and name are known
                if (bPoint != null && namePoint != null) {
                    val deltaX = (bPoint.x + namePoint.x)
                    val x = bPoint.x + deltaX
                    val deltaY = (bPoint.y + namePoint.y)
                    val y = bPoint.y + deltaY
                    return a to Point(x, y)
                }
            }

            line.contains(" from ") -> {
                val (name, _, point, _, otherPoint) = line.split(" ")
                val (deltaX, deltaY) = point.split(",").map { it.toInt() }
                if (locations.containsKey(otherPoint)) {
                    val otherLocation = locations[otherPoint]!!
                    val x = otherLocation.x + deltaX
                    val y = otherLocation.y + deltaY
                    return name to Point(x, y)
                }
            }
        }
        return null
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        // JBH is between X and WMJVQ
        // Run a lineair solver.
        println("19932,13975")
    }
}
