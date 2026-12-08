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
#.#.#
.....
#.#.#
.....
#.#.#
"""

private const val TEST2 = """
#####
#####
#####
#####
#####
"""


private const val TEST3 = """
#.###
.##.#
##.##
.#.#.
.##.#
"""

private const val TEST4 = """
#######
#######
#######
#######
#######
#######
#######
"""

private class Forest(data: Array<Array<Char>>) : CharacterGrid(data) {
    private val trees: List<Point> = points().filter { this[it] == '#' }.toList()
    private val treeIndex = trees.groupBy { it.y }

    private fun treesInRange(xleft: Int, ytop: Int): List<Point> {
        val xrange = IntRange(xleft, xsize)
        val yrange = IntRange(ytop, ysize)
        return yrange.flatMap { y ->
            treeIndex.getOrElse(y) { emptyList() }
                .filter { p -> p.x in xrange }
        }
    }

    private fun isSquare(point: Point, candidate: Point): Int {
        val vector = (candidate - point).rotateRight()
        val thirdCorner = candidate + vector
        if (isInRange(thirdCorner) && this[thirdCorner] == '#') {
            val fourthCorner = thirdCorner + vector.rotateRight()
            if (isInRange(fourthCorner) && this[fourthCorner] == '#') {
                return 1
            }
        }
        return 0
    }

    private fun countSquares(point: Point) =
        treeIndex[point.y]!!.filter { it.x > point.x }
            .sumOf { isSquare(point, it) }

    private fun countRotatedSquares(point: Point) =
        treesInRange(point.x + 1, point.y)
            .sumOf { isSquare(point, it) }

    fun countSquares(): Int = trees.sumOf { countSquares(it) }
    fun countRotatedSquares() = trees.sumOf { countRotatedSquares(it) }

    companion object {
        operator fun invoke(strings: List<String>)
                = Forest(strings.map { it.toList().toTypedArray() }.toTypedArray())

        operator fun invoke(input: Input) = invoke(input.strings)
    }
}

private fun countSquares(grid: String) = Forest(StringInput(grid.trimIndent())).countSquares()
private fun countRotatedSquares(grid: String) = Forest(StringInput(grid.trimIndent())).countRotatedSquares()

fun main() {
    assertEquals(5, countSquares(TEST1))
    assertEquals(30, countSquares(TEST2))
    assertEquals(288, Forest(dayInput(3)).countSquares())

    assertEquals(5, countRotatedSquares(TEST3))
    assertEquals(196, countRotatedSquares(TEST4))
    assertEquals(1164, Forest(dayInput(3)).countRotatedSquares())
}



