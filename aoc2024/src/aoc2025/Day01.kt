package aoc2025

import utils.Day

class Day01 : Day(2025, 1) {

    private fun positions(input: List<String>): List<Int> =
        input.runningFold(50) { pos, op ->
            val move = op.substring(1).toInt() * if (op[0] == 'L') -1 else 1
            (pos + move).mod(100)
        }

    override fun part1(input: List<String>): Long = positions(input).count { it == 0 }.toLong()

    override fun part2(input: List<String>): Long {
        var zeroCount = 0L
        input.fold(50) { pos, op ->
            val direction = if (op[0] == 'L') -1 else 1
            val distance = op.substring(1).toInt()

            (1..distance).forEach { step ->
                if ((pos + step * direction).mod(100) == 0) {
                    zeroCount++
                }
            }
            (pos + distance * direction).mod(100)
        }
        return zeroCount
    }
}

fun main() {
    val day = Day01()

    val testInput = """
L68
L30
R48
L5
R60
L55
L1
L99
R14
L82""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 3L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
