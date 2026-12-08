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

    private fun treesInRange(xrange: IntRange, yrange: IntRange) =
        yrange.flatMap { y ->
            treeIndex.getOrElse(y) { emptyList() }
                .filter { p -> p.x in xrange }
    }

    private fun treesInRange(xleft: Int, ytop: Int, ybottom: Int = ysize - 1) =
        treesInRange(IntRange(xleft, xsize), IntRange(ytop, ybottom))

    private fun isSquare(firstCorner: Point, secondCorner: Point): Boolean {
        val vector = (secondCorner - firstCorner).rotateRight()
        val thirdCorner = secondCorner + vector
        if (isInRange(thirdCorner) && this[thirdCorner] == '#') {
            val fourthCorner = thirdCorner + vector.rotateRight()
            if (isInRange(fourthCorner) && this[fourthCorner] == '#') {
                return true
            }
        }
        return false
    }

    fun countSquares() = trees.sumOf { t ->
        treesInRange(t.x + 1, t.y, t.y)
            .count { candidate -> isSquare(t, candidate) }
    }

    fun countRotatedSquares() = trees.sumOf { t ->
        treesInRange(t.x + 1, t.y)
            .count { candidate -> isSquare(t, candidate) }
    }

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



