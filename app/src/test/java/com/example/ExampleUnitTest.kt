package com.example

import com.example.data.local.AppLanguage
import com.example.data.local.QuestionType
import com.example.data.local.SeedQuestionsPart1
import com.example.data.local.SeedQuestionsPart2
import com.example.data.local.SeedQuestionsPart3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun seedBank_has7Groups_and126ResearchGradeIndianQuestions() {
        val groups = SeedQuestionsPart1.groups + SeedQuestionsPart2.groups + SeedQuestionsPart3.groups
        assertEquals(7, groups.size)

        val allQuestions = groups.flatMap { it.questions }
        assertTrue("Expected at least 120 questions, found ${allQuestions.size}", allQuestions.size >= 120)
        assertEquals(126, allQuestions.size)

        val hinglishCount = allQuestions.count { it.language == AppLanguage.HINGLISH }
        val englishCount = allQuestions.count { it.language == AppLanguage.ENGLISH }
        assertEquals(hinglishCount, englishCount)

        // Verify every Survey question has 5-6 answers totaling EXACTLY 100 points,
        // non-increasing descending curve (never flat), and non-blank synonym hints
        val surveyQuestions = allQuestions.filter { it.type == QuestionType.SURVEY }
        assertTrue(surveyQuestions.isNotEmpty())
        surveyQuestions.forEach { q ->
            assertTrue("Survey question '${q.promptText}' should have 5 or 6 answers", q.answers.size in 5..6)
            val points = q.answers.map { it.points }
            assertEquals("Survey points must sum to 100 for '${q.promptText}'", 100, points.sum())
            assertTrue("Top answer must be strictly larger than bottom answer for '${q.promptText}'", points.first() > points.last())
            for (i in 0 until points.lastIndex) {
                assertTrue(
                    "Survey points must be descending/non-increasing for '${q.promptText}': $points",
                    points[i] >= points[i + 1]
                )
            }
            q.answers.forEach { ans ->
                assertTrue("Synonym hints missing on '${ans.text}' in '${q.promptText}'", ans.synonymHints.isNotBlank())
            }
        }

        // Verify every Direct Q&A has a non-blank answer
        val directQuestions = allQuestions.filter { it.type == QuestionType.DIRECT_QA }
        assertTrue(directQuestions.isNotEmpty())
        directQuestions.forEach { q ->
            assertTrue("Direct answer blank for '${q.promptText}'", q.directAnswer.isNotBlank())
        }

        // Verify every Top-3 Rank question has 6 ranked options with synonym hints
        val top3Questions = allQuestions.filter { it.type == QuestionType.TOP3 }
        assertTrue(top3Questions.isNotEmpty())
        top3Questions.forEach { q ->
            assertEquals("Top-3 must have 6 options for '${q.promptText}'", 6, q.answers.size)
            q.answers.forEach { ans ->
                assertTrue("Top-3 synonym hints missing on '${ans.text}'", ans.synonymHints.isNotBlank())
            }
        }
    }
}
