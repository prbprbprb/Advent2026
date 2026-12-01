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
fun List<String>.toPairs(delimiter: Char) = map{ it.toPair(delimiter) }
fun List<String>.toLongRanges() = map(String::toLongRange)
fun List<String>.toPoints() = map(Point::invoke)

fun String.toLongRange(): LongRange {
    val components = split('-')
    check(components.size == 2)
    return LongRange(components[0].toLong(), components[1].toLong())
}

fun String.toPair(delimiter: Char): Pair<String, String> {
    val components = split('-')
    check(components.size == 2)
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
        get() = File(filename).readText()
}

fun fileInput(day: Int): FileInput {
    return FileInput("Day $day.txt")
}

private const val STRING_INPUT = """
199
200
208
210
200
207
240
269
260
263
"""

private const val GROUP_INPUT = """
1
5
4

6
2
2

3
3
4
"""

private const val WORD_INPUT = """
1 5 4

6 2
2

3
3
4
"""

private const val TOKEN_INPUT = """
1 5 4
6 2 2
5 5
1 1 1 1 1 1 1 1 1 1
"""

private const val COMMA_INPUT = """
1,5,4,6,2,2
5,5,1,1,1,1,1,1,1,1,1,1
"""

private const val RANGE_INPUT = """
11-22,95-115,998-1012,1188511880-1188511890,222220-222224,
1698522-1698528,446443-446449,38593856-38593862,565653-565659,
824824821-824824827,2121212118-2121212124"""


//fun main() {
//    val stringInput = StringInput(STRING_INPUT)
//    assertEquals(10, stringInput.strings.count())
//    assertEquals(10, stringInput.integers.count())
//    assertEquals(2256, stringInput.integers.sum())
//    assertEquals(2256L, stringInput.longs.sum())
//
//
//    val fileInput = fileInput(1)
//    assertEquals(2000, fileInput.strings.count())
//    assertEquals(2000, fileInput.integers.count())
//    assertEquals(10242509, fileInput.integers.sum())
//    assertEquals(10242509L, fileInput.longs.sum())
//
//    val groupInput = StringInput(GROUP_INPUT)
//    for (group in groupInput.stringGroups) {
//        assertEquals(10, group.sumOf(String::toInt))
//    }
//
//    val wordInput = StringInput(WORD_INPUT)
//    for (group in wordInput.wordGroups) {
//        assertEquals(10, group.sumOf(String::toInt))
//    }
//
//    val tokenInput = StringInput(TOKEN_INPUT)
//    for (tokens in tokenInput.tokens) {
//        assertEquals(10, tokens.sumOf(String::toInt))
//    }
//
//    val splitGroups = tokenInput.splitGroups(' ')
//    for (group in splitGroups) {
//        assertEquals(10, group.sumOf(String::toInt))
//    }
//
//    val split = tokenInput.split(' ')
//    assertEquals(40, split.sumOf(String::toInt))
//
//    val ints = StringInput(COMMA_INPUT).commaIntegers
//    assertEquals(40, ints.sum())
//}