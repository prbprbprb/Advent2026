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

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.test.assertEquals
import kotlin.test.assertTrue

typealias Vector = Point
data class Point(val x: Int = 0, val y: Int = 0) {
    operator fun plus(p: Point): Point = Point(x + p.x, y + p.y)
    operator fun minus(p: Point): Point = Point(x - p.x, y - p.y)
    override fun toString(): String = "($x,$y)"

    fun cardinalNeighbours() = CARDINAL_OFFSETS.map(::plus)
    fun allNeighbours(): List<Point> = NEIGHBOUR_OFFSETS.map(::plus)
    fun nineBlock() = (-1..1).flatMap { dy -> (-1..1).map { dx -> Point(x + dx, y + dy) }}

    // Vector ops (or rotations about 0,0 for Points)
    fun rotateRight() = Vector(-y, x)
    fun rotateLeft() = Vector(y, -x)

    companion object {
        operator fun invoke(string: String): Point {
            val (x, y) = string.split(',')
            return Point(x.toInt(), y.toInt())
        }
        fun cardinals() = CARDINAL_OFFSETS

        val LEFT = Point(-1, 0)
        val RIGHT = Point(1, 0)
        val UP = Point(0, -1)
        val DOWN = Point(0, 1)

        private val CARDINAL_OFFSETS = listOf( UP, DOWN, LEFT, RIGHT)
        private val DIAGONAL_OFFSETS = listOf(
            Point(-1, -1),
            Point(-1, 1),
            Point(1, -1),
            Point(1, 1)
        )

        private val NEIGHBOUR_OFFSETS = CARDINAL_OFFSETS + DIAGONAL_OFFSETS
    }
}

data class Line(val start: Point, val end: Point) {
    val xmax: Int
        get() = max(start.x, end.x)
    val xmin: Int
        get() = min(start.x, end.x)
    val ymax: Int
        get() = max(start.y, end.y)
    val ymin: Int
        get() = min(start.y, end.y)
    val gridLength: Int
        get() = (xmax - xmin) + (ymax - ymin)
    val isHorizontal
        get() = start.y == end.y
    val isVertical
        get() = start.x == end.x
    val isPerpendicular
        get() = isHorizontal || isVertical
    val deltax: Int
        get() = end.x - start.x
    val xlen: Int
        get() = xmax - xmin
    val deltay: Int
        get() = end.y - start.y
    val ylen: Int
        get() = ymax - ymin
    val xsign: Int
        get() = if (start.x <= end.x) 1 else -1
    val ysign: Int
        get() = if (start.y <= end.y) 1 else -1
    val xrange
        get(): IntRange {
            assertTrue (isHorizontal)
            return xmin  .. xmax  // Don't include the end points
        }
    val yrange
        get(): IntRange {
            assertTrue(isVertical)
            return ymin  .. ymax
        }
    val x
        get(): Int {
            assertTrue(isVertical)
            return start.x
        }
    val y
        get(): Int {
            assertTrue(isHorizontal)
            return start.y
        }

    fun points() = generateSequence(start) { if (it == end) null else it + intVector }

    fun contains(point: Point) = when {
        isHorizontal -> point.y == y && point.x in xrange
        isVertical -> point.x == x && point.y in yrange
        else -> TODO()
    }

    private val intVector: Point
        get() {
            val hcf = absHcf(xlen, ylen)
            return Point(deltax / hcf, deltay / hcf)
        }

    private fun absHcf(a: Int, b: Int) = hcf(abs(a), abs(b))

    private fun hcf(a: Int, b: Int): Int = when {
        a == 0 -> b
        b == 0 -> a
        a > b -> hcf(b, a % b)
        else -> hcf(a, b % a)
    }

//    fun rightAngleIntersection(other: Line) =
//        if (horizontal && other.vertical && other.x in xrange && y in other.yrange) {
//            Point(other.x, y)
//        } else if (vertical && other.horizontal && other.y in yrange && x in other.xrange) {
//            Point(x, other.y)
//        } else {
//            null
//        }

    override fun toString(): String = "$start->$end"

    companion object {
        fun fromString(string: String): Line {
            val (first, separator, second) = string.split(' ')
            assertEquals("->", separator)
            return Line(Point(first), Point(second))

        }
    }
}

data class Square(val p1: Point, val p2: Point) {
    val xmin = min(p1.x, p2.x)
    val xmax = max(p1.x, p2.x)
    val ymin = min(p1.y, p2.y)
    val ymax = max(p1.y, p2.y)

    fun area() = abs(xmax - xmin + 1).toLong() * abs(ymax - ymin + 1).toLong()
    fun corners() = listOf(
        Point(xmin, ymin),
        Point(xmin, ymax),
        Point(xmax, ymax),
        Point(xmax, ymin))

    // fun contains(point: Point) = point.x in bottomLeft.x..topRight.x && point.y in bottomLeft.y..topRight.y
}

