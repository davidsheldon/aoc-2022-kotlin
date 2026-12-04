package aoc2025

import aoc2024.covers
import aoc2024.intersects
import aoc2024.size
import aoc2024.toBlocksOfLines
import utils.Day

class Day05 : Day(2025, 5) {
    override fun part1(input: List<String>): Long {
        val blocks = input.toBlocksOfLines().toList()
        if (blocks.size < 2) return 0L
        val (ranges, ingredients) = blocks

        val fresh = ranges.map { it.toLongRange() }
        return ingredients.map { it.toLong() }.count { i -> fresh.any { r -> r.contains(i) } }.toLong()
    }

    override fun part2(input: List<String>): Long {
        val fresh = input.toBlocksOfLines().first().map { it.toLongRange() }
        return fresh.asSequence().simplify().sumOf { it.size() }
    }
}

fun Sequence<LongRange>.simplify(): Sequence<LongRange> = sequence {
    val i = sortedBy { it.first }.iterator()
    if (!i.hasNext()) return@sequence
    var current = i.next()
    while (i.hasNext()) {
        val next = i.next()
        when {
            current covers next -> continue
            current intersects next -> current = current.first..next.last
            else -> {
                yield(current)
                current = next
            }
        }
    }
    yield(current)
}

fun main() {
    val day = Day05()
    val testInput = """
3-5
10-14
16-20
12-18

1
5
8
11
17
32""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 3L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
