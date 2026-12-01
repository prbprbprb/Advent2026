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


open class Grid<T> (val data:Array<Array<T>>) {
    val xsize = data[0].size
    val ysize = data.size
    val size = Vector(xsize, ysize)
    val xRange = 0 until  xsize
    val yRange = 0 until ysize

    init {
        val widths = data.map { it.size }.distinct()
        check(widths.size == 1, { "Inconsistent widths: $widths" })
    }

    open operator fun get(x: Int, y: Int): T = data[y][x]
    open operator fun get(point: Point): T = get(point.x, point.y)
    open operator fun set(x: Int, y: Int, value: T) { data[y][x] = value }
    open operator fun set(point: Point, value: T) = set(point.x, point.y, value)

    open operator fun set(line: Line, value: T) = line.points().forEach { p -> set(p, value) }

    fun firstOrNull(value: T) = points().firstOrNull { this[it] == value }

    fun cardinalNeighbours(p: Point) = p.cardinalNeighbours().filter { isInRange(it) }
    fun allNeighbours(p: Point) = p.allNeighbours().filter { isInRange(it) }

    fun neighbourValues(p: Point) = cardinalNeighbours(p).map { get(it) }
    fun allNeighbourValues(p: Point) = allNeighbours(p).map { get(it) }

    fun getOrElse(p: Point, default: Int = 0) = getOrElse(p.x, p.y, default)
    fun getOrElse(x: Int, y: Int, default: Int = 0) = if (isInRange(x, y)) get(x, y) else default
    fun isInRange(p: Point) = isInRange(p.x, p.y)
    fun isInRange(x: Int, y: Int) = (x in 0 until xsize) && (y in 0 until ysize)


    override fun toString(): String = data.map { it.asList().toString() + "\n" }.toString()

    fun values() = data.flatMap(Array<T>::asIterable)

    private fun nextPoint(p: Point): Point? = when {
        p.x < xsize - 1 -> Point(p.x + 1, p.y)
        p.y < ysize - 1 -> Point(0, p.y + 1)
        else -> null
    }

    fun points() = generateSequence(Point(0,0)) { p -> nextPoint(p)}
    private fun nextRowPoint(p: Point) = if (p.x < xsize - 1) Point(p.x + 1, p.y) else null
    private fun nextColumnPoint(p: Point) = if (p.y < ysize - 1) Point(p.x, p.y + 1) else null
    fun row(row: Int) = generateSequence(Point(0, row)) { p -> nextRowPoint(p) }
    fun column(column: Int) = generateSequence(Point(column, 0)) { p -> nextColumnPoint(p) }


    fun setRow(y: Int, value: T) = (0 until xsize).forEach { x -> set(x, y, value) }
    fun setColumn(x: Int, value: T) = (0 until ysize).forEach { y -> set(x, y, value) }
    fun copyIn(input: Grid<T>, x: Int, y: Int) = input.points().forEach { p ->
        this[x + p.x, y + p.y] = input[p]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Grid<T>) return false
        if (!data.contentDeepEquals(other.data)) return false

        return true
    }

    override fun hashCode() = data.contentDeepHashCode()

    companion object {
        inline operator fun <reified T> invoke(xSize: Int, ySize: Int, initial: T): Grid<T> {
            return Grid(Array(ySize) { Array(xSize) { initial } })
        }
    }
}

open class IntGrid(data: Array<Array<Int>>) : Grid<Int>(data) {
    fun sum() = values().sum()
    fun increment(point: Point, amount: Int = 1) = set(point, get(point) + amount)

    open fun embiggen(extra: Int, newValue: Int = 0): IntGrid {
        val result = IntGrid(xsize + extra * 2, ysize + extra * 2, newValue)
        result.copyIn(this, extra, extra)
        return result
    }

    companion object {
        operator fun invoke(xSize: Int, ySize: Int, initial: Int = 0): IntGrid {
            return IntGrid(Array(ySize) { Array(xSize) { initial } })
        }
        operator fun invoke(size: Vector, initial: Int = 0): IntGrid = invoke(size.x, size.y, initial)
    }
}

open class LongGrid(data: Array<Array<Long>>) : Grid<Long>(data) {
    fun sum() = values().sum()
    fun increment(point: Point, amount: Long = 1) = set(point, get(point) + amount)

    companion object {
        operator fun invoke(xSize: Int, ySize: Int, initial: Long = 0): LongGrid {
            return LongGrid(Array(ySize) { Array(xSize) { initial } })
        }
        operator fun invoke(size: Vector, initial: Long = 0): LongGrid = invoke(size.x, size.y, initial)
    }
}


class CharacterGrid(data: Array<Array<Char>>) : Grid<Char>(data) {
    override fun toString(): String = data.joinToString(separator = "\n") { row ->
        row.joinToString(separator = "")
    }

    companion object {
        operator fun invoke(xSize: Int, ySize: Int, initial: Char = ' ')
                = CharacterGrid(Array(ySize) { Array(xSize) { initial } })

        operator fun invoke(strings: List<String>)
                = CharacterGrid(strings.map { it.toList().toTypedArray() }.toTypedArray())

        operator fun invoke(input: Input) = invoke(input.strings)
    }
}

class MappedCharGrid(data: Array<Array<Int>>, private val charToInt: Map<Char, Int> = DEFAULT_MAP) : IntGrid(data) {
    private val intToChar = charToInt.map { it.value to it.key }.toMap()


    override fun toString(): String = data.joinToString(separator = "\n") { row ->
        row.map { v -> intToChar.getValue(v) }.joinToString(separator = "")
    }

    // fun emptyCopy() = MappedCharGrid(xsize, ysize, charToInt)
    override fun embiggen(extra: Int, newValue: Int)
            = MappedCharGrid(super.embiggen(extra, newValue).data, charToInt)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MappedCharGrid) return false
        if (!super.equals(other)) return false

        if (charToInt != other.charToInt) return false

        return true
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + charToInt.hashCode()
        return result
    }

    companion object {
        fun fromDigits(lines: List<String>) = invoke(lines, DIGIT_MAP)

        operator fun invoke(lines: List<String>, map: Map<Char, Int> = DEFAULT_MAP): MappedCharGrid {
            return MappedCharGrid(Array(lines.size) {
                lines[it].map { c -> map.getValue(c) }.toTypedArray()
            }, map)
        }

        private val DEFAULT_MAP = mapOf( '.' to 0, '#' to 1)

        private val DIGIT_MAP = mapOf(
            '0' to 0,
            '1' to 1,
            '2' to 2,
            '3' to 3,
            '4' to 4,
            '5' to 5,
            '6' to 6,
            '7' to 7,
            '8' to 8,
            '9' to 9
        )
    }
}