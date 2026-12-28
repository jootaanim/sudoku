package com.jootaanim.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    private fun newClassic(settings: GameSettings = GameSettings()): GameState =
        GameLogic.newGame(TestPuzzles.classic())

    @Test
    fun newGame_startsFromGivensWithZeroCounters() {
        val st = newClassic()
        assertTrue(st.values.contentEquals(TestPuzzles.CLASSIC))
        assertEquals(0, st.mistakes)
        assertEquals(0, st.hintsUsed)
        assertEquals(0, st.elapsedSec)
        assertEquals(-1, st.selected)
        assertFalse(st.completed)
        assertFalse(st.paused)
        assertFalse(st.noteMode)
        assertTrue(st.undo.isEmpty())
        assertEquals(Difficulty.MEDIUM, st.difficulty)
        assertEquals(51, st.emptyCount())
    }

    @Test
    fun input_requiresSelection_andRejectsGivenCell() {
        val st = newClassic()
        assertEquals(InputResult.BLOCKED, GameLogic.input(st, 4, GameSettings()))
        GameLogic.select(st, 2)
        assertEquals(InputResult.CORRECT, GameLogic.input(st, 4, GameSettings()))
        // 주어진 숫자 칸(0번=5)
        GameLogic.select(st, 0)
        assertEquals(InputResult.GIVEN, GameLogic.input(st, 5, GameSettings()))
        assertEquals(5, st.values[0])
        // 같은 숫자 다시 입력 → SAME
        GameLogic.select(st, 2)
        assertEquals(InputResult.SAME, GameLogic.input(st, 4, GameSettings()))
    }

    @Test
    fun correctInput_fillsValue_clearsCellNotes_andPeerNotesOfThatDigit() {
        val st = newClassic()
        // 2번 칸(정답 4)에 메모 3,4 · 같은 박스의 다른 빈칸(10번)에 메모 4,7
        st.notes[2] = (1 shl 3) or (1 shl 4)
        st.notes[10] = (1 shl 4) or (1 shl 7)
        st.selected = 2
        assertEquals(InputResult.CORRECT, GameLogic.input(st, 4, GameSettings()))
        assertEquals(4, st.values[2])
        assertEquals(0, st.notes[2])
        assertEquals(1 shl 7, st.notes[10]) // 10번(같은 박스)에서 4 제거, 7은 유지
    }

    @Test
    fun wrongInput_countsMistakesOnlyWhenShowMistakesOn() {
        val on = newClassic()
        GameLogic.select(on, 2)
        assertEquals(InputResult.WRONG, GameLogic.input(on, 1, GameSettings(showMistakes = true)))
        assertEquals(1, on.mistakes)
        assertTrue(on.isWrong(2))

        val off = newClassic()
        GameLogic.select(off, 2)
        assertEquals(InputResult.WRONG, GameLogic.input(off, 1, GameSettings(showMistakes = false)))
        assertEquals(0, off.mistakes)
        assertTrue(off.isWrong(2))
    }

    @Test
    fun mistakeLimit_endsRoundOnThirdMistake_onlyWhenEnabled() {
        val st = newClassic()
        val s = GameSettings(showMistakes = true, mistakeLimit = true)
        GameLogic.select(st, 2)
        assertEquals(InputResult.WRONG, GameLogic.input(st, 1, s))
        GameLogic.select(st, 3)
        assertEquals(InputResult.WRONG, GameLogic.input(st, 1, s))
        GameLogic.select(st, 5)
        assertEquals(InputResult.LIMIT_REACHED, GameLogic.input(st, 1, s))
        assertEquals(3, st.mistakes)
        assertTrue(st.limitReached)
        // 초과 후에는 입력 불가
        GameLogic.select(st, 5)
        assertEquals(InputResult.BLOCKED, GameLogic.input(st, 8, s))

        val free = newClassic()
        val s2 = GameSettings(showMistakes = true, mistakeLimit = false)
        for (idx in listOf(2, 3, 5, 6)) {
            GameLogic.select(free, idx)
            assertEquals(InputResult.WRONG, GameLogic.input(free, 1, s2))
        }
        assertEquals(4, free.mistakes)
        assertFalse(free.limitReached)
    }

    @Test
    fun notesMode_togglesPencilMarks_andValueEntryIgnoredOnFilledCell() {
        val st = newClassic()
        assertTrue(GameLogic.toggleNoteMode(st))
        assertTrue(st.noteMode)
        GameLogic.select(st, 2)
        assertEquals(InputResult.NOTE, GameLogic.input(st, 3, GameSettings()))
        assertEquals(InputResult.NOTE, GameLogic.input(st, 4, GameSettings()))
        assertEquals((1 shl 3) or (1 shl 4), st.notes[2])
        assertEquals(0, st.values[2])
        // 같은 숫자를 다시 누르면 메모에서 지워진다
        assertEquals(InputResult.NOTE, GameLogic.input(st, 3, GameSettings()))
        assertEquals(1 shl 4, st.notes[2])
        // 숫자가 들어 있는 칸에는 메모 불가
        GameLogic.select(st, 0)
        assertEquals(InputResult.GIVEN, GameLogic.input(st, 5, GameSettings()))
        // 메모 모드 끄기
        assertFalse(GameLogic.toggleNoteMode(st))
    }

    @Test
    fun erase_clearsValueOrNotes_butNotGivenCells() {
        val st = newClassic()
        GameLogic.select(st, 2)
        GameLogic.input(st, 4, GameSettings())
        assertTrue(GameLogic.erase(st))
        assertEquals(0, st.values[2])
        // 메모만 있는 칸도 지운다
        st.notes[3] = 1 shl 1
        GameLogic.select(st, 3)
        assertTrue(GameLogic.erase(st))
        assertEquals(0, st.notes[3])
        // 빈 칸 지우기는 false
        assertFalse(GameLogic.erase(st))
        // 주어진 칸은 지울 수 없다
        GameLogic.select(st, 0)
        assertFalse(GameLogic.erase(st))
        assertEquals(5, st.values[0])
    }

    @Test
    fun undo_restoresValuesNotesMistakesAndHints() {
        val st = newClassic()
        val s = GameSettings()
        GameLogic.select(st, 2)
        GameLogic.input(st, 1, s) // 실수 1
        assertEquals(1, st.mistakes)
        GameLogic.input(st, 4, s) // 정답으로 덮어쓰기
        GameLogic.select(st, 3)
        GameLogic.input(st, 6, s) // 정답
        assertEquals(3, st.undo.size)

        assertTrue(GameLogic.undo(st))
        assertEquals(0, st.values[3])
        assertTrue(GameLogic.undo(st))
        assertEquals(1, st.values[2])
        assertEquals(1, st.mistakes)
        assertTrue(GameLogic.undo(st))
        assertEquals(0, st.values[2])
        assertEquals(0, st.mistakes)
        assertFalse(GameLogic.undo(st))

        // 힌트도 실행 취소 가능
        GameLogic.select(st, 5)
        assertTrue(GameLogic.hint(st) == 5)
        assertEquals(1, st.hintsUsed)
        assertTrue(GameLogic.undo(st))
        assertEquals(0, st.values[5])
        assertEquals(0, st.hintsUsed)
    }

    @Test
    fun hint_fillsCorrectValue_andCompletingWithHintMarksCompleted() {
        val st = GameLogic.newGame(TestPuzzles.almostDone(emptyIndex = 2))
        assertEquals(2, GameLogic.hint(st))
        assertEquals(4, st.values[2])
        assertEquals(1, st.hintsUsed)
        assertTrue(st.completed)

        val full = newClassic()
        GameLogic.select(full, 2)
        assertEquals(2, GameLogic.hint(full))
        assertEquals(TestPuzzles.SOLUTION[2], full.values[2])
        assertEquals(1, full.hintsUsed)
        assertTrue(full.isRight(2))
    }

    @Test
    fun completingLastCell_returnsCompleted() {
        val st = GameLogic.newGame(TestPuzzles.almostDone(emptyIndex = 2))
        GameLogic.select(st, 2)
        assertEquals(InputResult.COMPLETED, GameLogic.input(st, 4, GameSettings()))
        assertTrue(st.completed)
        assertEquals(-1, st.selected)
        // 완성 후 입력 불가
        GameLogic.select(st, 0)
        assertEquals(InputResult.BLOCKED, GameLogic.input(st, 4, GameSettings()))
    }

    @Test
    fun restart_resetsSamePuzzle() {
        val st = newClassic()
        GameLogic.select(st, 2)
        GameLogic.input(st, 4, GameSettings())
        st.elapsedSec = 99
        st.mistakes = 2
        val fresh = GameLogic.restart(st)
        assertTrue(fresh.givens.contentEquals(st.givens))
        assertTrue(fresh.solution.contentEquals(st.solution))
        assertTrue(fresh.values.contentEquals(st.givens))
        assertEquals(0, fresh.mistakes)
        assertEquals(0, fresh.elapsedSec)
        assertTrue(fresh.undo.isEmpty())
        assertEquals(st.difficulty, fresh.difficulty)
    }

    @Test
    fun select_andToggleNotes_blockedWhenPausedOrFinished() {
        val st = newClassic()
        st.paused = true
        assertFalse(GameLogic.select(st, 2))
        st.paused = false
        assertTrue(GameLogic.select(st, 2))
        st.completed = true
        assertFalse(GameLogic.toggleNoteMode(st))
        assertFalse(GameLogic.erase(st))
        assertEquals(-1, GameLogic.hint(st))
    }

    private fun GameState.isRight(i: Int): Boolean = values[i] == solution[i]

    // ───────────── 기록·통계 ─────────────

    @Test
    fun recordCompletion_updatesCountsBestAverageStreakAndRecent() {
        val stats = GameStats()
        val st = newClassic()
        st.elapsedSec = 300
        st.mistakes = 1
        st.hintsUsed = 2
        StatsLogic.recordCompletion(stats, st, 1_000L)

        val m = stats[Difficulty.MEDIUM]
        assertEquals(1, m.clears)
        assertEquals(300, m.bestSec)
        assertEquals(300, m.avgSec())
        assertEquals(1, m.streak)
        assertEquals(1, m.bestStreak)
        assertEquals(1, stats.totalClears())
        assertEquals(1, stats.recent.size)
        assertEquals(300, stats.recent[0].sec)
        assertEquals(1, stats.recent[0].mistakes)
        assertEquals(2, stats.recent[0].hints)

        // 더 느린 완성 → 최고 기록 유지, 평균은 갱신, 연승 +1
        st.elapsedSec = 500
        StatsLogic.recordCompletion(stats, st, 2_000L)
        assertEquals(2, m.clears)
        assertEquals(300, m.bestSec)
        assertEquals(400, m.avgSec())
        assertEquals(2, m.streak)
        assertEquals(2, m.bestStreak)
        assertTrue(stats.recent[0].atMillis == 2_000L) // 최신이 앞에

        // 더 빠른 완성 → 최고 기록 갱신
        st.elapsedSec = 200
        StatsLogic.recordCompletion(stats, st, 3_000L)
        assertEquals(200, m.bestSec)
        assertEquals(3, stats.recent.size)
    }

    @Test
    fun recordFailure_breaksStreak_butKeepsBestStreak_andResetClearsAll() {
        val stats = GameStats()
        val st = newClassic()
        st.elapsedSec = 120
        StatsLogic.recordCompletion(stats, st, 1L)
        StatsLogic.recordCompletion(stats, st, 2L)
        assertEquals(2, stats[Difficulty.MEDIUM].streak)
        StatsLogic.recordFailure(stats, Difficulty.MEDIUM)
        assertEquals(0, stats[Difficulty.MEDIUM].streak)
        assertEquals(2, stats[Difficulty.MEDIUM].bestStreak)
        assertEquals(2, stats[Difficulty.MEDIUM].clears)

        StatsLogic.reset(stats)
        assertEquals(0, stats.totalClears())
        assertTrue(stats.recent.isEmpty())
        assertEquals(0, stats[Difficulty.MEDIUM].clears)
        assertEquals(0, stats[Difficulty.MEDIUM].bestStreak)
    }

    @Test
    fun recentList_isCappedAtMax() {
        val stats = GameStats()
        val st = newClassic()
        st.elapsedSec = 60
        for (i in 1..(StatsLogic.MAX_RECENT + 5)) StatsLogic.recordCompletion(stats, st, i.toLong())
        assertEquals(StatsLogic.MAX_RECENT, stats.recent.size)
        assertEquals(StatsLogic.MAX_RECENT + 5L, stats.recent[0].atMillis)
        assertEquals(StatsLogic.MAX_RECENT + 5, stats[Difficulty.MEDIUM].streak)
        assertEquals(StatsLogic.MAX_RECENT + 5, stats[Difficulty.MEDIUM].bestStreak)
    }
}
