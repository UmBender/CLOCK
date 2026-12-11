package com.clockxtreme.alarm.missions

import com.clockxtreme.alarm.data.MissionDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MissionGeneratorsTest {

    @Test
    fun mathProblemsProduceValidPositiveAnswersAcrossDifficulties() {
        val random = Random(42)
        for (difficulty in MissionDifficulty.entries) {
            repeat(50) {
                val problem = MissionGenerators.generateMathProblem(difficulty, random)
                assertTrue("Expression should not be blank", problem.expression.isNotBlank())
                assertTrue("Answer should be non-negative: ${problem.expression} = ${problem.answer}", problem.answer >= 0)
            }
        }
    }

    @Test
    fun captchaValidationRespectsDifficultyCaseSensitivity() {
        val code = "AbC7X"
        assertTrue(MissionGenerators.validateCaptcha(code, "abc7x", MissionDifficulty.EASY))
        assertTrue(MissionGenerators.validateCaptcha(code, "ABC7X", MissionDifficulty.MEDIUM))
        assertFalse(MissionGenerators.validateCaptcha(code, "abc7x", MissionDifficulty.HARD))
        assertTrue(MissionGenerators.validateCaptcha(code, "AbC7X", MissionDifficulty.HARD))
    }

    @Test
    fun memoryPuzzleMatchesDifficultyGridAndTileCounts() {
        val random = Random(99)

        val easy = MissionGenerators.generateMemoryPuzzle(MissionDifficulty.EASY, random)
        assertEquals(3, easy.gridSize)
        assertEquals(4, easy.targetIndices.size)
        assertTrue(easy.targetIndices.all { it in 0 until 9 })

        val medium = MissionGenerators.generateMemoryPuzzle(MissionDifficulty.MEDIUM, random)
        assertEquals(4, medium.gridSize)
        assertEquals(5, medium.targetIndices.size)
        assertTrue(medium.targetIndices.all { it in 0 until 16 })

        val hard = MissionGenerators.generateMemoryPuzzle(MissionDifficulty.HARD, random)
        assertEquals(4, hard.gridSize)
        assertEquals(7, hard.targetIndices.size)
        assertTrue(hard.targetIndices.all { it in 0 until 16 })
    }

    @Test
    fun shakeThresholdsIncreaseWithDifficulty() {
        val easy = MissionGenerators.shakeThresholdG(MissionDifficulty.EASY)
        val medium = MissionGenerators.shakeThresholdG(MissionDifficulty.MEDIUM)
        val hard = MissionGenerators.shakeThresholdG(MissionDifficulty.HARD)
        assertTrue(easy < medium && medium < hard)
    }
}
