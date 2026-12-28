/*
 * Copyright 2026 AirKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.lscythe.samples.galepod.ui.player

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class NotesParagraphsTest :
    FunSpec({

        test("each line becomes a paragraph and blank lines are dropped") {
            AnnotatedString("One.\nTwo.\n\n \nThree.\n").paragraphs().map { it.text }
                .shouldContainExactly("One.", "Two.", "Three.")
        }

        test("a paragraph keeps its own styles") {
            val notes = buildAnnotatedString {
                append("Intro\n")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Chapters") }
            }

            val span = notes.paragraphs().last().spanStyles.single()

            span.start shouldBe 0
            span.end shouldBe "Chapters".length
        }

        test("empty notes have no paragraphs") {
            AnnotatedString(" \n").paragraphs().shouldBeEmpty()
        }
    })
