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

// Double length list of waypoints so we can wrap using modulo arithmetic rather than testing inline
private const val WAYPOINTS = "roygbvroygbv"
private const val NUM_WAYPOINTS = WAYPOINTS.length / 2
private fun distance(program: String): Int {
    var distance = 0
    var offset = 0

    program.forEach { c ->
        val next = WAYPOINTS.indexOf(c, offset + 1)
        distance += next - offset
        offset = next % NUM_WAYPOINTS
    }
    return distance
}

// Waypoints in "furthest" order, i.e. if we start on red, then we want all the reds next,
// then when we run out of reds, all the violets etc
private const val FURTHEST = "rvbgyo"
private fun optimise(program: String): String = FURTHEST
    .map { c -> c.toString().repeat(program.count { it == c }) }
    .joinToString(separator = "")

private fun maxDistance(program: String) = distance(optimise(program))

fun main() {
    assertEquals(16, distance("obbvb"))
    assertEquals(11, distance("roygbv"))
    assertEquals(30, distance("vbgyor"))
    assertEquals(35, distance("vvvvvv"))

    assertEquals(32, maxDistance("rybryb"))
    assertEquals(33, maxDistance("vrvbvg"))
    assertEquals(55, maxDistance("groovyyoyo"))
    assertEquals(103, maxDistance("roygbvroygbvroygbv"))

    val program = dayInput(2).text
    assertEquals(3690, distance(program))
    assertEquals(6115, maxDistance(program))
}

