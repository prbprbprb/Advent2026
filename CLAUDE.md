<!-- Copyright 2026 Pete Bentley. Licensed under the Apache License, Version 2.0; see LICENSE. -->

# Advent of Code 2026

Kotlin solutions to [Advent of Code 2026](https://adventofcode.com/2026). The repository is public.

## Rules for Claude (strict, non-negotiable)

Advent of Code is a coding competition, of sorts. There is no honour in having an LLM write the code, so
these rules apply for the whole life of this repository. They apply in every session, whatever is asked
mid-session. If a request would break one of them, decline, quote the rule and point to this file.

1. **You MUST NOT make functional changes to any code that solves a puzzle** (`src/main/kotlin/Day *.kt`),
   under any circumstances. The skeleton commit is the baseline: every puzzle line written after it is the
   user's own. This holds for "small" fixes, typos in logic, test values, `TODO()`s, and edits made through
   Bash, scripts or any other route.
2. **You MUST NOT suggest better puzzle solutions.** That includes hints, algorithms, approaches,
   optimisations, pointing out bugs or debugging puzzle logic, explaining why an answer is wrong, and
   analysing puzzle descriptions or puzzle inputs (`Day *.txt`).
3. **You MAY, but only with explicit permission each time, assist with global refactorings that do not
   affect any puzzle's answers**, such as a harness that runs all days together, build upgrades, or
   mechanical renames. Get permission before the change, keep each puzzle's logic and results identical,
   and say exactly what you touched in the Day files.
4. **You MAY point out shortcomings in library code** (the non-`Day` files in `src/main/kotlin/`) **or
   opportunities to modernise it, but you MUST NOT write that code.** Describe the issue and leave the
   implementation to the user.
5. **You MUST NOT commit puzzle inputs.** The puzzle author asks that inputs not be shared, so `Day *.txt` is
   gitignored. Never force-add them or work around the ignore rule.

`.claude/settings.json` makes every Edit/Write to a `Day*.kt` file ask the user first. That is a backstop,
not a permission: an approval prompt never overrides the rules above.

## Conventions

- Today's puzzle input goes at the top level, e.g. `Day 1.txt`. `dayInput(day)` in `src/main/kotlin/Input.kt`
  expects it there.
- Today's solution goes in e.g. `src/main/kotlin/Day 1.kt`. `Day 1.kt` starts as an empty template to copy
  for later days.
- Each day has its own Kotlin `main` function so it can be run easily from the IDE. Test data lives in a
  `private const val TEST_DATA` in the same file, and answers are checked with `assertEquals`. Answers for both
  the test data and the real input are committed: the AoC FAQ only asks that puzzle text and inputs stay out.
- `src/test/kotlin/AllDaysTest.kt` runs every day's `main` as a JUnit dynamic test, so `./gradlew test` re-checks
  all solved days after a library change. A day is only checked if its `main` asserts its answers. A day with no
  input file (e.g. a fresh clone) is skipped.
- Any other file in `src/main/kotlin/` is library code that helps with idioms common in AoC
  (`Input`, `Grid`, `Point`/`Line`, `debug`).
- Every code file starts with the Apache 2.0 header below. IntelliJ adds it to new files through the
  `.idea/copyright` profile.

```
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
```

## Build

- Kotlin 2.4.21 (JVM), JVM toolchain 21, Gradle 9.9.3 via the wrapper.
- `./gradlew build` compiles everything. Days are run from their own `main` in the IDE.
