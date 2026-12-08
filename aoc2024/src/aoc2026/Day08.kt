package aoc2026

import aoc2024.DisjointSets
import aoc2024.product
import utils.Day
import utils.Point3d
import utils.toPoint3d
import java.math.BigInteger

class Day08 : Day(2026, 8) {
    override fun part1(input: List<String>): String {
        val (seed, startS, lengthS) = input.map { it.split(": ").last() }
        val start = startS.toInt()
        val length = lengthS.toInt()
        val superSecret = StringBuilder(seed)
        var step = 1
        while(superSecret.length < start + length) {
            superSecret.append(superSecret.substring(step - 1, (2 * step) - 1).reversed())
            //println(superSecret)
            //println("$step: ${superSecret.length - seed.length}")
            step += 1
        }
        return superSecret.substring(start - 1, start + length - 1).toString()
    }

    fun stepAndOffset(x: Long): Pair<Long, Long> {
        // Finds the last triangle number <= x, that's the step
        // n = floor((sqrt(8X + 1) - 1) / 2)
        val n = BigInteger.valueOf(x)
            .multiply(BigInteger.valueOf(8L))
            .add(BigInteger.ONE)
            .sqrt()
            .subtract(BigInteger.ONE)
            .divide(BigInteger.TWO)
        val triangle = n.multiply(n.add(BigInteger.ONE)).divide(BigInteger.TWO)
        return n.toLong() + 1 to x - triangle.toLong()
    }

    override fun part2(input: List<String>): String {
        val (seed, startS, lengthS) = input.map { it.split(": ").last() }
        val start = startS.toLong() + 100_000_000_000_000
        val length = lengthS.toInt()

        // Appended length after step N is n(n+1)/2
        val seedLength = seed.length


        fun charAt(index: Long): Char {
            if (index < seedLength) return seed[index.toInt()]
            val (step, offset) = stepAndOffset(index - seedLength)
            return charAt(2 * step - 2 - offset)
        }


        val password = (start until start + length).map { charAt(it - 1) }.joinToString("")
        return password
    }

}

fun main() {
    val day = Day08()
    val testInput = """
Seed: abcde
Password start: 60
Password length: 8""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == "dceacbed")
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
