package com.jootaanim.sudoku

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * 진행 중인 판·기록·설정을 기기의 SharedPreferences 에 JSON 으로만 저장한다(서버·로그인 없음).
 */
class SudokuStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ───────────── 설정 ─────────────

    fun loadSettings(): GameSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return GameSettings()
        return runCatching { decodeSettings(raw) }.getOrElse { GameSettings() }
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit().putString(KEY_SETTINGS, encodeSettings(settings)).commit()
    }

    // ───────────── 기록 ─────────────

    fun loadStats(): GameStats {
        val raw = prefs.getString(KEY_STATS, null) ?: return GameStats()
        return runCatching { decodeStats(raw) }.getOrElse { GameStats() }
    }

    fun saveStats(stats: GameStats) {
        prefs.edit().putString(KEY_STATS, encodeStats(stats)).commit()
    }

    // ───────────── 진행 중인 판 ─────────────

    fun loadGame(): GameState? {
        val raw = prefs.getString(KEY_GAME, null) ?: return null
        return runCatching { decodeGame(raw) }.getOrNull()
    }

    fun saveGame(state: GameState) {
        prefs.edit().putString(KEY_GAME, encodeGame(state)).commit()
    }

    fun clearGame() {
        prefs.edit().remove(KEY_GAME).commit()
    }

    // ───────────── 언어 ─────────────

    fun languageTag(): String = prefs.getString(KEY_LANGUAGE, "") ?: ""

    fun setLanguageTag(tag: String) {
        if (tag.isEmpty()) prefs.edit().remove(KEY_LANGUAGE).commit()
        else prefs.edit().putString(KEY_LANGUAGE, tag).commit()
    }

    companion object {
        const val PREFS_NAME = "sudoku_prefs"
        const val KEY_SETTINGS = "sudoku_settings_v1"
        const val KEY_STATS = "sudoku_stats_v1"
        const val KEY_GAME = "sudoku_game_v1"
        const val KEY_LANGUAGE = "app_language"

        private fun csv(arr: IntArray): String = arr.joinToString(",")
        private fun parseCsv(s: String): IntArray {
            if (s.isBlank()) return IntArray(SudokuEngine.CELLS)
            val parts = s.split(",")
            return IntArray(SudokuEngine.CELLS) { i -> parts.getOrNull(i)?.trim()?.toIntOrNull() ?: 0 }
        }

        fun encodeSettings(s: GameSettings): String = JSONObject().apply {
            put("theme", s.themeMode)
            put("showMistakes", s.showMistakes)
            put("mistakeLimit", s.mistakeLimit)
            put("highlightSame", s.highlightSame)
            put("vibration", s.vibration)
        }.toString()

        fun decodeSettings(json: String): GameSettings {
            val o = JSONObject(json)
            return GameSettings(
                themeMode = o.optInt("theme", GameSettings.THEME_SYSTEM).coerceIn(0, 2),
                showMistakes = o.optBoolean("showMistakes", true),
                mistakeLimit = o.optBoolean("mistakeLimit", true),
                highlightSame = o.optBoolean("highlightSame", true),
                vibration = o.optBoolean("vibration", true),
            )
        }

        fun encodeStats(stats: GameStats): String = JSONObject().apply {
            val by = JSONObject()
            for (d in Difficulty.entries) {
                val s = stats.byDifficulty[d] ?: DifficultyStats()
                by.put(d.key, JSONObject().apply {
                    put("clears", s.clears)
                    put("bestSec", s.bestSec)
                    put("totalSec", s.totalSec)
                    put("streak", s.streak)
                    put("bestStreak", s.bestStreak)
                })
            }
            put("byDifficulty", by)
            val recent = JSONArray()
            for (r in stats.recent) {
                recent.put(JSONObject().apply {
                    put("difficulty", r.difficulty.key)
                    put("sec", r.sec)
                    put("at", r.atMillis)
                    put("mistakes", r.mistakes)
                    put("hints", r.hints)
                })
            }
            put("recent", recent)
        }.toString()

        fun decodeStats(json: String): GameStats {
            val o = JSONObject(json)
            val stats = GameStats()
            val by = o.optJSONObject("byDifficulty")
            if (by != null) {
                for (d in Difficulty.entries) {
                    val s = by.optJSONObject(d.key) ?: continue
                    stats.byDifficulty[d] = DifficultyStats(
                        clears = s.optInt("clears", 0),
                        bestSec = s.optInt("bestSec", 0),
                        totalSec = s.optLong("totalSec", 0L),
                        streak = s.optInt("streak", 0),
                        bestStreak = s.optInt("bestStreak", 0),
                    )
                }
            }
            val arr = o.optJSONArray("recent") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val r = arr.getJSONObject(i)
                stats.recent.add(
                    RecentGame(
                        difficulty = Difficulty.fromKey(r.optString("difficulty", "easy")),
                        sec = r.optInt("sec", 0),
                        atMillis = r.optLong("at", 0L),
                        mistakes = r.optInt("mistakes", 0),
                        hints = r.optInt("hints", 0),
                    )
                )
            }
            return stats
        }

        fun encodeGame(st: GameState): String = JSONObject().apply {
            put("difficulty", st.difficulty.key)
            put("givens", csv(st.givens))
            put("solution", csv(st.solution))
            put("values", csv(st.values))
            put("notes", csv(st.notes))
            put("mistakes", st.mistakes)
            put("hints", st.hintsUsed)
            put("elapsed", st.elapsedSec)
            put("selected", st.selected)
            put("noteMode", st.noteMode)
            put("paused", st.paused)
            put("completed", st.completed)
            put("limitReached", st.limitReached)
        }.toString()

        fun decodeGame(json: String): GameState? {
            val o = JSONObject(json)
            val givens = parseCsv(o.optString("givens", ""))
            val solution = parseCsv(o.optString("solution", ""))
            val values = parseCsv(o.optString("values", ""))
            val notes = parseCsv(o.optString("notes", ""))
            if (solution.count { it in 1..9 } < 60) return null
            return GameState(
                difficulty = Difficulty.fromKey(o.optString("difficulty", "easy")),
                givens = givens,
                solution = solution,
                values = values,
                notes = notes,
                mistakes = o.optInt("mistakes", 0),
                hintsUsed = o.optInt("hints", 0),
                elapsedSec = o.optInt("elapsed", 0),
                selected = o.optInt("selected", -1).coerceIn(-1, SudokuEngine.CELLS - 1),
                noteMode = o.optBoolean("noteMode", false),
                paused = o.optBoolean("paused", false),
                completed = o.optBoolean("completed", false),
                limitReached = o.optBoolean("limitReached", false),
            )
        }
    }
}
