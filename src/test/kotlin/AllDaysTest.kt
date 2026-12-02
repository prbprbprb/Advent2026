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

import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import java.io.File
import java.lang.reflect.InvocationTargetException

/**
 * Runs every day's `main`, so that `./gradlew test` re-checks the `assertEquals` calls in each solved day.
 *
 * `Day N.kt` compiles to the file facade class `Day_NKt`; days with no such class are not written yet and get
 * no test. Days whose input file is missing (it is gitignored) are skipped rather than failed.
 */
class AllDaysTest {
    @TestFactory
    fun allDays(): List<DynamicTest> =
        (1..25).mapNotNull { day ->
            val facade = facadeClass(day) ?: return@mapNotNull null
            dynamicTest("Day $day") { runMain(day, facade) }
        }

    private fun facadeClass(day: Int): Class<*>? =
        try {
            Class.forName("Day_${day}Kt")
        } catch (_: ClassNotFoundException) {
            null
        }

    private fun runMain(day: Int, facade: Class<*>) {
        assumeTrue(File("Day $day.txt").exists(), "No input file for day $day")
        val main = facade.getMethod("main", Array<String>::class.java)
        try {
            main.invoke(null, arrayOf<String>())
        } catch (e: InvocationTargetException) {
            throw e.cause ?: e
        }
    }
}
