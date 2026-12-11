package com.clockxtreme.alarm.missions

import com.clockxtreme.alarm.data.MissionDifficulty
import kotlin.random.Random

data class MathProblem(
    val expression: String,
    val answer: Int
)

data class MemoryPuzzle(
    val gridSize: Int,
    val targetIndices: Set<Int>
)

object MissionGenerators {

    private const val CAPTCHA_EASY_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CAPTCHA_HARD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789"

    fun generateMathProblem(
        difficulty: MissionDifficulty,
        random: Random = Random.Default
    ): MathProblem {
        return when (difficulty) {
            MissionDifficulty.EASY -> {
                val a = random.nextInt(5, 30)
                val b = random.nextInt(3, 25)
                if (random.nextBoolean()) {
                    MathProblem("$a + $b", a + b)
                } else {
                    val hi = maxOf(a, b)
                    val lo = minOf(a, b)
                    MathProblem("$hi - $lo", hi - lo)
                }
            }

            MissionDifficulty.MEDIUM -> {
                when (random.nextInt(3)) {
                    0 -> {
                        val a = random.nextInt(25, 95)
                        val b = random.nextInt(15, 85)
                        MathProblem("$a + $b", a + b)
                    }
                    1 -> {
                        val a = random.nextInt(40, 120)
                        val b = random.nextInt(12, a)
                        MathProblem("$a - $b", a - b)
                    }
                    else -> {
                        val a = random.nextInt(4, 15)
                        val b = random.nextInt(3, 12)
                        MathProblem("$a × $b", a * b)
                    }
                }
            }

            MissionDifficulty.HARD -> {
                val a = random.nextInt(6, 19)
                val b = random.nextInt(4, 14)
                val c = random.nextInt(10, 60)
                if (random.nextBoolean()) {
                    MathProblem("($a × $b) + $c", (a * b) + c)
                } else {
                    val product = a * b
                    val sub = minOf(c, product - 1)
                    MathProblem("($a × $b) - $sub", product - sub)
                }
            }
        }
    }

    fun generateCaptcha(
        difficulty: MissionDifficulty,
        random: Random = Random.Default
    ): String {
        val (length, alphabet) = when (difficulty) {
            MissionDifficulty.EASY -> 5 to CAPTCHA_EASY_CHARS
            MissionDifficulty.MEDIUM -> 7 to CAPTCHA_EASY_CHARS
            MissionDifficulty.HARD -> 9 to CAPTCHA_HARD_CHARS
        }
        return buildString(length) {
            repeat(length) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
    }

    fun validateCaptcha(expected: String, input: String, difficulty: MissionDifficulty): Boolean {
        val trimmed = input.trim()
        return if (difficulty == MissionDifficulty.HARD) {
            trimmed == expected
        } else {
            trimmed.equals(expected, ignoreCase = true)
        }
    }

    fun generateMemoryPuzzle(
        difficulty: MissionDifficulty,
        random: Random = Random.Default
    ): MemoryPuzzle {
        val (gridSize, targetCount) = when (difficulty) {
            MissionDifficulty.EASY -> 3 to 4
            MissionDifficulty.MEDIUM -> 4 to 5
            MissionDifficulty.HARD -> 4 to 7
        }
        val totalCells = gridSize * gridSize
        val indices = (0 until totalCells).shuffled(random).take(targetCount).toSet()
        return MemoryPuzzle(gridSize = gridSize, targetIndices = indices)
    }

    fun shakeThresholdG(difficulty: MissionDifficulty): Float = when (difficulty) {
        MissionDifficulty.EASY -> 1.8f
        MissionDifficulty.MEDIUM -> 2.3f
        MissionDifficulty.HARD -> 2.9f
    }
}
