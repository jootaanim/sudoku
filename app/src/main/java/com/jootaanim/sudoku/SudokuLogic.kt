package com.jootaanim.sudoku

/** 숫자 입력 결과 — 화면이 알맞은 반응(진동·안내 메시지·완성 처리)을 고르도록 돌려준다. */
enum class InputResult {
    BLOCKED,   // 일시정지·완성·실수 초과·칸 미선택
    GIVEN,     // 처음부터 주어진 숫자 칸
    SAME,      // 이미 같은 숫자가 들어 있음
    NOTE,      // 메모 토글
    CORRECT,   // 맞는 숫자
    WRONG,     // 틀린 숫자(실수 표시 켜짐)
    COMPLETED, // 이 입력으로 퍼즐 완성
    LIMIT_REACHED, // 실수 3회 도달
}

/** 스도쿠 한 판의 규칙 전이(순수 함수 모음). */
object GameLogic {

    const val MISTAKE_LIMIT = 3
    const val MAX_UNDO = 200

    fun newGame(puzzle: Puzzle): GameState = GameState(
        difficulty = puzzle.difficulty,
        givens = puzzle.givens.copyOf(),
        solution = puzzle.solution.copyOf(),
        values = puzzle.givens.copyOf(),
        notes = IntArray(SudokuEngine.CELLS),
        mistakes = 0,
        hintsUsed = 0,
        elapsedSec = 0,
        selected = -1,
        noteMode = false,
        paused = false,
        completed = false,
        limitReached = false,
        undo = ArrayList(),
    )

    /** 같은 퍼즐을 처음부터 다시 (실수·시간·메모 초기화). */
    fun restart(state: GameState): GameState = GameState(
        difficulty = state.difficulty,
        givens = state.givens.copyOf(),
        solution = state.solution.copyOf(),
        values = state.givens.copyOf(),
        notes = IntArray(SudokuEngine.CELLS),
    )

    fun select(state: GameState, index: Int): Boolean {
        if (index !in 0 until SudokuEngine.CELLS) return false
        if (state.paused || state.limitReached) return false
        state.selected = index
        return true
    }

    fun toggleNoteMode(state: GameState): Boolean {
        if (state.completed || state.limitReached) return false
        state.noteMode = !state.noteMode
        return state.noteMode
    }

    private fun pushUndo(state: GameState) {
        state.undo.add(
            UndoSnapshot(
                values = state.values.copyOf(),
                notes = state.notes.copyOf(),
                mistakes = state.mistakes,
                hintsUsed = state.hintsUsed,
            )
        )
        while (state.undo.size > MAX_UNDO) state.undo.removeAt(0)
    }

    private fun isSolved(state: GameState): Boolean {
        for (i in 0 until SudokuEngine.CELLS) {
            if (state.values[i] != state.solution[i]) return false
        }
        return true
    }

    fun input(state: GameState, digit: Int, settings: GameSettings): InputResult {
        if (digit !in 1..9) return InputResult.BLOCKED
        if (state.completed || state.limitReached || state.paused) return InputResult.BLOCKED
        val idx = state.selected
        if (idx !in 0 until SudokuEngine.CELLS) return InputResult.BLOCKED
        if (state.isGiven(idx)) return InputResult.GIVEN

        if (state.noteMode) {
            if (state.values[idx] != 0) return InputResult.SAME
            val bit = 1 shl digit
            pushUndo(state)
            state.notes[idx] = state.notes[idx] xor bit
            return InputResult.NOTE
        }

        if (state.values[idx] == digit) return InputResult.SAME

        pushUndo(state)
        state.values[idx] = digit
        state.notes[idx] = 0
        val correct = digit == state.solution[idx]
        if (correct) {
            // 같은 행·열·박스의 메모에서 이 숫자를 지운다.
            val bit = (1 shl digit).inv()
            for (p in SudokuEngine.peers(idx)) state.notes[p] = state.notes[p] and bit
            if (isSolved(state)) {
                state.completed = true
                state.paused = false
                state.selected = -1
                return InputResult.COMPLETED
            }
            return InputResult.CORRECT
        }
        // 틀린 숫자
        if (settings.showMistakes) {
            state.mistakes++
            if (settings.mistakeLimit && state.mistakes >= MISTAKE_LIMIT) {
                state.limitReached = true
                return InputResult.LIMIT_REACHED
            }
            return InputResult.WRONG
        }
        return InputResult.WRONG
    }

    fun erase(state: GameState): Boolean {
        if (state.completed || state.limitReached || state.paused) return false
        val idx = state.selected
        if (idx !in 0 until SudokuEngine.CELLS) return false
        if (state.isGiven(idx)) return false
        if (state.values[idx] == 0 && state.notes[idx] == 0) return false
        pushUndo(state)
        state.values[idx] = 0
        state.notes[idx] = 0
        return true
    }

    fun undo(state: GameState): Boolean {
        if (state.paused) return false
        val snap = state.undo.removeLastOrNull() ?: return false
        System.arraycopy(snap.values, 0, state.values, 0, SudokuEngine.CELLS)
        System.arraycopy(snap.notes, 0, state.notes, 0, SudokuEngine.CELLS)
        state.mistakes = snap.mistakes
        state.hintsUsed = snap.hintsUsed
        state.limitReached = false
        state.completed = false
        return true
    }

    /** 힌트 — 채운 칸 번호를 돌려준다. 줄 빈칸이 없으면 -1. */
    fun hint(state: GameState): Int {
        if (state.completed || state.limitReached || state.paused) return -1
        val target = SudokuEngine.hintTarget(state.givens, state.values, state.solution, state.selected)
        if (target < 0) return -1
        pushUndo(state)
        state.values[target] = state.solution[target]
        state.notes[target] = 0
        val bit = (1 shl state.values[target]).inv()
        for (p in SudokuEngine.peers(target)) state.notes[p] = state.notes[p] and bit
        state.hintsUsed++
        state.selected = target
        if (isSolved(state)) {
            state.completed = true
            state.paused = false
        }
        return target
    }

    /** 진행 중인 판이 있는지(완성 전). */
    fun inProgress(state: GameState): Boolean = !state.completed
}

/** 기록·통계 갱신 규칙. */
object StatsLogic {

    /** 완성했을 때 기록을 갱신한다. */
    fun recordCompletion(stats: GameStats, state: GameState, atMillis: Long) {
        val s = stats[state.difficulty]
        s.clears++
        s.totalSec += state.elapsedSec
        if (s.bestSec == 0 || state.elapsedSec < s.bestSec) s.bestSec = state.elapsedSec
        s.streak++
        if (s.streak > s.bestStreak) s.bestStreak = s.streak
        stats.recent.add(
            0,
            RecentGame(
                difficulty = state.difficulty,
                sec = state.elapsedSec,
                atMillis = atMillis,
                mistakes = state.mistakes,
                hints = state.hintsUsed,
            )
        )
        while (stats.recent.size > MAX_RECENT) stats.recent.removeAt(stats.recent.size - 1)
    }

    /** 실수 3회로 판이 끝나면 그 난이도의 연승이 끊긴다. */
    fun recordFailure(stats: GameStats, difficulty: Difficulty) {
        stats[difficulty].streak = 0
    }

    fun reset(stats: GameStats) {
        stats.byDifficulty.clear()
        stats.recent.clear()
    }

    const val MAX_RECENT = 20
}
