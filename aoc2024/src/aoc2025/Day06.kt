package aoc2025

import aoc2024.product
import utils.Day

class Day06 : Day(2025, 6) {
    override fun part1(input: List<String>): Long {
        return doOctoMath(input) {
            it.map { it.trim().toLong() }
        }
    }

    override fun part2(input: List<String>): Long {
        return doOctoMath(input) {
            it.rotate().map { it.trim().toLong() }
        }
    }

    private fun split(input: List<String>): List<List<String>> {
        val emptyColumns = listOf(-1) + input.first().indices.filter { i ->
            input.all { it[i] == ' ' }
        } + listOf(input.first().length)
        return emptyColumns.zipWithNext().map { (s, e) ->
            input.map { it.substring(s + 1, e) }
        }
    }

    private fun doOctoMath(input: List<String>, numCreator: (List<String>) -> List<Long>): Long {
        val sums = split(input)
        return sums.sumOf { sum ->
            val operator = sum.last()
            val numbers = numCreator(sum.dropLast(1))
            when (operator.trim()) {
                "*" -> numbers.product()
                "+" -> numbers.sum()
                else -> error("Unknown operator $operator")
            }
        }
    }

    private fun List<String>.rotate(): List<String> = first().indices.map { i -> this.map { it[i] }.toCharArray().concatToString() }
}

fun main() {
    val day = Day06()
    val testInput = """
123 328  51 64 
 45 64  387 23 
  6 98  215 314
*   +   *   +  """.trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 4277556L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
