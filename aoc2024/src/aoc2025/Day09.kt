package aoc2025

import aoc2024.allPairs
import aoc2024.size
import utils.Coordinates
import utils.Day
import utils.toCoordinates
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min

typealias Edge = Pair<Coordinates, Coordinates>
typealias Scanlines = Map<Int, List<LongRange>>

class Day09 : Day(2025, 9) {
    override fun part1(input: List<String>): Long {
        val points = input.map { it.toCoordinates() }
        return points.allPairs().maxOfOrNull { pair -> pair.area() } ?: 0L
    }

    override fun part2(input: List<String>): Long {
        val points = input.map { it.toCoordinates() }
        val edges = points.zipWithNext() + listOf(points.last() to points.first())
        val activeEdges = mutableSetOf<Edge>()
        val possibleY = points.map { it.y }.distinct().sorted()

        val scanlines = possibleY.associateWith { y ->
            activeEdges.addAll(edges.filter { min(it.first.y, it.second.y) == y })

            val lines = mutableListOf<LongRange>()
            var lastX = -1
            activeEdges.sortedBy { min(it.first.x, it.second.x) }.forEach { edge ->
                val (x1, x2) = listOf(edge.first.x, edge.second.x).sorted()
                if (lastX > -1 && lastX < x1) {
                    lines.add(lastX.toLong()..x1.toLong())
                }
                if (edge.isHorizontal()) {
                    lines.add(x1.toLong()..x2.toLong())
                }
                lastX = x2
            }
            val toRemove = activeEdges.filter { max(it.first.y, it.second.y) == y }.toSet()
            activeEdges.removeAll(toRemove)
            lines.asSequence().simplify().toList()
        }

        return points.allPairs().sortedByDescending { pair -> pair.area() }
            .first { pair ->
                pair.edges().all { edge -> scanlines.containsAllPoints(edge) }
            }
            .area()
    }

    private fun Pair<Coordinates, Coordinates>.area(): Long =
        first.minus(second).let { diff -> (diff.x.absoluteValue + 1).toLong() * (diff.y.absoluteValue + 1) }

    private fun Scanlines.contains(c: Coordinates): Boolean =
        (this[c.y] ?: emptyList()).any { it.contains(c.x.toLong()) }

    private fun Edge.isHorizontal() = first.y == second.y

    private fun Scanlines.containsAllPoints(edge: Edge): Boolean {
        return if (edge.isHorizontal()) {
            val line = this[edge.first.y]!!
            val size = line.sumOf { it.size() }
            val edgeSize = (line.asSequence() + sequenceOf(edge.first.x.toLong()..edge.second.x.toLong())).simplify().sumOf { it.size() }
            size == edgeSize
        } else {
            edge.first.lineTo(edge.second).all { !this.containsKey(it.y) || this.contains(it) }
        }
    }

    private fun Pair<Coordinates, Coordinates>.edges(): List<Edge> {
        val minX = minOf(first.x, second.x)
        val maxX = maxOf(first.x, second.x)
        val minY = minOf(first.y, second.y)
        val maxY = maxOf(first.y, second.y)
        val tl = Coordinates(minX, minY)
        val br = Coordinates(maxX, maxY)
        val bl = Coordinates(minX, maxY)
        val tr = Coordinates(maxX, minY)
        return listOf(tl to tr, bl to br, tr to br, bl to tl)
    }
}

fun main() {
    val day = Day09()
    val testInput = """
7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 50L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
