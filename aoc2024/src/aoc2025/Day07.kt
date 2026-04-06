package aoc2025

import utils.ArrayAsSurface
import utils.Day

class Day07 : Day(2025, 7) {
    override fun part1(input: List<String>): Long {
        val manifold = ArrayAsSurface(input)
        val start = manifold.find('S')

        var beams = setOf(start.x)
        var splits = 0L
        ((start.y + 1)..<manifold.getHeight())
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
        ((start.y + 1)..<manifold.getHeight())
            .map { input[it] }
            .forEach { row ->
                val splitters = beams.filterKeys { row[it] == '^' }
                val newBeams = beams.toMutableMap()
                newBeams -= splitters.keys.toSet()

                for (split in splitters) {
                    newBeams.compute(split.key - 1) { _, v -> (v ?: 0) + split.value }
                    newBeams.compute(split.key + 1) { _, v -> (v ?: 0) + split.value }
                }
                beams = newBeams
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
