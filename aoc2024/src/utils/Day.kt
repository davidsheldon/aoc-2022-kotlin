package utils

import kotlin.time.measureTimedValue

abstract class Day(val year: Int, val day: Int) {

    abstract fun part1(input: List<String>): Any
    abstract fun part2(input: List<String>): Any

    fun run() {
        val input = InputUtils.downloadAndGetLines(year, day).toList()

        println("--- Day $day ($year) ---")

        val p1 = measureTimedValue { part1(input) }
        println("Part 1: ${p1.value} (${p1.duration})")

        val p2 = measureTimedValue { part2(input) }
        println("Part 2: ${p2.value} (${p2.duration})")
    }
}
