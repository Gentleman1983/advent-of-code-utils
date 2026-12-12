package de.havox_design.aoc.utils.kotlin.model.collections

import de.havox_design.aoc.utils.kotlin.model.collections.disjoint_union_set.DisjointUnionSet
import de.havox_design.aoc.utils.kotlin.model.collections.grid.Grid
import de.havox_design.aoc.utils.kotlin.model.collections.grid.toGrid
import de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate.Coordinate
import de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate.getRange
import de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate.toCoordinateMap
import de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate.xRange
import de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate.yRange
import de.havox_design.aoc.utils.kotlin.model.coordinates.eight_directions.EightDirections
import de.havox_design.aoc.utils.kotlin.model.coordinates.eight_directions.plus
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.DOWN
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.LEFT
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.RIGHT
import de.havox_design.aoc.utils.kotlin.model.coordinates.four_directions.FourDirectionsFlipped.UP
import de.havox_design.aoc.utils.kotlin.model.positions.position_2d.Position2d

class AoC2026Day09PeacefulParlor(private var filename: String) {
    private val data = getResourceAsText(filename)
    private val grid = data
        .toGrid()
    private val connections = mapOf(
        VERTICAL_TRACE to setOf(EightDirections.UP, EightDirections.DOWN),
        HORIZONTAL_TRACE to setOf(EightDirections.LEFT, EightDirections.RIGHT),
        F_TRACE to setOf(EightDirections.DOWN, EightDirections.RIGHT),
        SEVEN_TRACE to setOf(EightDirections.DOWN, EightDirections.LEFT),
        L_TRACE to setOf(EightDirections.UP, EightDirections.RIGHT),
        J_TRACE to setOf(EightDirections.UP, EightDirections.LEFT),
    )
    private val costs = mapOf(
        VERTICAL_TRACE to 2L,
        HORIZONTAL_TRACE to 3L,
        F_TRACE to 5L,
        SEVEN_TRACE to 7L,
        L_TRACE to 11L,
        J_TRACE to 13L,
    )

    fun processPart1(): Any =
        solve(grid)

    fun processPart2(): Any {
        val map = fillInBlanks(data.toCoordinateMap().toMutableMap().withDefault { OBSTRUCTION })
            ?: error("no solution found")

        return map
            .calculateCost()
    }

