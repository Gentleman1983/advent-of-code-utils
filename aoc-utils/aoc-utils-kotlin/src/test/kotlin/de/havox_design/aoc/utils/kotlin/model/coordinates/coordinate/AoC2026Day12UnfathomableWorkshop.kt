package de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate

import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.DOWN
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.LEFT
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.RIGHT
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.UP
import java.util.PriorityQueue
import kotlin.collections.forEach

class AoC2026Day12UnfathomableWorkshop(private var filename: String) {
    private val data = getResourceAsText(filename)
        .parsePieces()

    fun processPart1(): Any {
        val roomByName = data
            .associateBy { it.name }
        val range = data
            .first()
            .mundane
            .getRange()
        val width = range
            .width

        require(width == range.height) { "We are not properly square! $range" }

        val center = width / 2

        data
            .forEach { [name, mundane] ->
                FourDirectionsFlipped
                    .entries
                    .forEach { side ->
                        require(mundane.getValue(sideCell(side, center, width)) == EMPTY_SPACE) {
                            "Room $name has a blocked door on side $side"
                        }
                    }
            }

        var levels = data
            .associate { [name, mundane] ->
                name to mundane.mundanePaths(center, width)
            }

        repeat(9) {
            levels = roomByName
                .mapValues { [_, room] ->
                    buildDoors(room, center, width, levels)
                }
        }

        return levels
            .getValue(ROOM_IDENTIFIER_T)
            .getValue(LEFT)
            .getValue(RIGHT)
    }

    fun processPart2(): Any =
        "Merry X-Mas!"

    private fun sideCell(side: FourDirectionsFlipped, index: Int, width: Int) = when (side) {
        UP -> Coordinate(index, 0)
        DOWN -> Coordinate(index, width - 1)
        LEFT -> Coordinate(0, index)
        RIGHT -> Coordinate(width - 1, index)
    }

    private fun Map<Coordinate, Char>.mundanePaths(center: Int, width: Int): DoorDistance =
        FourDirectionsFlipped
            .entries
            .associateWith { findMundanePaths(this, it, center, width) }

    private fun findMundanePaths(
        map: Map<Coordinate, Char>,
        from: FourDirectionsFlipped,
        center: Int,
        width: Int
    ): Map<FourDirectionsFlipped, Long> {
        val start = sideCell(from, center, width)
        val queue = ArrayDeque<Pair<Coordinate, Long>>()
        val seen = mutableSetOf(start)

        queue
            .add(start to 0L)

        val endpoints = mutableMapOf<FourDirectionsFlipped, Long>()

        while (queue.isNotEmpty()) {
            val [current, steps] = queue
                .removeFirst()

            if (current != start) {
                FourDirectionsFlipped
                    .entries
                    .asSequence()
                    .filter { sideCell(it, center, width) == current }
                    .forEach { endpoints.putIfAbsent(it, steps) }
            }

            FourDirectionsFlipped
                .entries
                .asSequence()
                .map { it + current to steps + 1 }
                .filter { map.getOrDefault(it.first, WALL) == EMPTY_SPACE }
                .filter { seen.add(it.first) }
                .toCollection(queue)
        }

        return endpoints
    }

    private fun buildDoors(room: AoC2026Day12Room, center: Int, width: Int, previous: Map<String, DoorDistance>): DoorDistance =
        FourDirectionsFlipped
            .entries
            .associateWith { findPaths(room, previous, it, center, width) }

    private fun childName(room: AoC2026Day12Room, position: Coordinate) =
        room
            .recursive
            .getValue(position)
            .toString()

    private fun findPaths(
        room: AoC2026Day12Room,
        previous: Map<String, DoorDistance>,
        from: FourDirectionsFlipped,
        center: Int,
        width: Int
    ): Map<FourDirectionsFlipped, Long> {
        val start = sideCell(from, center, width) to from
        val dist = mutableMapOf(start to 0L)
        val queue = PriorityQueue<Pair<Pair<Coordinate, FourDirectionsFlipped>, Long>>(compareBy { it.second })

        queue
            .add(start to 0L)

        val endpoints = mutableMapOf<FourDirectionsFlipped, Long>()

        while (queue.isNotEmpty()) {
            val [node, steps] = queue
                .poll()

            if (steps > dist.getValue(node)) {
                continue
            }

            val [position, side] = node

            if (node != start && position == sideCell(side, center, width)) {
                endpoints
                    .putIfAbsent(side, steps)
            }

            previous
                .getValue(childName(room, position))
                .getValue(side)
                .forEach { [exit, cost] ->
                    val next = position to exit
                    val total = steps + cost

                    if (total < dist.getOrDefault(next, Long.MAX_VALUE)) {
                        dist[next] = total
                        queue
                            .add(next to total)
                    }
                }

            val neighbour = side + position

            if (neighbour in room.recursive) {
                val next = neighbour to side.turnAround()

                if (steps + 1 < dist.getOrDefault(next, Long.MAX_VALUE)) {
                    dist[next] = steps + 1
                    queue
                        .add(next to steps + 1)
                }
            }
        }

        return endpoints
    }

    private fun List<String>.parsePieces(): MutableList<AoC2026Day12Room> {
        val result = mutableListOf<AoC2026Day12Room>()
        val input = this
        var pointer = 0

        while (pointer < input.size) {
            val name = input[pointer]
                .split("\"")[1]

            pointer++
            pointer++

            val recursive = mutableListOf<String>()

            while (input[pointer].isNotEmpty()) {
                recursive
                    .add(input[pointer])
                pointer++
            }

            pointer++

            val mundane = mutableListOf<String>()

            while (pointer < input.size && input[pointer].isNotEmpty()) {
                mundane
                    .add(input[pointer])
                pointer++
            }

            pointer++
            pointer++

            result
                .add(AoC2026Day12Room(name, mundane.asSequence().toCoordinateMap(), recursive.asSequence().toCoordinateMap()))
        }

        return result
    }

    private fun getResourceAsText(path: String): List<String> =
        this
            .javaClass
            .classLoader
            .getResourceAsStream(path)!!
            .bufferedReader()
            .readLines()

    companion object {
        private const val EMPTY_SPACE = '.'
        private const val ROOM_IDENTIFIER_T = "T"
        private const val WALL = '#'
    }
}

typealias DoorDistance =
        Map<FourDirectionsFlipped, Map<FourDirectionsFlipped, Long>>
