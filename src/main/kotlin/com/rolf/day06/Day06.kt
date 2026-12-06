package com.rolf.day06

import com.rolf.Day
import com.rolf.util.*

fun main() {
    Solve().run()
}

class Solve : Day() {
    override fun solve1(lines: List<String>, test: Boolean) {
        val graph = getGraph(lines)
        val (topLeftCorner, topRightCorner, bottomLeftCorner, bottomRightCorner) = getCorners(graph)

        // Take the center of left path
        val (leftPath, _) = graph.shortestPathAndWeight(topLeftCorner, bottomLeftCorner)
        val leftCenter = leftPath[leftPath.size / 2]
        // Take the center of the right path
        val (rightPath, _) = graph.shortestPathAndWeight(topRightCorner, bottomRightCorner)
        val rightCenter = rightPath[rightPath.size / 2]

        // Take the path from the left to the right center points
        val (centerPath, _) = graph.shortestPathAndWeight(leftCenter, rightCenter)

        // The center of this path should be the center of the grid
        println(centerPath[centerPath.size / 2])
    }

    override fun solve2(lines: List<String>, test: Boolean) {
        val graph = getGraph(lines)
        val corners = getCorners(graph)
        val (topLeftCorner, topRightCorner, bottomLeftCorner, bottomRightCorner) = corners
        val edgeLength = getEdgeLength(graph, corners.toSet())

        // Build the grid
        val grid = MatrixString.buildDefault(edgeLength, edgeLength, ".")

        val (leftPath, _) = graph.shortestPathAndWeight(topLeftCorner, bottomLeftCorner)
        val (rightPath, _) = graph.shortestPathAndWeight(topRightCorner, bottomRightCorner)
        for (row in leftPath.indices) {
            val (path, _) = graph.shortestPathAndWeight(leftPath[row], rightPath[row])
            for ((index, value) in path.withIndex()) {
                grid.set(index, row, value)
            }
        }

        var iteration = 0
        while (true) {
            // Calibrate to point 1:
            // test: (11,20)
            // real: (47,30)
            val expected1X = if (test) 11 else 47
            val expected1Y = if (test) 20 else 30
            val point1 = grid.find("1").first()
            val deltaX = expected1X - point1.x
            val deltaY = expected1Y - point1.y

            // Point 2:
            // test: 10,22
            // real: 29,59
            val expected2X = if (test) 10 else 29
            val expected2Y = if (test) 22 else 59

            val point2 = grid.find("2").first()
            val point2Expected = Point(point2.x + deltaX, point2.y + deltaY)
            if (point2Expected.x == expected2X && point2Expected.y == expected2Y) {
                val point2026 = grid.find("2026").first()
                println("${point2026.x + deltaX},${point2026.y + deltaY}")
                break
            }

            // Rotate the grid
            iteration++
            if (iteration % 4 == 0) grid.flip()
            else grid.rotateRight()
        }
    }

    private fun getGraph(lines: List<String>): Graph<String> {
        val graph = Graph<String>()
        lines.forEach { line ->
            val (from, tos) = line.split("-")
            graph.addVertex(Vertex(from))
            val to = tos.split(",")
            for (t in to) {
                graph.addVertex(Vertex(t))
                graph.addEdge(from, t, edgeType = EdgeType.UNDIRECTED)
            }
        }
        return graph
    }

    private fun getCorners(graph: Graph<String>): List<String> {
        val corners = findCorners(graph)
        val edgeLength = getEdgeLength(graph, corners)

        // Find 2 corners that are `edgeLength` apart and see this as the left edge:
        val leftCorners = mutableSetOf<String>()
        for (cornerA in corners) {
            for (cornerB in corners) {
                if (leftCorners.isEmpty()) {
                    val (path, _) = graph.shortestPathAndWeight(cornerA, cornerB)
                    if (path.size == edgeLength) {
                        leftCorners.add(cornerA)
                        leftCorners.add(cornerB)
                    }
                }
            }
        }
        val rightCorners = corners - leftCorners

        val topCorners = mutableListOf<String>()
        for (leftCorner in leftCorners) {
            for (rightCorner in rightCorners) {
                if (topCorners.isEmpty()) {
                    val (path, _) = graph.shortestPathAndWeight(leftCorner, rightCorner)
                    if (path.size == edgeLength) {
                        topCorners.add(leftCorner)
                        topCorners.add(rightCorner)
                    }
                }
            }
        }
        val topLeftCorner = topCorners.intersect(leftCorners).first()
        val topRightCorner = topCorners.intersect(rightCorners).first()
        val bottomLeftCorner = (leftCorners - topLeftCorner).first()
        val bottomRightCorner = (rightCorners - topRightCorner).first()

        return listOf(topLeftCorner, topRightCorner, bottomLeftCorner, bottomRightCorner)
    }

    private fun getEdgeLength(graph: Graph<String>, corners: Set<String>): Int {
        // What is the distance from corner to corner
        var shortestLength = Int.MAX_VALUE
        for (cornerA in corners) {
            for (cornerB in corners) {
                if (cornerA != cornerB) {
                    val (path, _) = graph.shortestPathAndWeight(cornerA, cornerB)
                    shortestLength = minOf(shortestLength, path.size)
                }
            }
        }
        return shortestLength
    }

    private fun findCorners(graph: Graph<String>): Set<String> {
        val corners = mutableSetOf<String>()
        for (vertex in graph.vertices()) {
            val neighbours = graph.neighbours(vertex.id)
            // Corners are the ones with only 2 connections
            if (neighbours.size == 2) {
                corners.add(vertex.id)
            }
        }
        return corners
    }
}
