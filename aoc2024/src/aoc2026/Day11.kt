package aoc2026

import aoc2024.parsedBy
import utils.Day

class Day11 : Day(2026, 11) {
    override fun part1(input: List<String>): Long {
        val acc = input.fold(2026L) { acc, line ->
            val (left, op, value, ifClause, comp, operand) = line.parsedBy("acc = (\\S+) ([-+]) (\\S+)( if acc ([<>]) (\\S+))?".toRegex()) {it.destructured}
            if (ifClause != "" && (comp == "<" && operand.toLong() <= acc) || (comp == ">" && operand.toLong() >= acc)) {
                acc
            } else when(op) {
                "-" -> left.toLong() - acc
                "+" -> acc + value.toLong()
                else -> error("Unknown op: $op")
            }
        }
        return acc
    }

    override fun part2(input: List<String>): Long {
        return -1
    }
}

fun main() {
    val day = Day11()
    val testInput = """acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 3545L)

    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