    private fun fillInBlanks(map: MutableMap<Coordinate, Char>): Map<Coordinate, Char>? {
        val current = kotlin.collections.HashMap(map)
            .withDefault { OBSTRUCTION }

        return try {
            deductMap(current)

            val free = current
                .filterValues { it == DAMAGED_TRACE }
                .keys
                .toSet()

            when {
                free.isNotEmpty() && current.hasPrematureLoop() -> null
                free.isNotEmpty() -> guessAndRecurse(current, free)
                current.isSingleLoop() -> current
                else -> null
            }
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun guessAndRecurse(
        map: MutableMap<Coordinate, Char>,
        free: Set<Coordinate>
    ): Map<Coordinate, Char>? {
        val cell = free
            .maxBy { c ->
                FourDirectionsFlipped
                    .entries
                    .count { map.getValue(it + c) != DAMAGED_TRACE }
            }

        return candidates(cell, map)
            .firstNotNullOfOrNull { candidate ->
                fillInBlanks(kotlin.collections.HashMap(map).withDefault { OBSTRUCTION }.also { it[cell] = candidate })
            }
    }

    private fun candidates(c: Coordinate, map: Map<Coordinate, Char>): List<Char> =
        CONNECTORS
            .keys
            .filter { ch ->
                val connectors = CONNECTORS
                    .getValue(ch)

                FourDirectionsFlipped
                    .entries
                    .all { dir ->
                        when (val neighbor = map.getValue(dir + c)) {
                            DAMAGED_TRACE -> true
                            OBSTRUCTION -> dir !in connectors
                            else -> (dir in connectors) == (dir.turnAround() in CONNECTORS.getValue(neighbor))
                        }
                    }
            }

    private fun Map<Coordinate, Char>.isSingleLoop(): Boolean {
        val cells = filterValues { it != OBSTRUCTION }
        val range = getRange()
        val dsu = DisjointUnionSet(size)

        forEach { [c, value] ->
            val options = CONNECTORS[value] ?: return@forEach

            SEARCH_DIRECTIONS
                .forEach { dir ->
                    if (dir !in options) {
                        return@forEach
                    }

                    val next = dir + c
                    val connectors = CONNECTORS[getValue(next)] ?: return false

                    if (dir.turnAround() !in connectors) {
                        return false
                    }

                    dsu
                        .union(range.getIndex(c), range.getIndex(next))
                }
        }

        val roots = cells
            .keys
            .map { dsu.find(range.getIndex(it)) }
            .toSet()

        return roots.size == 1
    }

    private fun Map<Coordinate, Char>.hasPrematureLoop(): Boolean {
        val range = getRange()
        val dsu = DisjointUnionSet(size)

        forEach { [c, value] ->
            val options = CONNECTORS[value] ?: return@forEach

            SEARCH_DIRECTIONS
                .forEach { dir ->
                    if (dir !in options) {
                        return@forEach
                    }

                    val next = dir + c
                    val connectors = CONNECTORS[getValue(next)] ?: return@forEach

                    if (dir.turnAround() !in connectors) {
                        return true
                    }

                    val [i, j] = listOf(range.getIndex(c), range.getIndex(next))

                    if (dsu.connected(i, j)) {
                        return true
                    }

                    dsu
                        .union(i, j)
                }
        }

        return false
    }

    private fun Map<Coordinate, Char>.calculateCost() =
        map { [location, value] ->
            (location.y + 1000 * location.x + 1L) * when (value) {
                VERTICAL_TRACE -> 2
                HORIZONTAL_TRACE -> 3
                F_TRACE -> 5
                SEVEN_TRACE -> 7
                L_TRACE -> 11
                J_TRACE -> 13
                OBSTRUCTION, DAMAGED_TRACE -> 0

                else -> error("Unhandled value $value at $location")
            }
        }
            .sum()

    private fun deductMap(map: MutableMap<Coordinate, Char>): Map<Coordinate, Char> {
        var changed: Int
        val [xStart, xEnd] = map.xRange()
        val [yStart, yEnd] = map.yRange()

        do {
            changed = 0
            fun setValue(c: Coordinate, value: Char) {
                map[c] = value
                changed++
            }

            (yStart..yEnd)
                .forEach { y ->
                    (xStart..xEnd)
                        .forEach { x ->
                            val c = Coordinate(x, y)
                            val current = map[c]!!

                            if (current != DAMAGED_TRACE) {
                                return@forEach
                            }

                            val leftOpen = map.getValue(LEFT + c) in setOf(HORIZONTAL_TRACE, F_TRACE, L_TRACE)
                            val rightOpen = map.getValue(RIGHT + c) in setOf(HORIZONTAL_TRACE, J_TRACE, SEVEN_TRACE)
                            val upOpen = map.getValue(UP + c) in setOf(VERTICAL_TRACE, F_TRACE, SEVEN_TRACE)
                            val downOpen = map.getValue(DOWN + c) in setOf(VERTICAL_TRACE, L_TRACE, J_TRACE)
                            val leftClosed =
                                map.getValue(LEFT + c) in setOf(OBSTRUCTION, J_TRACE, SEVEN_TRACE, VERTICAL_TRACE)
                            val rightClosed =
                                map.getValue(RIGHT + c) in setOf(OBSTRUCTION, F_TRACE, L_TRACE, VERTICAL_TRACE)
                            val upClosed =
                                map.getValue(UP + c) in setOf(OBSTRUCTION, J_TRACE, L_TRACE, HORIZONTAL_TRACE)
                            val downClosed =
                                map.getValue(DOWN + c) in setOf(OBSTRUCTION, F_TRACE, SEVEN_TRACE, HORIZONTAL_TRACE)
                            val closed = FourDirectionsFlipped
                                .entries
                                .filter { map.getValue(it + c) == OBSTRUCTION }

                            if (closed.size >= 3) {
                                error("Setting an obstruction should not be allowed according to part 2")
                            } else if (closed.size == 2) {
                                val direction =
                                    when {
                                        closed.contains(LEFT) && closed.contains(RIGHT) && !upClosed && !downClosed -> VERTICAL_TRACE
                                        closed.contains(LEFT) && closed.contains(UP) && !rightClosed && !downClosed -> F_TRACE
                                        closed.contains(LEFT) && closed.contains(DOWN) && !rightClosed && !upClosed -> L_TRACE
                                        closed.contains(RIGHT) && closed.contains(UP) && !leftClosed && !downClosed -> SEVEN_TRACE
                                        closed.contains(RIGHT) && closed.contains(DOWN) && !leftClosed && !upClosed -> J_TRACE
                                        closed.contains(UP) && closed.contains(DOWN) && !leftClosed && !rightClosed -> HORIZONTAL_TRACE
                                        else -> error("Blocked on three sides at $c")
                                    }

                                setValue(c, direction)
                            } else {
                                require(listOf(leftOpen, rightOpen, upOpen, downOpen).count { it } <= 2) {
                                    "Found illigal position at $c : left: $leftOpen(${map.getValue(LEFT + c)}), right: $rightOpen(${
                                        map
                                            .getValue(RIGHT + c)
                                    }), up: $upOpen(${map.getValue(UP + c)}), down: $downOpen(${map.getValue(DOWN + c)})"
                                }

                                when {
                                    leftOpen && rightOpen -> {
                                        setValue(c, HORIZONTAL_TRACE)
                                    }

                                    leftOpen && upOpen -> {
                                        setValue(c, J_TRACE)
                                    }

                                    leftOpen && downOpen -> {
                                        setValue(c, SEVEN_TRACE)
                                    }

                                    rightOpen && upOpen -> {
                                        setValue(c, L_TRACE)
                                    }

                                    rightOpen && downOpen -> {
                                        setValue(c, F_TRACE)
                                    }

                                    upOpen && downOpen -> {
                                        setValue(c, VERTICAL_TRACE)
                                    }

                                    upOpen && downClosed && leftClosed -> {
                                        setValue(c, L_TRACE)
                                    }

                                    upClosed && downOpen && leftClosed -> {
                                        setValue(c, F_TRACE)
                                    }

                                    leftOpen && rightClosed && upClosed -> {
                                        setValue(c, SEVEN_TRACE)
                                    }

                                    leftOpen && rightClosed && downClosed -> {
                                        setValue(c, J_TRACE)
                                    }

                                    upOpen && downClosed && rightClosed -> {
                                        setValue(c, J_TRACE)
                                    }

                                    downOpen && upClosed && rightClosed -> {
                                        setValue(c, SEVEN_TRACE)
                                    }

                                    leftClosed && upClosed -> {
                                        setValue(c, F_TRACE)
                                    }

                                    leftClosed && downClosed -> {
                                        setValue(c, L_TRACE)
                                    }

                                    rightClosed && upClosed -> {
                                        setValue(c, SEVEN_TRACE)
                                    }

                                    rightClosed && downClosed -> {
                                        setValue(c, J_TRACE)
                                    }

                                    leftClosed && rightClosed -> {
                                        setValue(c, VERTICAL_TRACE)
                                    }

                                    upClosed && downClosed -> {
                                        setValue(c, HORIZONTAL_TRACE)
                                    }
                                }
                            }
                        }
                }

        } while (changed > 0)
        return map
    }

