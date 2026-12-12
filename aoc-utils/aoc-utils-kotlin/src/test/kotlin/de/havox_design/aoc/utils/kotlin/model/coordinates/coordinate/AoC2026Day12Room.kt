package de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate

data class AoC2026Day12Room(
    val name: String, val mundane: Map<Coordinate, Char>, val recursive: Map<Coordinate, Char>
)