import kotlin.test.assertEquals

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

private const val TEST1 = """
#...#
.....
.....
.....
#...#
"""

private const val TEST2 = """
#.###
.##.#
##.##
.#.#.
.##.#
"""

private const val TEST3 = """
#.#.#
.....
#.#.#
.....
#.#.#
"""

private const val TEST4 = """
#####
#####
#####
#####
#####
"""

private const val TEST5 = """
.#...
.....
.....
.....
.....
"""


private fun CharacterGrid.generateSquares(top: Point): Sequence<Point> {
    val seed = top + Point.RIGHT + Point.DOWN
    if (!isInRange(seed)) {
        return emptySequence()
    }
    return generateSequence(seed) { p ->
        val next = p + Point.RIGHT + Point.DOWN
        if (isInRange(next)) next else null
    }
}

private fun CharacterGrid.squaresAt(top: Point): Int = generateSquares(top)
    .map { Square(top, it) }
    .map { square -> square.corners().map { this[it] }.joinToString("") }
    .count { it == "####" }

private fun countSquares(grid: CharacterGrid): Int = grid.points().sumOf { p -> grid.squaresAt(p) }
private fun countSquares(grid: String) = countSquares(CharacterGrid(StringInput(grid.trimIndent())))


private fun CharacterGrid.squareVectors(point: Point) {
    for (xVec in xRange) {
        for (yVec in yRange) {
            
        }
    }
}


fun main() {
    assertEquals(1, countSquares(TEST1))
    assertEquals(1, countSquares(TEST2))
    assertEquals(5, countSquares(TEST3))
    assertEquals(30, countSquares(TEST4))
    assertEquals(288, countSquares(CharacterGrid(dayInput(3))))


    val rotGrid = CharacterGrid(StringInput(TEST5.trimIndent()))
    println(rotGrid)
    rotGrid.squareVectors(Point(1, 0))
}



