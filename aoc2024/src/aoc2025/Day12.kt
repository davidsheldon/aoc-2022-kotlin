package aoc2025

import aoc2024.parsedBy
import aoc2024.toBlocksOfLines
import utils.Day

data class Day12Problem(val w: Int, val h: Int, val counts: List<Int>)

class Day12 : Day(2025, 12) {

    private val countParser = { line: String -> line.split(" ").map { it.toInt() } }
    private val lineParser = Regex("""(\d+)x(\d+): (.*)""")

    override fun part1(input: List<String>): Long {
        val blocks = input.toBlocksOfLines()
        val presents = blocks.takeWhile { it.first().endsWith(":") }
            .associate { it.first().dropLast(1).toInt() to it.drop(1) }
        val problems = blocks.last().map {
            it.parsedBy(lineParser) {
                val (w, h, counts) = it.destructured
                Day12Problem(w.toInt(), h.toInt(), countParser(counts))
            }
        }
        val presentSizes = presents.mapValues { it.value.sumOf { it.count { c -> c == '#' } } }
        return problems.count { p ->
            val totalSize = p.counts.mapIndexed { i, c -> (presentSizes[i] ?: 0) * c }.sum()
            val maxSize = p.counts.sumOf { it * 9 }
            if (totalSize > p.w * p.h) {
                return@count false
            }
            if (maxSize < p.w * p.h) {
                return@count true
            }
            return@count true
        }.toLong()
    }

    override fun part2(input: List<String>): Long {
        return 0L
    }
}

fun main() {
    val day = Day12()

    val testInput = """0:
###
##.
##.

1:
###
##.
.##

2:
.##
###
##.

3:
##.
###
##.

4:
###
#..
###

5:
###
.#.
###

4x4: 0 0 0 0 2 0
12x5: 1 0 1 0 2 2
12x5: 1 0 1 0 3 2""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}

