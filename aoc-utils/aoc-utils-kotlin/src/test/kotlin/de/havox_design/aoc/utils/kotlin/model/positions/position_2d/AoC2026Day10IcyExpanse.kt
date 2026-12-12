package de.havox_design.aoc.utils.kotlin.model.positions.position_2d

import java.util.PriorityQueue

class AoC2026Day10IcyExpanse(private var filename: String) {
    private val data = getResourceAsText(filename)

    fun processPart1(): Any =
        data
            .splitToRegions()
            .fold(1L) { acc, strings ->
                acc * strings.countMovesToShelter()
            }

    fun processPart2(): Any =
        data
            .splitToRegions()
            .fold(1L) { acc, strings ->
                acc * strings.countMovesToShelterSync()
            }

    private fun List<String>.splitToRegions(): List<List<String>> {
        val result = mutableListOf<MutableList<String>>()

        result
            .add(mutableListOf())

        forEach { line ->
            if (line.isEmpty()) {
                result
                    .add(mutableListOf())
            } else {
                result
                    .last()
                    .add(line)
            }
        }

        return result
    }

    private fun List<String>.countMovesToShelter(): Long =
        findRobots()
            .sumOf { findShelter(listOf(it)) }

    private fun List<String>.findRobots(): List<Position2d<Int>> {
        return findItem(ROBOT)
    }

    private fun List<String>.findItem(item: Char): List<Position2d<Int>> {
        val result = mutableListOf<Position2d<Int>>()

        forEachIndexed { row, line ->
            line
                .forEachIndexed { col, ch ->
                    if (ch == item) {
                        result
                            .add(Position2d(y = row, x = col))
                    }
                }
        }

        return result
    }

    private fun List<String>.findShelter(start: List<Position2d<Int>>): Long {
        val minDistances = computeSmallestPaths()

        start
            .singleOrNull()
            ?.let { return minDistances.getValue(it).toLong() }

        val visited = mutableSetOf<List<Position2d<Int>>>()
        val queue = PriorityQueue(compareBy<AoC2026Day10QueueData> { it.length + it.heuristic }.thenByDescending { it.length })

        queue
            .add(AoC2026Day10QueueData(start, 0, start.maxOf { pos -> minDistances.getValue(pos) }))

        while (queue.isNotEmpty()) {
            val (positions, length) = queue
                .remove()

            if (!visited.add(positions)) {
                continue
            }

            if (positions.all { isShelter(it) }) {
                return length
            }

            nextMoves()
                .forEach { next ->
                    val newPositions = positions
                        .map {
                            val nextTile = it
                                .move(next)

                            nextTile
                                .takeIf { tile ->
                                    isPath(tile)
                                } ?: it
                        }
                    if (newPositions != positions) {
                        queue
                            .add(
                                AoC2026Day10QueueData(
                                    positions = newPositions,
                                    length = length + 1,
                                    heuristic = newPositions.maxOf { pos -> minDistances.getValue(pos) }
                                )
                            )
                    }
                }
        }

        error("No path found")
    }

    private fun List<String>.isShelter(point: Position2d<Int>): Boolean {
        return getOrNull(point.y)
            ?.let {
                it.getOrNull(point.x) == SHELTER
            } ?: false
    }

    private fun List<String>.isPath(point: Position2d<Int>): Boolean {
        return getOrNull(point.y)
            ?.let {
                val symbol = it
                    .getOrNull(point.x)

                symbol == PATH || symbol == SHELTER || symbol == ROBOT
            } ?: false
    }

    private fun List<String>.computeSmallestPaths(): Map<Position2d<Int>, Int> {
        val shelters = findItem(SHELTER)
        val result = mutableMapOf<Position2d<Int>, Int>()

        result
            .putAll(
                shelters.map { it to 0 }
            )

        val queue = ArrayDeque<Pair<Position2d<Int>, Int>>()

        queue
            .addAll(shelters.map { it to 0 })

        while (queue.isNotEmpty()) {
            val [location, length] = queue
                .removeFirst()

            nextMoves()
                .map { location.move(it) }
                .filter { isPath(it) && it !in result }
                .forEach { neighbour ->
                    result[neighbour] = length + 1
                    queue.add(neighbour to length + 1)
                }
        }

        return result
    }

    private fun nextMoves(): List<Position2d<Int>> {
        return listOf(
            Position2d(1, 0),
            Position2d(-1, 0),
            Position2d(0, -1),
            Position2d(0, 1)
        )
    }

    private fun List<String>.countMovesToShelterSync(): Long =
        findShelter(findRobots())

    private fun getResourceAsText(path: String): List<String> =
        this
            .javaClass
            .classLoader
            .getResourceAsStream(path)!!
            .bufferedReader()
            .readLines()

    companion object {
        private const val PATH = '.'
        private const val ROBOT = '@'
        private const val SHELTER = 'S'
    }
}
