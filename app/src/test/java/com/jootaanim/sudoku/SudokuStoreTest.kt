package com.jootaanim.sudoku

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SudokuStoreTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private lateinit var store: SudokuStore

    @Before
    fun setUp() {
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        store = SudokuStore(ctx)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun settings_defaultsRoundTripAndCustomValues() {
        val d = store.loadSettings()
        assertEquals(GameSettings.THEME_SYSTEM, d.themeMode)
        assertTrue(d.showMistakes)
        assertTrue(d.mistakeLimit)
        assertTrue(d.highlightSame)
        assertTrue(d.vibration)

        val custom = GameSettings(
            themeMode = GameSettings.THEME_DARK,
            showMistakes = false,
            mistakeLimit = false,
            highlightSame = false,
            vibration = false,
        )
        store.saveSettings(custom)
        val back = SudokuStore(ctx).loadSettings()
        assertEquals(GameSettings.THEME_DARK, back.themeMode)
        assertFalse(back.showMistakes)
        assertFalse(back.mistakeLimit)
        assertFalse(back.highlightSame)
        assertFalse(back.vibration)
    }

    @Test
    fun stats_roundTrip() {
        val stats = GameStats()
        val s = stats[Difficulty.HARD]
        s.clears = 3
        s.bestSec = 612
        s.totalSec = 2400
        s.streak = 2
        s.bestStreak = 4
        stats.recent.add(RecentGame(Difficulty.EASY, 125, 1_767_000_000_000L, 1, 2))
        stats.recent.add(RecentGame(Difficulty.EXPERT, 1300, 1_766_000_000_000L, 0, 0))
        store.saveStats(stats)

        val back = SudokuStore(ctx).loadStats()
        val h = back[Difficulty.HARD]
        assertEquals(3, h.clears)
        assertEquals(612, h.bestSec)
        assertEquals(2400L, h.totalSec)
        assertEquals(2, h.streak)
        assertEquals(4, h.bestStreak)
        assertEquals(800, h.avgSec())
        assertEquals(2, back.recent.size)
        assertEquals(Difficulty.EASY, back.recent[0].difficulty)
        assertEquals(125, back.recent[0].sec)
        assertEquals(1_767_000_000_000L, back.recent[0].atMillis)
        assertEquals(2, back.recent[0].hints)
        assertEquals(Difficulty.EXPERT, back.recent[1].difficulty)
        assertEquals(3, back.totalClears())
    }

    @Test
    fun game_roundTripKeepsArraysNotesAndCounters() {
        val st = GameLogic.newGame(TestPuzzles.classic(Difficulty.HARD))
        GameLogic.select(st, 2)
        GameLogic.input(st, 4, GameSettings())
        st.notes[3] = (1 shl 5) or (1 shl 9)
        st.mistakes = 1
        st.hintsUsed = 2
        st.elapsedSec = 187
        st.selected = 3
        st.noteMode = true
        st.paused = true
        store.saveGame(st)

        val back = SudokuStore(ctx).loadGame()
        assertNotNull(back)
        back!!
        assertEquals(Difficulty.HARD, back.difficulty)
        assertTrue(back.givens.contentEquals(st.givens))
        assertTrue(back.solution.contentEquals(st.solution))
        assertTrue(back.values.contentEquals(st.values))
        assertTrue(back.notes.contentEquals(st.notes))
        assertEquals(1, back.mistakes)
        assertEquals(2, back.hintsUsed)
        assertEquals(187, back.elapsedSec)
        assertEquals(3, back.selected)
        assertTrue(back.noteMode)
        assertTrue(back.paused)
        assertFalse(back.completed)
        assertFalse(back.limitReached)
    }

    @Test
    fun game_clearAndCorruptJsonHandledGracefully() {
        assertNull(store.loadGame())
        store.saveGame(GameLogic.newGame(TestPuzzles.classic()))
        assertNotNull(store.loadGame())
        store.clearGame()
        assertNull(store.loadGame())

        // 망가진 JSON · 부족한 정답 → null 로 안전하게 무시
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SudokuStore.KEY_GAME, "{not-json").commit()
        assertNull(store.loadGame())
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SudokuStore.KEY_GAME, "{\"solution\":\"1,2,3\"}").commit()
        assertNull(store.loadGame())
        // 망가진 설정·기록 JSON → 기본값
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SudokuStore.KEY_SETTINGS, "oops").putString(SudokuStore.KEY_STATS, "oops").commit()
        assertEquals(GameSettings.THEME_SYSTEM, store.loadSettings().themeMode)
        assertEquals(0, store.loadStats().totalClears())
    }

    @Test
    fun languageTag_savesAndClears() {
        assertEquals("", store.languageTag())
        store.setLanguageTag("ja")
        assertEquals("ja", SudokuStore(ctx).languageTag())
        store.setLanguageTag("")
        assertEquals("", SudokuStore(ctx).languageTag())
    }
}