    private fun solve(grid: Grid<Char>) =
        possibilities(grid)
            .also { propPossibilities(it) }
            .entries
            .sumOf { [point, options] ->
                if (options.size != 1) {
                    return@sumOf 0L
                }

                val tile = connections
                    .entries
                    .firstOrNull { it.value == options.single() }
                    ?.key
                    ?: return@sumOf 0L
                val positionFactor = 1L + point.y + 1000L * point.x

                costs.getValue(tile) * positionFactor
            }

    private fun possibilities(grid: Grid<Char>) =
        grid
            .points
            .associateWith { point ->
                when (val tile = grid[point]) {
                    OBSTRUCTION -> setOf(emptySet())
                    DAMAGED_TRACE -> connections.values.toSet()
                    else -> setOf(connections.getValue(tile))
                }
                    .toMutableSet()
            }
            .toMutableMap()

    private fun propPossibilities(possible: MutableMap<Position2d<Int>, MutableSet<Set<EightDirections>>>) {
        var changed = true

        while (changed) {
            changed = false

            possible
                .forEach { [point, options] ->
                    EightDirections
                        .sides
                        .forEach { dir ->
                            val neighborOptions = possible[point + dir] ?: setOf(emptySet())
                            val valid = options
                                .filter { shape ->
                                    neighborOptions
                                        .any { s ->
                                            (dir in shape) == (dir.opposite in s)
                                        }
                                }

                            if (valid.size != options.size) {
                                options.retainAll(valid.toSet())
                                changed = true
                            }
                        }
                }
        }
    }

    private fun getResourceAsText(path: String): List<String> =
        this
            .javaClass
            .classLoader
            .getResourceAsStream(path)!!
            .bufferedReader()
            .readLines()

    companion object {
        private val CONNECTORS: Map<Char, Set<FourDirectionsFlipped>> = mapOf(
            VERTICAL_TRACE to setOf(UP, DOWN),
            HORIZONTAL_TRACE to setOf(LEFT, RIGHT),
            F_TRACE to setOf(DOWN, RIGHT),
            SEVEN_TRACE to setOf(DOWN, LEFT),
            L_TRACE to setOf(UP, RIGHT),
            J_TRACE to setOf(UP, LEFT),
        )
        private const val DAMAGED_TRACE = '.'
        private const val F_TRACE = 'F'
        private const val HORIZONTAL_TRACE = '-'
        private const val J_TRACE = 'J'
        private const val L_TRACE = 'L'
        private const val OBSTRUCTION = '#'
        private val SEARCH_DIRECTIONS = listOf(RIGHT, DOWN)
        private const val SEVEN_TRACE = '7'
        private const val VERTICAL_TRACE = '|'
    }
}
