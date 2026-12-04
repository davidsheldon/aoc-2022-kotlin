package aoc2025

import utils.ArrayAsSurface
import utils.Day

class Day07 : Day(2025, 7) {
    override fun part1(input: List<String>): Long {
        val manifold = ArrayAsSurface(input)
        val start = manifold.find('S')

        var beams = setOf(start.x)
        var splits = 0L
        ((start.y + 1)..<manifold.height)
            .map { input[it] }
            .forEach { row ->
                val splitters = beams.filter { row[it] == '^' }.toSet()
                splits += splitters.size
                beams = (beams - splitters) +
                        (splitters.map { it - 1 }) +
                        (splitters.map { it + 1 })
            }
        return splits
    }

    override fun part2(input: List<String>): Long {
        val manifold = ArrayAsSurface(input)
        val start = manifold.find('S')

        var beams = mapOf(start.x to 1L)
        input.drop(start.y + 1).forEach { row ->
            val nextBeams = mutableMapOf<Int, Long>()
            beams.forEach { (x, count) ->
                if (row[x] == '^') {
                    nextBeams.merge(x - 1, count, Long::plus)
                    nextBeams.merge(x + 1, count, Long::plus)
                } else {
                    nextBeams.merge(x, count, Long::plus)
                }
            }
            beams = nextBeams
        }
        return beams.values.sum()
    }
}

fun main() {
    val day = Day07()
    val testInput = """
.......S.......
...............
.......^.......
...............
......^.^......
...............
.....^.^.^.....
...............
....^.^...^....
...............
...^.^...^.^...
...............
..^...^.....^..
...............
.^.^.^.^.^...^.
...............""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 21L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
