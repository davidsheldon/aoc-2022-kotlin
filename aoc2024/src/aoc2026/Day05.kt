package aoc2026

import aoc2024.ParseRule
import utils.Day
import java.text.ParseException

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
class Oct: Op {
    override fun apply(n: Long): Long = n.toString(8).toLong(10)
}
class Bksp: Op {
    override fun apply(n: Long): Long = n / 10
}
val parsers  = listOf(
    ParseRule(Regex("""\[oct]""")){ match -> Oct()},
    ParseRule(Regex("""\[bksp]""")){ match -> Bksp()},
    ParseRule(Regex("""\[(\d)]""")){ match -> Number(match.groupValues[1].toInt())},
    ParseRule(Regex("""\[\*(\d)]""")){ match -> Mul(match.groupValues[1].toInt())},
    ParseRule(Regex("""\[/(\d)]""")){ match -> Div(match.groupValues[1].toInt())},
    ParseRule(Regex("""\[(\d)->(\d)]""")){ match -> Convert(match.groupValues[1][0], match.groupValues[2][0])},
)

fun String.asOp(): Op =  parsers.firstNotNullOfOrNull { it.tryParse(this) } ?: error("Invalid op: $this")


class Day05 : Day(2026, 5) {
    override fun part1(input: List<String>): Long {
        val ops = input[0].split(" ").map { it.asOp() }
        val targets = mutableMapOf(0L to 0)
        for(i in 0 until 3) {
            targets.filterValues { it == i }.keys.forEach {
                target -> ops.forEach { op ->
                    val out = op.apply(target)
                    targets.putIfAbsent(out, i + 1)
                }
            }
        }

        println(targets)
        return targets.keys.sum()
    }



    override fun part2(input: List<String>): Long {
        val ops = input[0].split(" ").map { it.asOp() }
        val targets = mutableMapOf(0L to 0)
        var i = 0
        while (true) {
            val newKeys = targets.filterValues { it == i }.keys
            if (newKeys.isEmpty()) break
            newKeys.forEach { target ->
                ops.forEach { op ->
                    val out = op.apply(target)
                    if (out < 10_000) {
                        targets.putIfAbsent(out, i + 1)
                    }
                }
            }

            i++
        }

        return targets.keys.sum()
    }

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
