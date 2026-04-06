package aoc2025

import aoc2024.listOfNumbers
import aoc2024.parsedBy
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import utils.Day

private val wiringRegex = "\\(([^)]*)\\)".toRegex()
private val puzzleRegex = "\\[(.*)] (($wiringRegex ?)+) \\{([\\d,]+)}".toRegex()

data class LightPuzzle(
    val target: String,
    val wirings: List<List<Int>>,
    val joltages: List<Int>
) {
    var targetBits: Long =
        target.mapIndexed { index, bit ->
            if (bit == '#') {
                1L shl index
            } else {
                0L
            }
        }.reduce { acc, l -> acc.or(l) }

    val wiringsBits = wirings.map {
        it.map { idx -> 1L shl idx }.reduce { acc, l -> acc.or(l) }
    }

    override fun toString(): String = "[$targetBits] $wirings {$joltages}"

    fun minSwitchesForBits(): Int {
        return allSwitchesForBits(targetBits).minOfOrNull { it.countOneBits() } ?: 0
    }

    fun allSwitchesForBits(targetLights: Long = targetBits): Sequence<Int> {
        return sequence {
            (0..<(1 shl wiringsBits.size)).forEach { bits ->
                val lights = wiringsBits.mapIndexed { index, mask -> if ((1 shl index).and(bits) > 0) mask else 0 }
                    .fold(0L) { a, b -> a.xor(b) }
                if (lights == targetLights) {
                    yield(bits)
                }
            }
        }
    }

    fun subtractSwitch(switchIndex: Int, jolts: List<Int>): List<Int> =
        jolts.mapIndexed { i, j -> if (i in wirings[switchIndex]) j - 1 else j }

    fun List<Int>.div2() = map { it / 2 }

    fun bifurcate(joltages: List<Int>, cache: MutableMap<List<Int>, Int> = mutableMapOf()): Int {
        if (joltages in cache) return cache[joltages]!!
        if (joltages.all { it == 0 }) {
            cache[joltages] = 0
            return 0
        }
        val odds = joltages.indices.filter { joltages[it] % 2 == 1 }
        val oddsBits = odds.map { 1L shl it }.fold(0L) { acc, l -> acc.or(l) }

        val allSwitches = allSwitchesForBits(oddsBits).toList()
        if (allSwitches.isEmpty()) return 100000

        val ret = allSwitches.minOf { sw ->
            val newJoltages = wirings.indices
                .filter { (1 shl it).and(sw) > 0 }
                .fold(joltages) { acc, idx -> subtractSwitch(idx, acc) }
            if (newJoltages.any { it < 0 }) return@minOf 100000
            sw.countOneBits() + (2 * bifurcate(newJoltages.div2(), cache))
        }
        cache[joltages] = ret
        return ret
    }
}

private fun String.toWirings(): List<List<Int>> {
    return split(' ').parsedBy(wiringRegex) {
        it.groupValues[1].split(",").map { it.toInt() }
    }.toList()
}

private fun String.toPuzzle(): LightPuzzle {
    return parsedBy(puzzleRegex) {
        val (t, w, _, _, j) = it.destructured
        LightPuzzle(t, w.toWirings(), listOfNumbers(j))
    }
}

class Day10 : Day(2025, 10) {
    override fun part1(input: List<String>): Long {
        val puzzles = input.map { it.toPuzzle() }
        return puzzles.sumOf { it.minSwitchesForBits().toLong() }
    }

    override fun part2(input: List<String>): Long {
        val puzzles = input.map { it.toPuzzle() }
        var total = 0L
        runBlocking {
            val channel = Channel<Long>(5)
            puzzles.forEach { puzzle ->
                launch(Dispatchers.Default) {
                    channel.send(puzzle.bifurcate(puzzle.joltages).toLong())
                }
            }
            repeat(puzzles.size) {
                total += channel.receive()
            }
        }
        return total
    }
}

fun main() {
    val day = Day10()
    val testInput = """
[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 7L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
