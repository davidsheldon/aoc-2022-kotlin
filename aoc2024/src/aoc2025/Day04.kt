package aoc2025

import utils.ArrayAsSurface
import utils.Coordinates
import utils.Day

class Day04 : Day(2025, 4) {
    override fun part1(input: List<String>): Long {
        val map = ArrayAsSurface(input)
        return map.findAll { it == '@' }.count { coord -> canMove(coord, map) }.toLong()
    }

    override fun part2(input: List<String>): Long {
        val map = ArrayAsSurface(input)
        val rolls = map.findAll { it == '@' }.toSet()
        val adjacent = rolls.associateWith { r ->
            r.adjacentIncludeDiagonal().filter { it in rolls }.toMutableSet()
        }.toMutableMap()

        fun removeEntry(key: Coordinates) {
            val adjacency = adjacent.remove(key) ?: return
            adjacency.forEach { k ->
                adjacent[k]?.let {
                    it.remove(key)
                    if (it.size < 4) removeEntry(k)
                }
            }
        }

        while (true) {
            val toRemove = adjacent.entries.firstOrNull { it.value.size < 4 } ?: break
            removeEntry(toRemove.key)
        }
        return (rolls.size - adjacent.size).toLong()
    }

    private fun canMove(coord: Coordinates, map: ArrayAsSurface): Boolean =
        coord.adjacentIncludeDiagonal().count { map.checkedAt(it) == '@' } < 4
}

fun main() {
    val day = Day04()
    val testInput = """
..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 13L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
