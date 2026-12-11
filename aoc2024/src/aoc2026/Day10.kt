package aoc2026

import aoc2024.distanceTo
import aoc2024.product
import aoc2024.toBlocksOfLines
import kotlinx.coroutines.*
import utils.ArrayAsSurface
import utils.Coordinates
import utils.Day
import utils.E
import utils.N
import utils.S
import utils.W
import utils.mazes.MazeToTarget
import java.util.PriorityQueue

class RobotMaze(points: List<String>) : ArrayAsSurface(points) {
    fun movesFrom(loc: Coordinates): Iterable<Coordinates> =
        loc.adjacent().filter { checkedAt(it, '#') != '#' }.toList()

    val robotStarts = findAll { it == '@' }.toList()
    val shelters = findAll { it == 'S' }.toList()
}

data class State(val robots: List<Coordinates>, val steps: Int) {
}

class Day10 : Day(2026, 10) {
    override fun part1(input: List<String>): Long {

        return input.toBlocksOfLines().map { block ->
            sumOfRobotMoves(block)
        }.product()
    }

    private fun sumOfRobotMoves(block: List<String>): Long {
        val maze = RobotMaze(block)

        val starts = maze.robotStarts
        val ends = maze.shelters

        return starts.sumOf { robot ->
            val m = MazeToTarget(robot) { loc ->
                maze.movesFrom(loc)
            }
            if (ends.count { m.canReach(it) } > 1) {
                println("Robot at $robot can reach multiple shelters")
            }
            val nearest = ends.filter { m.canReach(it) }.minOf { shelter ->
                m.distanceFrom(shelter) - 1
            }
            println("Robot at $robot takes $nearest")
            nearest
        }.toLong()
    }

    override fun part2(input: List<String>): Long {
        return input.toBlocksOfLines().map { block ->
            val movesForAllRobots = movesForAllRobots(block)
            println("Moves for all robots: $movesForAllRobots")
            movesForAllRobots
        }.product()
    }



    fun movesForAllRobots(input: List<String>): Long {
        val maze = RobotMaze(input)
        val starts = maze.robotStarts
        val ends = maze.shelters
        // map robots to their shelters
        val shelters = starts.map { robot ->
            val m = MazeToTarget(robot) { loc ->
                maze.movesFrom(loc)
            }

            val count = ends.count { m.canReach(it) }
            when (count) {
                0 -> error("Robot at $robot can reach no shelters")
                1 -> ends.first { m.canReach(it) }
                else -> error("Robot at $robot can reach multiple shelters")
                }
            }

        fun heuristic(robots: List<Coordinates>) = robots.zip(shelters).maxOf { (robot, shelter) ->
            robot.distanceTo(shelter)
        }

        val queue = PriorityQueue<State>(100, compareBy<State> { it.steps + heuristic(it.robots) }.thenBy { it.steps })
        // Keeps track of the smallest steps to this state, and what we've seen.
        val bestSteps = mutableMapOf<List<Coordinates>, Int>()

        queue.add(State(starts, 0))
        bestSteps[starts] = 0
        return sequence {
            while (!queue.isEmpty()) {
                val pos = queue.poll()
                val (robots, steps) = pos
                if (bestSteps[robots] == steps) {
                    yield(pos)

                    // for each move, apply to all robots
                    val nexts = listOf(N, S, E, W).map { dir ->
                        robots.map { r ->
                            val newPos = r.move(dir)
                            if (newPos in robots || maze.at(newPos) == '#') r else newPos
                        }
                    }.map { State(it,  steps + 1) }
                    nexts.forEach { next ->
                        if (next.robots != robots && next.steps < (bestSteps[next.robots] ?: Int.MAX_VALUE)) {
                            bestSteps[next.robots] = next.steps
                            queue.add(next)
                        }
                    }
                }
            }
        }.first { (robots, _) -> robots.all { it in ends } }.steps.toLong()
    }
}

fun main() {
    val day = Day10()
    val testInput = """
###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################""".trimIndent().split("\n")

    val testValue = day.part1(testInput)
    println("Test Part 1: $testValue")
    check(testValue == 48384L)
    println("Test Part 2: ${day.part2(testInput)}")

    day.run()
}
