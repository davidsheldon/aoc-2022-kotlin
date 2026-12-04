package aoc2026

import utils.ArrayAsSurface
import utils.Coordinates
import utils.Day
import kotlin.math.min

class Day03 : Day(2026, 3) {
    override fun part1(input: List<String>): Long {
        val map = ArrayAsSurface(input)

        val points = map.findAll { c -> c == '#' }.toSet()

        return points.sumOf { point -> squaresStartingAt(point, map, points) }
    }

    fun squaresStartingAt(coordinates: Coordinates, surface: ArrayAsSurface, points: Collection<Coordinates>): Long {
        val toConsider = min(surface.width - coordinates.x, surface.height - coordinates.y)
        return (1..toConsider).count { d ->
            points.contains(coordinates.dX(d)) &&
            points.contains(coordinates.dY(d)) &&
            points.contains(coordinates.dX(d).dY(d))

        }.toLong()
    }

    override fun part2(input: List<String>): Long {
        val map = ArrayAsSurface(input)

        val points = map.findAll { c -> c == '#' }.toSet()

        return points.sumOf { point -> unAlignedSquaresStartingAt(point, map, points) }
    }

    fun unAlignedSquaresStartingAt(coordinates: Coordinates, surface: ArrayAsSurface, points: Collection<Coordinates>): Long {
        return (0..(surface.height - coordinates.y)).sumOf { dY ->
            (1..(surface.width - coordinates.x)).count { dX ->
                val delta = Coordinates(dX, dY)
                val d2 = delta.rotate90()
                val ret = points.contains(coordinates + delta) && points.contains(coordinates + d2) &&
                        points.contains(coordinates + delta + d2)

                if (ret) {
                  //  println("$coordinates, $dX, $dY")
                }

                ret

            }.toLong()
        }
    }


}

fun main() {
    val day = Day03()
    val testInput = """
#.###
.##.#
##.##
.#.#.
.##.#""".trimIndent().split("\n")
    val testInput2 = """
#.#.#
.....
#.#.#
.....
#.#.#""".trimIndent().split("\n")
    val testInput3 = """
#####
#####
#####
#####
#####""".trimIndent().split("\n")
    val testInput4 = """
#.###
.##.#
##.##
.#.#.
.##.#""".trimIndent().split("\n")
    val testInput5 = """
#######
#######
#######
#######
#######
#######
#######""".trimIndent().split("\n")
    val testInput6 = """
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    println("Test Part 1: ${day.part1(testInput2)}")
    println("Test Part 1: ${day.part1(testInput3)}")
    check(testValue == 1L)
    println("Test Part 2: (6) ${day.part2(testInput6)}")
    println("Test Part 2: (5) ${day.part2(testInput4)}")
    println("Test Part 2: (196) ${day.part2(testInput5)}")

    day.run()
}

