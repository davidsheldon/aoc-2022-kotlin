package aoc2025

import utils.Day

class Day01 : Day(2025, 1) {

    private fun positions(input: List<String>): List<Int> {
        val seq = input.runningFold(50) { pos, op ->
            val multiple = if (op[0] == 'L') {
                -1
            } else {
                1
            }
            val move = op.substring(1).toInt() * multiple
            (pos + move) % 100
        }
        return seq
    }

    override fun part1(input: List<String>): Long {
        val seq = positions(input)
        return seq.count { it == 0 }.toLong()
    }

    override fun part2(input: List<String>): Long {
        var zeroCount = 0
        input.fold(50) { pos, op ->
            val multiple = if (op[0] == 'L') -1 else 1
            val distance = op.substring(1).toInt()
            val move = distance * multiple

            val slowcount = generateSequence { multiple }.take(distance).runningFold(pos) { p, m -> (p + m) % 100 }.drop(1).count { it == 0 }
            zeroCount += slowcount
            (pos + move) % 100
        }
        return zeroCount.toLong()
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
