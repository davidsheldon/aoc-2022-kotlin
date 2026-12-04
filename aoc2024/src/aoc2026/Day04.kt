package aoc2026

import utils.Day
import kotlin.math.max

class Day04 : Day(2026, 4) {
    override fun part1(input: List<String>): Long {

     return input.sumOf { lengthForBarcode(it).toLong() }
    }

    fun lengthForBarcode(code: String): Int {
        val colors = code.toCharArray().distinct().filter { it != '?' }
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

    fun isPossible(barcode: String, prefixLength: Int): Boolean {
        val pattern = barcode.subSequence(0, prefixLength).toString().toCharArray()
        for(compare in barcode.chunkedSequence(prefixLength)) {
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
