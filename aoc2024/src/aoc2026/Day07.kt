package aoc2026

import aoc2024.parsedBy
import utils.Coordinates
import utils.Day
import utils.Equation2D
import utils.EquationSolver
import utils.Rational
import utils.toCoordinates

private sealed class Descriptions {
    data class Fixed(val loc: Coordinates) : Descriptions()
    data class Delta(val delta: Coordinates, val from: String) : Descriptions()
    data class Between(val a: String, val b: String) : Descriptions()
}

val parser = Regex("""(\w+) is ((at (\S+))|((\S+) from (\w+))|(between (\w+) and (\w+)))""")

class Day07 : Day(2026, 7) {
    override fun part1(input: List<String>): Coordinates {
        val instructions = parseInstructions(input)
        println(instructions["SHOVEL"])

        return Locations(instructions.mapValues { (_,v) -> v.last() }).locationOf("SHOVEL")
    }

    private class Locations(val instructions: Map<String, Descriptions>) {
        val locationCache = mutableMapOf<String, Coordinates>()

        fun locationOf(item: String): Coordinates {
            if (locationCache.containsKey(item)) { return locationCache[item]!! }
            val desc = instructions[item] ?: error("Can't find item $item")
            val loc = when (desc) {
                is Descriptions.Fixed -> desc.loc
                is Descriptions.Delta -> desc.delta + locationOf(desc.from)
                is Descriptions.Between -> (locationOf(desc.a) + locationOf(desc.b)) / 2
            }
            locationCache[item] = loc
            return loc
        }

    }

    private fun parseInstructions(input: List<String>): Map<String, List<Descriptions>> = input.parsedBy(parser) {
        val groups = it.groupValues
        groups[1] to
                when {
                    groups[3].isNotEmpty() -> {
                        Descriptions.Fixed(groups[4].toCoordinates())
                    }

                    groups[5].isNotEmpty() -> {
                        Descriptions.Delta(groups[6].toCoordinates(), groups[7])
                    }

                    else -> {
                        Descriptions.Between(groups[9], groups[10])
                    }
                }

    }.groupBy({ it.first }, { it.second })



    override fun part2(input: List<String>): Coordinates {
        val instructions = parseInstructions(input)
        // Alphabetical, but with target last - solver doesn't back propagate
        val target = "X"
        // Find all names
        val names = (instructions.keys + instructions.values.flatten().flatMap {
            when (it) {
                is Descriptions.Fixed -> emptyList()
                is Descriptions.Delta -> listOf(it.from)
                is Descriptions.Between -> listOf(it.a, it.b)
            }
        }).filter { it != target }.sorted() + target
        val indices = names.withIndex().associate { it.value to it.index }
        val solver = EquationSolver()

        // Expand all of the descriptions for a given name to separate clues/equations
        val clues = instructions.flatMap { (name, descriptions) -> descriptions.map { name to it } }
        clues.forEach { (name, description) ->
            val equation = Equation2D()
            fun with(variable: String, coefficient: Int) =
                equation.add(indices[variable]!!, Rational(coefficient))

            when (description) {
                is Descriptions.Fixed -> {
                    // Fixed -> loc = 1 * name
                    with(name, 1)
                    equation.setResult(description.loc)
                }

                is Descriptions.Delta -> {
                    // Delta -> delta = 1 * name - 1 * from
                    with(name, 1)
                    with(description.from, -1)
                    equation.setResult(description.delta)
                }

                is Descriptions.Between -> {
                    // Between -> name = a + b / 2  ->  2 * name - a  - b = 0
                    with(name, 2)
                    with(description.a, -1)
                    with(description.b, -1)
                }
            }
            solver.add(equation)
        }
        val result = solver.result(indices.getValue(target)) ?: error("X is not uniquely determined")
        return Coordinates(result.x.toIntExact(), result.y.toIntExact())
    }
}

fun main() {
    val day = Day07()
    val testInput = """
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == Coordinates(10185,13797))
    //println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
