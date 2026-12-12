package de.havox_design.aoc.utils.kotlin.model.coordinates.eight_directions

import de.havox_design.aoc.utils.kotlin.model.positions.position_2d.Position2d
import kotlin.math.abs

@JvmInline
value class EightDirections private constructor(val vec: Position2d<Int>) {
    constructor(x: Int, y: Int) : this(x point y)

    init {
        require(vec.x == 0 || vec.y == 0 || abs(vec.x) == abs(vec.y)) {
            "Direction invalid! |vec.x| != |vec.y|, got vec $vec"
        }
    }

    companion object {
        val UP = EightDirections(0, -1)
        val DOWN = EightDirections(0, 1)
        val LEFT = EightDirections(-1, 0)
        val RIGHT = EightDirections(1, 0)
        val TOP_LEFT = UP + LEFT
        val TOP_RIGHT = UP + RIGHT
        val BOTTOM_LEFT = DOWN + LEFT
        val BOTTOM_RIGHT = DOWN + RIGHT

        val horizontal = listOf(LEFT, RIGHT)
        val vertical = listOf(UP, DOWN)
        val sides = listOf(LEFT, RIGHT, UP, DOWN)
        val diagonal = listOf(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT)
        val all = buildList {
            addAll(horizontal)
            addAll(vertical)
            addAll(diagonal)
        }
    }

    val opposite get() = EightDirections(-vec)

    private operator fun plus(other: EightDirections) =
        EightDirections(vec + other.vec)
}

operator fun Position2d<Int>.plus(direction: EightDirections) =
    Position2d(this.x + direction.vec.x, this.y + direction.vec.y)
operator fun Position2d<Int>.plus(other: Position2d<Int>) =
    Position2d(this.x + other.x, this.y + other.y)
operator fun Position2d<Int>.minus(other: Position2d<Int>) =
    plus(-other)
operator fun Position2d<Int>.unaryMinus() =
    Position2d(-x, -y)
fun Position2d<Int>.normal() =
    Position2d(-y, x)
infix fun Int.point(other: Int) =
    Position2d(this, other)
