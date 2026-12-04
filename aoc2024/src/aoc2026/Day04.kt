package aoc2026

import utils.ArrayAsSurface
import utils.Coordinates
import utils.Day
import kotlin.math.max
import kotlin.math.min

class Day04 : Day(2026, 4) {
    override fun part1(input: List<String>): Long {

     return input.sumOf { lengthForBarcode(it).toLong() }
    }

    fun lengthForBarcode(code: String): Int {
        val colors = code.indices.groupBy { code[it] }.filterKeys { it != '?' }
        val minLength = max(1, colors.size)
        println("Minimum length: $minLength")
        var length = minLength
        while(length < code.length) {
            if (isPossible(code, length)) {
                return length
            }
            length++
        }
        return length
    }

    fun isPossible(code: String, length: Int): Boolean {
        val pattern = code.subSequence(0, length).toString().toCharArray()
        val padded = code.padEnd(code.length + (length - code.length % length) % length , '?')
        for(compare in padded.chunkedSequence(length)) {
            // Compare pattern and compare 1 character at a time.
            for (n in compare.indices) {
                if (pattern[n] != compare[n]) {
                    when {
                        // if compare[n] is ? then anything is allowed.
                        compare[n] == '?' -> {}
                        // if pattern[n] = ? and compare[n] is not then set pattern[n] to compare[n]
                        pattern[n] == '?' -> {
                            pattern[n] = compare[n]
                        }
                        // if pattern[n] != compare[n] then return false.
                        else -> return false
                    }
                }
            }
        }
        println("Pattern is ${String(pattern)}")
        return true
    }

    override fun part2(input: List<String>): Long {
        return lengthForBarcode(input.joinToString("")).toLong()
    }

}

fun main() {
    val day = Day04()
    val testInput = """
rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 16L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
