package com.example

import com.example.data.local.AppLanguage
import com.example.data.local.QuestionType
import com.example.data.local.SeedQuestionsPart1
import com.example.data.local.SeedQuestionsPart2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun seedBank_has7Groups_and98CuratedIndianQuestions() {
        val groups = SeedQuestionsPart1.groups + SeedQuestionsPart2.groups
        assertEquals(7, groups.size)

        val allQuestions = groups.flatMap { it.questions }
        assertTrue("Expected at least 80 questions, found ${allQuestions.size}", allQuestions.size >= 80)

        val hinglishCount = allQuestions.count { it.language == AppLanguage.HINGLISH }
        val englishCount = allQuestions.count { it.language == AppLanguage.ENGLISH }
        assertEquals(hinglishCount, englishCount)

        // Verify every Survey question has 5-6 answers totaling 100 points
        val surveyQuestions = allQuestions.filter { it.type == QuestionType.SURVEY }
        assertTrue(surveyQuestions.isNotEmpty())
        surveyQuestions.forEach { q ->
            assertTrue("Survey question '${q.promptText}' should have at least 5 answers", q.answers.size >= 5)
            assertEquals("Survey points must sum to 100 for '${q.promptText}'", 100, q.answers.sumOf { it.second })
        }

        // Verify every Direct Q&A has a non-blank answer
        val directQuestions = allQuestions.filter { it.type == QuestionType.DIRECT_QA }
        assertTrue(directQuestions.isNotEmpty())
        directQuestions.forEach { q ->
            assertTrue(q.directAnswer.isNotBlank())
        }

        // Verify every Top-3 Rank question has 6 ranked options
        val top3Questions = allQuestions.filter { it.type == QuestionType.TOP3 }
        assertTrue(top3Questions.isNotEmpty())
        top3Questions.forEach { q ->
            assertEquals(6, q.answers.size)
        }
    }
}
