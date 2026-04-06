package aoc2025

import utils.Day

class Day03 : Day(2025, 3) {
    override fun part1(input: List<String>): Long {
        return input.sumOf { joltage(it).toLong() }
    }

    override fun part2(input: List<String>): Long {
        return input.sumOf { bigJoltage(it, 12).toLong() }
    }

    private fun joltage(bank: String): Int {
        val first = bank.dropLast(1).max()
        val firstPos = bank.indexOf(first)
        val last = bank.substring(firstPos + 1).max()
        return "$first$last".toInt()
    }

    private fun bigJoltage(bank: String, digits: Int): String {
        if (digits == 2) return joltage(bank).toString()
        val first = bank.dropLast(digits - 1).max()
        val firstPos = bank.indexOf(first)
        val last = bank.substring(firstPos + 1)
        return "$first${bigJoltage(last, digits - 1)}"
    }
}

fun main() {
    val day = Day03()
    val testInput = """
987654321111111
811111111111119
234234234234278
818181911112111""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 357L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}

