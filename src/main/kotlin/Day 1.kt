/*
 * Copyright 2026 Pete Bentley
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import kotlin.test.assertEquals

private const val TEST_DATA = """
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
"""

private val TEST_INPUT = stringInput(TEST_DATA)

private fun List<Int>.sortByFrequency() =
    this
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedBy { it.second }
        .map { it.first }

private fun List<Int>.product() = this.reduce { acc, i ->  acc * i }

fun main() {
    val testData = TEST_INPUT.integers.sortByFrequency()
    val testPart1 = testData.takeLast(3).product()
    val testPart2 = testData.take(3).product()
    println("Test data: part1=$testPart1, part2=$testPart2")
    assertEquals(186276, testPart1)
    assertEquals(193050, testPart2)

    val data = dayInput(1).integers.sortByFrequency()
    val part1 = data.takeLast(3).product()
    val part2 = data.take(3).product()
    println("Real data: part1=$part1, part2=$part2")
    assertEquals(128108430, part1)
    assertEquals(511511116, part2)
}
