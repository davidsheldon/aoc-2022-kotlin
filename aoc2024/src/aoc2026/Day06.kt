package aoc2026

import aoc2024.parsedBy
import utils.Coordinates
import utils.Day
import utils.mazes.MazeToTarget

fun <T> intersectAll(sets: Iterable<Set<T>>): Set<T> {
    return sets.reduce { acc, next -> acc intersect next }
}
class Day06 : Day(2026, 6) {

    val parseRow = Regex("""(\d+)-((\d+,?)+)""")
    data class LightNet(val nodes: Set<Int>, val links: Map<Int, Set<Int>>)

    fun List<String>.parseLinks(): LightNet {
        val links = mutableMapOf<Int, MutableSet<Int>>()
        parsedBy(parseRow).forEach{ match ->
            val (a, b) = match.destructured
            val endA = a.toInt()
            links.putIfAbsent(endA, mutableSetOf())
            b.split(",").map { it.toInt() }.forEach { endB ->
                links.putIfAbsent(endB, mutableSetOf())
                links[endA]!!.add(endB)
                links[endB]!!.add(endA)
            }
        }

        return LightNet(links.keys, links.mapValues { it.value.toSet() }.toMap())
    }

    override fun part1(input: List<String>): Long {
        val net = input.parseLinks()

        val corners = net.links.filterValues { it.size == 2 }.keys
        // Middle is the same distance from all corners
        println("Corners: $corners")
        val maps = corners.associateWith { corner -> MazeToTarget(corner) { net.links[it]!! } }

        val cornerDistances = corners.first().let { c -> corners.associateWith { d -> maps[c]!!.distances[d]!!  } }
        val dist = cornerDistances.values.sorted()
        println("Size ${dist[1] + 1}x${dist[2] + 1}") // is it a square?

        val sets = corners.map { c -> maps[c]!!.distances.filterValues { it == dist[3] / 2 }.keys }
        val intersected = intersectAll(sets)

        return intersected.first().toLong()
    }

    override fun part2(input: List<String>): Coordinates {
        val net = input.parseLinks()

        val corners = net.links.filterValues { it.size == 2 }.keys
        val edges = net.links.filterValues { it.size == 3 }.keys
        // Middle is the same distance from all corners
        println("Corners: $corners")
        val maps = corners.associateWith { corner -> MazeToTarget(corner) { net.links[it]!! } }

        val cornerDistances = corners.first().let { c -> corners.associateWith { d -> maps[c]!!.distances[d]!!  } }
        val dist = cornerDistances.values.sorted()
        val xmax = dist[1]
        val ymax = dist[2]
        println("Size ${xmax + 1}x${ymax + 1}")
        val cornersByDistance = cornerDistances.keys.sortedBy { cornerDistances[it]!! }

        // Given tl in the top left, tr in the top right, and bl in the bottom left, find the coordinates of point A
        // We're not 0 based. so this doesn't work, 101
        val expectedPositions = mapOf(
            1 to Coordinates(47, 30),
            2 to Coordinates(29, 59),
            3 to Coordinates(56, 35),
            )
        val expectedDistances = expectedPositions.map { (k,v) -> k to v.x + v.y}.toMap()
        //println(expectedDistances)
        maps.forEach { (c, maze) ->
            // println(expectedDistances.keys.associateWith { maze.distances[it] })
            val diffs = expectedDistances.keys.associateWith { expectedDistances[it]!! - maze.distances[it]!! }
            fun coordinates(point: Int, adjacent: Int): Coordinates = coordinatesFromDistances(
                xmax, ymax,
                maze.distances[point]!!, maps[adjacent]!!.distances[point]!!
            )

            fun printCoords(point: Int, ad1: Int, ad2: Int) {
                val pos1 = coordinates(point, ad1)
                println(
                    "$pos1, ${expectedPositions[point]!! - pos1}"
                )
                val pos2 =
                    coordinates(point, ad2)
                println(
                    "$pos2, ${expectedPositions[point]!! - pos2}"
                )
            }

            if (diffs.values.distinct().size == 1) {
                // We have the right corner for the TL
                // Find coordinates for 1, find where it needs to be translates,
                // then find coordinates for 2026,
                // There's 2 corners X away (the other is 2X away), these are candidates for BL
                // or just negate teh index into the sorted distances
                //val opposite = cornersByDistance[cornersByDistance.size - (cornersByDistance.indexOf(c) - 1)]
                val adjacent = when(cornersByDistance.indexOf(c)) {
                    0,3 -> listOf(1,2)
                    1,2 -> listOf(0,3)
                    else -> error("not 4 corners")
                }.map { cornersByDistance[it] }

                adjacent.map {ad -> ad to (1..3)
                    .map { point -> expectedPositions[point]!! - coordinates(point, ad) }
                    .distinct()
                }.first {it.second.size == 1}.let { (ad, cs) ->
                    val offset = cs[0]
                    println("Offset: $offset")
                    val coord2026 = coordinates(2026, ad) + cs[0]
                    println("2026: $coord2026")
                    println("Check point 1: ${coordinates(1, ad) + cs[0]}")
                    return coord2026
                }
//
//                printCoords(1, adjacent[0], adjacent[1])
//                printCoords(2, adjacent[0], adjacent[1])
//                printCoords(3, adjacent[0], adjacent[1])
            //    printCoords(2026, adjacent[0], adjacent[1])

            }
            println(maze.distances[2026])
        }




        return Coordinates(-1,-1)
    }

    fun coordinatesFromDistances(
        width: Int, height: Int,
        tlDistance: Int,
        blDistance: Int
    ): Coordinates {
        // The distance from the tl + bl = height + 2 * x
        // x = (tl + bl - height)/2
        val x = (tlDistance + blDistance - height)/2
        val y = tlDistance - x
        return Coordinates(x, y)
    }


}

fun main() {
    val day = Day06()
    val testInput = """
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 6L)
//    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
