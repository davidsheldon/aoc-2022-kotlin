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
        val adjacent =
            rolls.associateWith { it.adjacentIncludeDiagonal().filter { c -> rolls.contains(c) }.toMutableSet() }.toMutableMap()

        do {
            val toRemove = adjacent.entries.firstOrNull { (_, v) -> v.size < 4 }
            if (toRemove == null) break

            removeEntry(toRemove.key, adjacent)
        } while (true)
        return (rolls.size - adjacent.size).toLong()
    }

    private fun canMove(coord: Coordinates, map: ArrayAsSurface): Boolean =
        coord.adjacentIncludeDiagonal().count { map.checkedAt(it) == '@' } < 4

    private fun removeEntry(
        key: Coordinates,
        adjacent: MutableMap<Coordinates, MutableSet<Coordinates>>,
    ) {
        val adjacency = adjacent.remove(key) ?: return
        adjacency.forEach { k ->
            val entry = adjacent[k]
            if (entry != null) {
                entry.remove(key)
                if (entry.size < 4) {
                    removeEntry(k, adjacent)
                }
            }
        }
    }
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
