package aoc2026

import utils.ArrayAsSurface
import utils.Coordinates
import utils.Day
import utils.Direction
import utils.E
import utils.N
import utils.W
import utils.S



// Like 2023 Day10 -> pipes are wires
internal class MotherBoard(input: List<String>): ArrayAsSurface(input) {
    val wires = mapOf(
        '|' to setOf(N, S),
        '-' to setOf(E, W),
        'L' to setOf(N, E),
        'J' to setOf(N, W),
        '7' to setOf(S, W),
        'F' to setOf(S, E),
    )
    val overrides = mutableMapOf<Coordinates, Char>()
    fun movesFrom(coord: Coordinates): List<Coordinates> =
        (wires[at(coord)] ?: setOf()).map { coord.move(it, 1)}

    fun exitsFrom(coord: Coordinates) = coord.adjacent()
        .filter {
            val dir = it.compassTo(coord)
            val pipeExits = wires[checkedAt(it)] ?: setOf()
            pipeExits.contains(dir)
        }

    fun pipeAt(coord: Coordinates): Char {
        val exits = exitsFrom(coord).map { coord.compassTo(it) }.toSet()
        return wires.entries.firstOrNull { it.value == exits }?.key ?: '.'
    }

    override fun at(c: Coordinates): Char {
        return overrides.getOrElse(c) { super.at(c) }
    }

    fun override(c: Coordinates, char: Char) { overrides[c] = char }


    fun timeFor(c: Char): Int {
        return when (c) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
    }

    override fun toString(): String {
        return cloneInput().joinToString("\n")
    }

    fun cloneInput() = rows().map { row -> row.joinToString("") { at(it).toString() } }.toList()

    fun clone() = MotherBoard(cloneInput())


    fun Coordinates.positionFactor() = 1L + (x * 1000) + y

    fun score(): Long = indexed().sumOf { (loc, c) ->
        timeFor(c) * loc.positionFactor()
    }


    fun canExitTo(direction: Direction, c: Char) = when (c) {
        '|' -> direction == N || direction == S
        '-' -> direction == E || direction == W
        'F' -> direction == E || direction == S
        '7' -> direction == W || direction == S
        'L' -> direction == N || direction == E
        'J' -> direction == N || direction == W
        '.' -> true // We don't know for a damaged trace
        else -> false
    }

    fun possibleInputs(loc: Coordinates): Map<Direction, Boolean> {
        // return the directions from which a wire can come to this location, mapping to true
        // if it has to come from that direction, false if it may or may not
        return listOf(N,S,E,W).mapNotNull { direction ->
            when (val c = checkedAt(loc.move(direction), '#')) {
                '.' -> direction to false
                else -> if (canExitTo(direction.opposite(), c)) direction to true else null
            }
        }.toMap()
    }

    fun possiblePiecesAt(loc: Coordinates): List<Char> {
        val possible = possibleInputs(loc)
        val fixed = possible.filterValues { it }.keys
        return wires.entries.filter { (_, exits) ->
            exits.containsAll(fixed) && possible.keys.containsAll(exits)
        }.map { it.key }
    }


    fun definedPiece(loc: Coordinates): Char? {
        return possiblePiecesAt(loc).singleOrNull()
    }

    override fun indexed(): Sequence<Pair<Coordinates, Char>> = allPoints().map { it to at(it) }

    fun tryToDeterminePieces(): Boolean {
        var hasChangedAny = false

        for ((loc, c) in indexed()) {
            if (c == '.') {
                val piece = definedPiece(loc)
                if (piece != null) {
                    override(loc, piece)
                    hasChangedAny = true
                }
            }
        }
        return hasChangedAny
    }

    fun fillGaps(): MotherBoard {
        // Find the first ., then fill in the whole area based on having to fill it all in a single loop
        // For each ambiguous one we need to try all posibilities.
        // We'll need a way to backtrack, so the mutable motherboard could be a problem.
        // there's about 2000 gaps in the real example.

        val gaps = findAll { it == '.' }.toList()
        println("Gaps: ${gaps.count()}")


        val possibleFilledMaps = withFilledGaps(gaps)
//        println()
//        println(possibleFilledMaps.first())
//        print(possibleFilledMaps.count())
//        println()
        return possibleFilledMaps.last()
    }


    private fun withFilledGaps(remaining: List<Coordinates>): List<MotherBoard> {
        if (remaining.isEmpty()) {
            print('.')
            return listOf(clone())
        }
        val next = remaining.first()
        val rest = remaining.drop(1)
        val possibles = possiblePiecesAt(next)
        //println(possibles)
        if (possibles.isEmpty()) return emptyList()
        return possibles.flatMap { withPieceFilled(next, it, rest) }
    }

    val targetLength by lazy { findAll { it != '#' }.count() }

    private fun withPieceFilled(loc: Coordinates, piece: Char, remaining: List<Coordinates>): List<MotherBoard> {
        override(loc, piece)
        // check for loop including loc
        val loopLength = loopLengthAt(loc)
        //println(loopLength)
        val ret = when(loopLength) {
            null -> withFilledGaps(remaining)
            targetLength -> listOf(clone())
            else -> emptyList()
        }

        override(loc, '.')
        return ret
    }

    private fun loopLengthAt(loc: Coordinates): Int? {
        val seen = mutableSetOf(loc)
        var cur = loc
        while (true) {
            val next = movesFrom(cur).firstOrNull { it !in seen }
            if (next == null) return seen.size
            if (checkedAt(next) == '.') return null
            seen += next
            cur = next
        }
    }


}


class Day09 : Day(2026, 9) {
    override fun part1(input: List<String>): Long {
        val board = MotherBoard(input)

        do {
            val changed = board.tryToDeterminePieces()
        } while (changed)
        println("\n$board\n")
        return board.score();
    }


    override fun part2(input: List<String>): Long {
        val board = MotherBoard(input)

        do {
            val changed = board.tryToDeterminePieces()
        } while (changed)
        // Now fill in the gaps based on having to fill all the spaces with a single loop.
        return board.fillGaps().score()
    }

}

fun main() {
    val day = Day09()
    val testInput = """
..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........""".trimIndent().split("\n")

    val testInput2 = """
        F-7#F7
        L.....
        F..JF.
        L..7..
        F.....
        L-J#LJ
    """.trimIndent().split("\n")
    day.part2(testInput2)
    //return

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 1853455L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
