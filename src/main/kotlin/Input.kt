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

import java.io.File

abstract class Input {
    abstract val text: String

    private val joinedText: String
        get() = text.filterNot { it == '\n' }

    val strings: List<String>
        get() = text.split('\n')

    val trimmed: List<String>
        get() = strings.map(String::trim).toList()

    val integers: List<Int>
        get() = strings.toInts()

    val longs: List<Long>
        get() = strings.toLongs()

    val points: List<Point>
        get() = strings.toPoints()

    val sections: List<List<String>>
        get() = strings.splitBy { it.isEmpty() }

    val integerGroups: List<List<Int>>
        get() = sections.map(List<String>::toInts)

    val longGroups: List<List<Long>>
        get() = sections.map(List<String>::toLongs)

    val wordGroups: List<List<String>>
        get() = sections.map { it.flatMap { s -> s.split(' ') } }

    val tokens: List<List<String>>
        get() = strings.map { it.split(' ') }

    val commaIntegers: List<Int>
        get() = split(',').map(String::toInt)

    val longRanges: List<LongRange>
        get() = joinedText.split(',').toLongRanges()

    fun splitGroups(delimiter: Char) = strings.map { it.split(delimiter) }
    fun split(delimiter: Char) = splitGroups(delimiter).flatten()
}

fun List<String>.toInts() = map(String::toInt)
fun List<String>.toLongs() = map(String::toLong)
fun List<String>.toPairs(delimiter: Char = '-') = map{ it.toPair(delimiter) }
fun List<String>.toLongRanges() = map(String::toLongRange)
fun List<String>.toPoints() = map(Point::invoke)

fun String.toLongRange(): LongRange {
    val components = split('-')
    require(components.size == 2)
    return LongRange(components[0].toLong(), components[1].toLong())
}

fun String.toPair(delimiter: Char = '-'): Pair<String, String> {
    val components = split(delimiter)
    require(components.size == 2)
    return components[0] to components[1]
}

fun <T> List<T>.splitBy(predicate: (T) -> Boolean): List<List<T>> {
    val result = mutableListOf<List<T>>()
    var current = mutableListOf<T>()

    for (item in this) {
        if (predicate(item)) {
            if (current.isNotEmpty()) {
                result.add(current)
                current = mutableListOf()
            }
        } else {
            current.add(item)
        }
    }

    if (current.isNotEmpty()) {
        result.add(current)
    }

    return result
}


class StringInput(string: String) : Input() {
    override val text = string.trimIndent()
}

fun stringInput(string: String) = StringInput(string)

class FileInput(private val filename: String) : Input() {
    override val text: String
        // Filter all blank lines... May come back to bite us later but guards against copy and paste errors
        get() = File(filename).readText().lines().filterNot { it.isEmpty() }.joinToString("\n")
}

fun dayInput(day: Int): FileInput = FileInput("Day $day.txt")
