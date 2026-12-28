package com.jootaanim.sudoku

/** 난이도 4단계. */
enum class Difficulty(val key: String) {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard"),
    EXPERT("expert");

    companion object {
        fun fromKey(key: String?): Difficulty = entries.firstOrNull { it.key == key } ?: EASY
    }
}

/** 생성된 퍼즐 한 판 — [givens] 는 81칸 문제(0=빈칸), [solution] 은 유일한 정답. */
class Puzzle(
    val givens: IntArray,
    val solution: IntArray,
    val difficulty: Difficulty,
)

/** 실행 취소용 스냅샷 — 되돌리기 한 번에 셀 값·메모·실수·힌트 수를 함께 복원한다. */
class UndoSnapshot(
    val values: IntArray,
    val notes: IntArray,
    val mistakes: Int,
    val hintsUsed: Int,
)

/** 진행 중인 한 판의 상태. */
class GameState(
    var difficulty: Difficulty = Difficulty.EASY,
    var givens: IntArray = IntArray(SudokuEngine.CELLS),
    var solution: IntArray = IntArray(SudokuEngine.CELLS),
    var values: IntArray = IntArray(SudokuEngine.CELLS),
    var notes: IntArray = IntArray(SudokuEngine.CELLS),
    var mistakes: Int = 0,
    var hintsUsed: Int = 0,
    var elapsedSec: Int = 0,
    var selected: Int = -1,
    var noteMode: Boolean = false,
    var paused: Boolean = false,
    var completed: Boolean = false,
    var limitReached: Boolean = false,
    val undo: MutableList<UndoSnapshot> = ArrayList(),
) {
    fun isGiven(index: Int): Boolean = givens[index] != 0

    fun isWrong(index: Int): Boolean = values[index] != 0 && values[index] != solution[index]

    fun emptyCount(): Int = (0 until SudokuEngine.CELLS).count { values[it] == 0 }
}

/** 사용자 설정. */
data class GameSettings(
    var themeMode: Int = THEME_SYSTEM,
    var showMistakes: Boolean = true,
    var mistakeLimit: Boolean = true,
    var highlightSame: Boolean = true,
    var vibration: Boolean = true,
) {
    companion object {
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2
    }
}

/** 난이도별 기록. */
data class DifficultyStats(
    var clears: Int = 0,
    var bestSec: Int = 0, // 0 = 기록 없음
    var totalSec: Long = 0L,
    var streak: Int = 0,
    var bestStreak: Int = 0,
) {
    fun avgSec(): Int = if (clears <= 0) 0 else (totalSec / clears).toInt()
}

/** 최근 완성 기록 한 줄. */
data class RecentGame(
    val difficulty: Difficulty,
    val sec: Int,
    val atMillis: Long,
    val mistakes: Int,
    val hints: Int,
)

/** 전체 기록. */
data class GameStats(
    val byDifficulty: MutableMap<Difficulty, DifficultyStats> = LinkedHashMap(),
    val recent: MutableList<RecentGame> = ArrayList(),
) {
    operator fun get(d: Difficulty): DifficultyStats =
        byDifficulty.getOrPut(d) { DifficultyStats() }

    fun totalClears(): Int = Difficulty.entries.sumOf { byDifficulty[it]?.clears ?: 0 }

    fun bestStreakOverall(): Int = Difficulty.entries.maxOfOrNull { byDifficulty[it]?.bestStreak ?: 0 } ?: 0
}
