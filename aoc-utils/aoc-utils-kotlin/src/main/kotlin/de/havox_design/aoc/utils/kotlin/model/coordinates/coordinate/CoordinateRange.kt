package de.havox_design.aoc.utils.kotlin.model.coordinates.coordinate

class CoordinateRange(
    val xStart: Int,
    val yStart: Int,
    val xEnd: Int,
    val yEnd: Int,
) {
    val xRange
        get() = xStart..xEnd
    val yRange
        get() = yStart..yEnd
    val width: Int
        get() = xEnd - xStart + 1
    val height: Int
        get() = yEnd - yStart + 1
    /******************************************************************************************************************
     * Operators                                                                                                      *
     ******************************************************************************************************************/
    operator fun contains(c: Coordinate) =
        c.x in xRange && c.y in yRange
    /******************************************************************************************************************
     * Functions                                                                                                      *
     ******************************************************************************************************************/
    fun getIndex(c: Coordinate) =
        (c.x - xStart) + (c.y - yStart) * width
}
