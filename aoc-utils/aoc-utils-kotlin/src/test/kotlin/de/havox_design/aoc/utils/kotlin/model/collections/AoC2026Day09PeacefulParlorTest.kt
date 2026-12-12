package de.havox_design.aoc.utils.kotlin.model.collections

import de.havox_design.aoc.utils.kotlin.helpers.tests.shouldBe
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class AoC2026Day09PeacefulParlorTest {

    @ParameterizedTest
    @MethodSource("getDataForTestProcessPart1")
    fun testProcessPart1(filename: String, expectedResult: Long) =
        AoC2026Day09PeacefulParlor(filename).processPart1().shouldBe(expectedResult)

    @ParameterizedTest
    @MethodSource("getDataForTestProcessPart2")
    fun testProcessPart2(filename: String, expectedResult: Long) =
        AoC2026Day09PeacefulParlor(filename).processPart2().shouldBe(expectedResult)

    companion object {
        @JvmStatic
        private fun getDataForTestProcessPart1(): Stream<Arguments> =
            Stream.of(
                Arguments.of("de/havox_design/aoc2026/day09/day09part1sample1.txt", 290521L),
                Arguments.of("de/havox_design/aoc2026/day09/day09part1sample2.txt", 50104L),
                Arguments.of("de/havox_design/aoc2026/day09/day09part1sample3.txt", 1853455L),
                Arguments.of("de/havox_design/aoc2026/day09/day09part1sample4.txt", 1853455L)
            )

        @JvmStatic
        private fun getDataForTestProcessPart2(): Stream<Arguments> =
            Stream.of(
                Arguments.of("de/havox_design/aoc2026/day09/day09part2sample1.txt", 662985L),
                Arguments.of("de/havox_design/aoc2026/day09/day09part2sample2.txt", 2663193L)
            )
    }
}
