package com.example.data.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LearningProgressState(
    val completedLessonIds: Set<String> = emptySet(),
    val bestQuizScores: Map<String, Int> = emptyMap()
)

/**
 * Stores Learn-to-Trade academy completion and quiz scores per user directly on device
 * so beginners can study, take quizzes, and track progress even completely offline.
 */
class LearningProgressRepository(
    context: Context,
    userId: String = "local"
) {
    private val safeKey = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "local" }
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        "pipluxe_learning_$safeKey",
        Context.MODE_PRIVATE
    )

    private val _progress = MutableStateFlow(load())
    val progress: StateFlow<LearningProgressState> = _progress.asStateFlow()

    private fun load(): LearningProgressState {
        val completed = prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet().orEmpty()
        val scores = mutableMapOf<String, Int>()
        prefs.all.forEach { (k, v) ->
            if (k.startsWith(PREFIX_SCORE) && v is Int) {
                scores[k.removePrefix(PREFIX_SCORE)] = v
            }
        }
        return LearningProgressState(completedLessonIds = completed, bestQuizScores = scores)
    }

    fun markLessonCompleted(lessonId: String) {
        if (lessonId.isBlank()) return
        val next = _progress.value.completedLessonIds + lessonId
        prefs.edit().putStringSet(KEY_COMPLETED, next).apply()
        _progress.update { it.copy(completedLessonIds = next) }
    }

    fun recordQuizScore(lessonId: String, scorePercent: Int, passed: Boolean) {
        if (lessonId.isBlank()) return
        val clamped = scorePercent.coerceIn(0, 100)
        val prevBest = _progress.value.bestQuizScores[lessonId] ?: 0
        val nextBest = maxOf(prevBest, clamped)
        val editor = prefs.edit().putInt("$PREFIX_SCORE$lessonId", nextBest)
        val nextCompleted = if (passed) {
            (_progress.value.completedLessonIds + lessonId).also {
                editor.putStringSet(KEY_COMPLETED, it)
            }
        } else {
            _progress.value.completedLessonIds
        }
        editor.apply()
        _progress.update {
            it.copy(
                completedLessonIds = nextCompleted,
                bestQuizScores = it.bestQuizScores + (lessonId to nextBest)
            )
        }
    }

    fun resetProgress() {
        prefs.edit().clear().apply()
        _progress.value = LearningProgressState()
    }

    companion object {
        private const val KEY_COMPLETED = "completed_lessons"
        private const val PREFIX_SCORE = "quiz_score_"
    }
}
