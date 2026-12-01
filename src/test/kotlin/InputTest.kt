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

import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals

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
11-22,95-115,
1698522-1698528,
824824821-824824827
"""

private val RANGES = listOf(
    11L..22L,
    95L..115L,
    1698522L..1698528L,
    824824821L..824824827L,
)

private const val PAIR_INPUT = """
    abc-def
    aaa-bbb
    xyz-zyx
"""

private val PAIRS = listOf(
    "abc" to "def",
    "aaa" to "bbb",
    "xyz" to "zyx"
)

class InputTest {
    @Test
    fun stringInput() {
        val stringInput = StringInput(STRING_INPUT)
        assertEquals(10, stringInput.strings.count())
        assertEquals(10, stringInput.integers.count())
        assertEquals(2256, stringInput.integers.sum())
        assertEquals(2256L, stringInput.longs.sum())
    }

    @Test
    fun fileInput() {
        // File intentionally has trailing blanks
        val fileInput = FileInput("Test Data.txt")
        assertEquals(5, fileInput.strings.count())
        assertEquals(5, fileInput.integers.count())
        assertEquals(150, fileInput.integers.sum())
        assertEquals(150L, fileInput.longs.sum())
    }

    @Test
    fun sections() {
        val groupInput = StringInput(GROUP_INPUT)
        for (group in groupInput.sections) {
            assertEquals(10, group.sumOf(String::toInt))
        }
    }

    @Test
    fun wordGroups() {
        val wordInput = StringInput(WORD_INPUT)
        for (group in wordInput.wordGroups) {
            assertEquals(10, group.sumOf(String::toInt))
        }
    }

    @Test
    fun tokens() {
        val tokenInput = StringInput(TOKEN_INPUT)
        for (tokens in tokenInput.tokens) {
            assertEquals(10, tokens.sumOf(String::toInt))
        }

        val splitGroups = tokenInput.splitGroups(' ')
        for (group in splitGroups) {
            assertEquals(10, group.sumOf(String::toInt))
        }

        val split = tokenInput.split(' ')
        assertEquals(40, split.sumOf(String::toInt))
    }

    @Test
    fun commaIntegers() {
        val ints = StringInput(COMMA_INPUT).commaIntegers
        assertEquals(40, ints.sum())
    }

    @Test
    fun stringToPair() {
        val expected = "abc" to "def"
        assertEquals(expected, "abc-def".toPair())
        assertEquals(expected, "abc-def".toPair('-'))
        assertEquals(expected, "abc.def".toPair('.'))
        assertThrows<IllegalArgumentException> { "abc.def".toPair() }
    }

    @Test
    fun toPairs() {
        val pairs = StringInput(PAIR_INPUT).strings.toPairs()
        assertEquals(expected = PAIRS, pairs)
    }

    @Test
    fun toLongRanges() {
        val ranges = StringInput(RANGE_INPUT).longRanges
        assertEquals(RANGES, ranges)
    }
}
