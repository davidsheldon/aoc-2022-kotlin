package aoc2026

import aoc2024.ParseRule
import utils.Day

interface Op {
    fun apply(n: Long): Long
}

data class Number(val num: Int) : Op {
    override fun apply(n: Long): Long = (n * 10) + num
}
data class Mul(val num: Int) : Op {
    override fun apply(n: Long): Long = n * num
}
data class Div(val num: Int) : Op {
    override fun apply(n: Long): Long = (n / num)
}
data class Convert(val from: Char, val to: Char) : Op {
    override fun apply(n: Long): Long = n.toString(10).replace(from, to).toLong()
}
data object Oct: Op {
    override fun apply(n: Long): Long = n.toString(8).toLong(10)
}
data object Bksp: Op {
    override fun apply(n: Long): Long = n / 10
}

fun String.asOp(): Op {
    if (!startsWith('[') || !endsWith(']')) {
        error("Invalid op: $this")
    }
    val instruction = substring(1, length-1)
    return when {
        instruction == "oct" -> Oct
        instruction == "bksp" -> Bksp
        instruction[0] == '*' && instruction[1].isDigit()  -> Mul(instruction.drop(1).toInt())
        instruction[0] == '/'  && instruction[1].isDigit() -> Div(instruction.drop(1).toInt())
        instruction.length == 1 && instruction[0].isDigit() -> Number(instruction.toInt())
        instruction.substring(1,3) == "->" && instruction[0].isDigit() && instruction[3].isDigit() -> Convert(instruction[0], instruction[3])
        else -> error("Invalid op: $this")
    }

}

class Day05 : Day(2026, 5) {
    override fun part1(input: List<String>): Long {
        val ops = parseOps(input)
        val reached = dfs(ops) { step, _ -> step >= 3 }
        return reached.sum()
    }

    override fun part2(input: List<String>): Long {
        val ops = parseOps(input)
        val reached = dfs(ops) { _, frontier -> frontier.isEmpty()}
        return reached.sum()
    }

    private fun dfs(ops: List<Op>, shouldEnd: (Int, List<Long>) -> Boolean): MutableSet<Long> {
        val targets = mutableMapOf(0L to 0)
        var step = 0
        while (true) {
            val newKeys = targets.filterValues { it == step }.keys.toList()

            if (shouldEnd(step, newKeys)) break
            newKeys.forEach { target ->
                ops.forEach { op ->
                    val out = op.apply(target)
                    if (out < 10_000) {
                        targets.putIfAbsent(out, step + 1)
                    }
                }
            }

            step++
        }

        val reached = targets.keys
        return reached
    }

    private fun parseOps(input: List<String>) = input[0].split(" ").map { it.asOp() }

}

fun main() {
    val day = Day05()
    val testInput = listOf("[9] [*9] [/2] [1->9] [oct] [bksp]")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 4268L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
