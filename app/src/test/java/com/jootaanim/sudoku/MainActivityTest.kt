package com.jootaanim.sudoku

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.switchmaterial.SwitchMaterial
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.time.LocalDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class MainActivityTest {

    @Before
    fun setUp() {
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 9, 30)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    // ───────────── 도우미 ─────────────

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launch(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    private fun requireTag(act: MainActivity, tag: String): View =
        findTag(act.window.decorView, tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun textOf(act: MainActivity, tag: String): String =
        (requireTag(act, tag) as TextView).text.toString()

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun dialogTexts(): List<String> {
        val d = ShadowDialog.getLatestDialog()
        assertNotNull("dialog shown", d)
        val out = ArrayList<String>()
        collectTexts(d.window!!.decorView, out)
        return out
    }

    private fun dialogButton(id: Int): TextView {
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val btn = dialog.getButton(id)
        assertNotNull("dialog button $id", btn)
        return btn
    }

    private fun clickDialogButton(id: Int) {
        dialogButton(id).performClick()
        idle()
    }

    private fun clickListItem(index: Int) {
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val list = dialog.listView
        assertNotNull("list view", list)
        list.performItemClick(list.getChildAt(0), index, list.adapter.getItemId(index))
        idle()
    }

    private fun boundsIn(root: View, child: View): Rect {
        var x = 0
        var y = 0
        var p: View? = child
        while (p != null && p !== root) {
            x += p.left
            y += p.top
            p = p.parent as? View
        }
        return Rect(x, y, x + child.width, y + child.height)
    }

    private fun layoutAt(act: MainActivity, w: Int = 1080, h: Int = 1920) {
        idle()
        val decor = act.window.decorView
        val ws = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY)
        val hs = View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        decor.measure(ws, hs)
        decor.layout(0, 0, w, h)
        idle()
        if (decor.width != w || decor.height != h) {
            decor.measure(ws, hs)
            decor.layout(0, 0, w, h)
        }
    }

    private fun startClassic(act: MainActivity, difficulty: Difficulty = Difficulty.MEDIUM): GameState {
        act.launchNewGame(TestPuzzles.classic(difficulty))
        idle()
        return act.game!!
    }

    // ───────────── 난이도 선택 화면 ─────────────

    @Test
    fun launch_showsDifficultyScreenWithFourCardsAndTabs() {
        val act = launch()
        val texts = allTexts(act)
        assertTrue(texts.contains("초간단 스도쿠"))
        assertTrue(texts.contains("난이도를 골라 주세요"))
        assertTrue(texts.contains("모든 퍼즐은 답이 하나뿐인 새 문제로 만들어져요."))
        for (k in listOf("easy", "medium", "hard", "expert")) {
            assertNotNull("diff_$k", findTag(act.window.decorView, "diff_$k"))
        }
        assertEquals("쉬움", textOf(act, "diff_name_easy"))
        assertEquals("보통", textOf(act, "diff_name_medium"))
        assertEquals("어려움", textOf(act, "diff_name_hard"))
        assertEquals("전문가", textOf(act, "diff_name_expert"))
        assertEquals("완성한 퍼즐 0 · 최고 연승 0", textOf(act, "difficulty_footer"))
        // 하단 3탭
        assertEquals("게임", textOf(act, "tab_game"))
        assertEquals("기록", textOf(act, "tab_stats"))
        assertEquals("설정", textOf(act, "tab_settings"))
        // 가이드 15번 — 헤더에는 제목만 두고 ⓘ·문의 버튼은 없다(문의는 설정 탭에서 연다).
        assertNull(findTag(act.window.decorView, "btn_contact"))
        val header = requireTag(act, "header_row") as LinearLayout
        assertEquals("헤더 자식은 제목 하나", 1, header.childCount)
        // 진행 중인 판이 없으니 board 는 없다
        assertNull(findTag(act.window.decorView, "sudoku_board"))
    }

    @Test
    fun difficultyCard_startsGeneratedGameWithUniquePuzzle() {
        val act = launch()
        clickTag(act, "diff_easy")
        val st = act.game
        assertNotNull(st)
        assertEquals(Difficulty.EASY, st!!.difficulty)
        assertEquals("쉬움", textOf(act, "difficulty_chip"))
        assertEquals("00:00", textOf(act, "timer_text"))
        assertEquals("실수 0/3", textOf(act, "mistakes_text"))
        assertNotNull(findTag(act.window.decorView, "sudoku_board"))
        for (d in 1..9) assertNotNull("num_$d", findTag(act.window.decorView, "num_$d"))
        // 생성된 퍼즐은 유일해
        assertEquals(1, SudokuEngine.countSolutions(st.givens, 2))
        // 저장됐다
        assertEquals(Difficulty.EASY, com.jootaanim.sudoku.SudokuStore(act).loadGame()?.difficulty)
    }

    // ───────────── 게임 플레이 ─────────────

    @Test
    fun selectCellAndEnterCorrectNumber_updatesBoardTextAndStore() {
        val act = launch()
        val st = startClassic(act)
        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        board.tapCell(2)
        idle()
        assertEquals(2, st.selected)
        assertEquals("1행 3열", board.contentDescription.toString())
        clickTag(act, "num_4")
        assertEquals(4, st.values[2])
        assertEquals(0, st.mistakes)
        // 메모 모드가 아니므로 입력 후에도 숫자 모드 유지
        assertFalse(st.noteMode)
        // 저장된 판에도 반영
        assertEquals(4, SudokuStore(act).loadGame()!!.values[2])
        // 같은 숫자를 이미 넣은 뒤에는 다시 눌러도 변화 없음
        clickTag(act, "num_4")
        assertEquals(4, st.values[2])
    }

    @Test
    fun tapOnGivenCell_showsToastAndBoardKeepsValue() {
        val act = launch()
        val st = startClassic(act)
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(0)
        idle()
        clickTag(act, "num_5")
        assertEquals("처음부터 주어진 숫자예요", ShadowToast.getTextOfLatestToast())
        assertEquals(5, st.values[0])
        assertEquals(0, st.mistakes)
    }

    @Test
    fun enteringNumberWithoutSelection_showsSelectCellToast() {
        val act = launch()
        startClassic(act)
        clickTag(act, "num_4")
        assertEquals("칸을 먼저 골라 주세요", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun wrongNumber_incrementsMistakeCounter() {
        val act = launch()
        val st = startClassic(act)
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(2)
        idle()
        clickTag(act, "num_1") // 정답은 4
        assertEquals(1, st.mistakes)
        assertTrue(st.isWrong(2))
        assertEquals("실수 1/3", textOf(act, "mistakes_text"))
        assertEquals(1, SudokuStore(act).loadGame()!!.mistakes)
    }

    @Test
    fun threeMistakes_showsGameOverDialog_retryRestartsSamePuzzle() {
        val act = launch()
        val st = startClassic(act)
        // 연승 기록을 미리 넣어 두고 실패 시 끊기는지 본다
        act.stats[Difficulty.MEDIUM].streak = 2
        act.stats[Difficulty.MEDIUM].bestStreak = 2
        SudokuStore(act).saveStats(act.stats)

        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        for (idx in listOf(2, 3, 5)) {
            board.tapCell(idx)
            idle()
            clickTag(act, "num_1")
        }
        assertTrue(st.limitReached)
        assertEquals(3, st.mistakes)
        val texts = dialogTexts()
        assertTrue("실수 3번 title", texts.contains("실수 3번"))
        assertTrue(texts.any { it.contains("실수가 3번 쌓였어요") })
        assertEquals("이 퍼즐 다시 하기", dialogButton(AlertDialog.BUTTON_POSITIVE).text.toString())
        assertEquals("새 퍼즐", dialogButton(AlertDialog.BUTTON_NEGATIVE).text.toString())
        assertEquals(0, act.stats[Difficulty.MEDIUM].streak)
        assertEquals(2, act.stats[Difficulty.MEDIUM].bestStreak)

        clickDialogButton(AlertDialog.BUTTON_POSITIVE)
        assertEquals(0, act.game!!.mistakes)
        assertFalse(act.game!!.limitReached)
        assertTrue(act.game!!.values.contentEquals(act.game!!.givens))
        assertEquals("실수 0/3", textOf(act, "mistakes_text"))
    }

    @Test
    fun notesMode_togglesPencilNotesOnBoard() {
        val act = launch()
        val st = startClassic(act)
        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        board.tapCell(3)
        idle()
        clickTag(act, "btn_notes")
        assertTrue(st.noteMode)
        assertEquals("메모 모드를 켰어요", ShadowToast.getTextOfLatestToast())
        clickTag(act, "num_1")
        clickTag(act, "num_5")
        assertEquals((1 shl 1) or (1 shl 5), st.notes[3])
        assertEquals(0, st.values[3])
        // 메모 모드 끄기
        clickTag(act, "btn_notes")
        assertFalse(st.noteMode)
        assertEquals("메모 모드를 껐어요", ShadowToast.getTextOfLatestToast())
        // 끈 뒤에는 숫자가 그대로 들어간다 (3번 칸 정답 6)
        clickTag(act, "num_6")
        assertEquals(6, st.values[3])
        assertEquals(0, st.notes[3])
    }

    @Test
    fun eraseAndUndo_updateBoardAndStore() {
        val act = launch()
        val st = startClassic(act)
        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        board.tapCell(2)
        idle()
        clickTag(act, "num_4")
        assertEquals(4, st.values[2])
        clickTag(act, "btn_erase")
        assertEquals(0, st.values[2])
        clickTag(act, "btn_undo")
        assertEquals(4, st.values[2])
        clickTag(act, "btn_undo")
        assertEquals(0, st.values[2])
        clickTag(act, "btn_undo")
        assertTrue(st.undo.isEmpty())
        assertFalse(st.limitReached)
        // 되돌릴 게 없으면 안내 메시지가 뜬다 (직전 clickTag 에서 이미 떴다)
        assertEquals("되돌릴 내용이 없어요", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun hint_fillsSelectedCellIncrementsHintsAndShowsToast() {
        val act = launch()
        val st = startClassic(act)
        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        board.tapCell(2)
        idle()
        clickTag(act, "btn_hint")
        assertEquals(4, st.values[2])
        assertEquals(1, st.hintsUsed)
        assertEquals("힌트를 채웠어요", ShadowToast.getTextOfLatestToast())
    }

    // ───────────── 타이머·일시정지·이어하기 ─────────────

    @Test
    fun timer_ticksWhilePlaying_andStopsWhenPausedOrCompleted() {
        val act = launch()
        val st = startClassic(act)
        act.tickTimer()
        act.tickTimer()
        act.tickTimer()
        idle()
        assertEquals(3, st.elapsedSec)
        assertEquals("00:03", textOf(act, "timer_text"))
        act.pauseGame()
        idle()
        act.tickTimer()
        assertEquals(3, st.elapsedSec)
        assertTrue(st.paused)
    }

    @Test
    fun pause_showsOverlayAndStopsInput_untilResume() {
        val act = launch()
        val st = startClassic(act)
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(2)
        idle()
        clickTag(act, "btn_pause")
        assertTrue(st.paused)
        assertNotNull(findTag(act.window.decorView, "pause_overlay"))
        assertEquals("일시정지", textOf(act, "paused_title"))
        assertNotNull(findTag(act.window.decorView, "btn_resume_play"))
        // 일시정지 중에는 숫자 패드가 잠기고 입력도 무시된다
        val num4 = requireTag(act, "num_4") as TextView
        assertFalse(num4.isEnabled)
        num4.performClick()
        idle()
        assertEquals(0, st.values[2])
        // 계속하기
        clickTag(act, "btn_resume_play")
        assertFalse(st.paused)
        assertNull(findTag(act.window.decorView, "pause_overlay"))
        clickTag(act, "num_4")
        assertEquals(4, st.values[2])
    }

    @Test
    fun leavingApp_autoPausesAndReopeningRestoresSavedGame() {
        val c1 = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act = c1.get()
        val st = startClassic(act)
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(2)
        idle()
        clickTag(act, "num_4")
        clickTag(act, "btn_notes")
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(3)
        idle()
        clickTag(act, "num_6")
        clickTag(act, "num_9")
        act.tickTimer()
        act.tickTimer()
        c1.pause()
        idle()
        assertTrue("앱을 떠나면 자동 일시정지", st.paused)
        val saved = SudokuStore(act).loadGame()
        assertNotNull(saved)
        assertTrue(saved!!.paused)
        assertEquals(2, saved.elapsedSec)
        assertEquals((1 shl 6) or (1 shl 9), saved.notes[3])

        // 앱을 다시 연 것처럼 새 Activity
        val c2 = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act2 = c2.get()
        val restored = act2.game
        assertNotNull("저장된 판을 이어서 연다", restored)
        assertEquals(Difficulty.MEDIUM, restored!!.difficulty)
        assertEquals(4, restored.values[2])
        assertEquals((1 shl 6) or (1 shl 9), restored.notes[3])
        assertEquals(2, restored.elapsedSec)
        assertTrue(restored.paused)
        assertNotNull("일시정지 오버레이로 이어진다", findTag(act2.window.decorView, "pause_overlay"))
        assertEquals("00:02", textOf(act2, "timer_text"))
        // 계속하기를 누르면 이어서 풀 수 있다
        clickTag(act2, "btn_resume_play")
        assertFalse(act2.game!!.paused)
        (requireTag(act2, "sudoku_board") as SudokuBoardView).tapCell(4)
        idle()
        clickTag(act2, "num_7")
        assertEquals(7, act2.game!!.values[4])
    }

    // ───────────── 완성 · 기록 ─────────────

    @Test
    fun solvingLastCell_showsWinDialog_recordsStatsAndReturnsToDifficultyList() {
        val act = launch()
        act.launchNewGame(TestPuzzles.almostDone(Difficulty.EASY, emptyIndex = 2))
        idle()
        act.game!!.elapsedSec = 65
        act.game!!.mistakes = 1
        (requireTag(act, "sudoku_board") as SudokuBoardView).tapCell(2)
        idle()
        clickTag(act, "num_4")
        val st = act.game!!
        assertTrue(st.completed)
        val texts = dialogTexts()
        assertTrue("완성 title", texts.contains("완성했어요!"))
        assertTrue(texts.any { it.contains("쉬움 난이도를 01:05 만에 풀었어요.") })
        assertTrue(texts.any { it.contains("실수 1 · 힌트 0") })
        assertTrue(texts.any { it.contains("최고 기록을 갱신했어요!") })

        // 기록 갱신 + 저장
        assertEquals(1, act.stats[Difficulty.EASY].clears)
        assertEquals(65, act.stats[Difficulty.EASY].bestSec)
        assertEquals(1, act.stats[Difficulty.EASY].streak)
        assertEquals(1, act.stats.recent.size)
        assertEquals(65, SudokuStore(act).loadStats()[Difficulty.EASY].bestSec)
        // 완성했으니 진행 중인 판 저장은 지워진다
        assertNull(SudokuStore(act).loadGame())

        // 새 퍼즐 → 난이도 선택으로
        assertEquals("새 퍼즐", dialogButton(AlertDialog.BUTTON_POSITIVE).text.toString())
        clickDialogButton(AlertDialog.BUTTON_POSITIVE)
        assertNull(act.game)
        assertNotNull(findTag(act.window.decorView, "difficulty_screen"))
        assertEquals("완성한 퍼즐 1 · 최고 연승 1", textOf(act, "difficulty_footer"))

        // 기록 탭
        clickTag(act, "tab_stats")
        assertEquals("1", textOf(act, "stat_total_clears"))
        assertEquals("1", textOf(act, "stat_best_streak"))
        assertEquals("완성 1", textOf(act, "stat_clears_easy"))
        assertEquals("01:05", textOf(act, "stat_best_easy"))
        assertEquals("01:05", textOf(act, "stat_avg_easy"))
        assertEquals("1", textOf(act, "stat_streak_easy"))
        assertEquals("—", textOf(act, "stat_best_expert"))
        assertNotNull(findTag(act.window.decorView, "recent_row_0"))
    }

    @Test
    fun completingWithHint_alsoRecordsWin() {
        val act = launch()
        act.launchNewGame(TestPuzzles.almostDone(Difficulty.HARD, emptyIndex = 5))
        idle()
        clickTag(act, "btn_hint")
        assertTrue(act.game!!.completed)
        assertEquals(1, act.stats[Difficulty.HARD].clears)
        assertTrue(dialogTexts().contains("완성했어요!"))
        assertTrue(dialogTexts().any { it.contains("힌트 1") })
    }

    @Test
    fun statsTab_emptyState_freshLaunch() {
        val act = launch()
        clickTag(act, "tab_stats")
        assertNotNull(findTag(act.window.decorView, "stats_screen"))
        assertEquals("0", textOf(act, "stat_total_clears"))
        assertEquals("0", textOf(act, "stat_best_streak"))
        assertEquals("—", textOf(act, "stat_best_easy"))
        assertEquals("—", textOf(act, "stat_avg_medium"))
        assertNotNull(findTag(act.window.decorView, "recent_empty"))
        assertTrue(allTexts(act).contains("아직 기록이 없어요. 첫 퍼즐을 풀어 보세요!"))
        assertTrue(allTexts(act).contains("기록은 이 기기에만 저장돼요."))
    }

    @Test
    fun newGameButton_asksConfirmation_thenShowsDifficultyScreen() {
        val act = launch()
        startClassic(act)
        clickTag(act, "btn_new_game")
        val texts = dialogTexts()
        assertTrue(texts.contains("새 게임을 시작할까요?"))
        assertTrue(texts.any { it.contains("지금 풀던 퍼즐은 사라져요.") })
        clickDialogButton(AlertDialog.BUTTON_NEGATIVE)
        assertNotNull("취소하면 그대로", act.game)
        clickTag(act, "btn_new_game")
        assertEquals("시작", dialogButton(AlertDialog.BUTTON_POSITIVE).text.toString())
        clickDialogButton(AlertDialog.BUTTON_POSITIVE)
        assertNull(act.game)
        assertNotNull(findTag(act.window.decorView, "difficulty_screen"))
        assertNull(SudokuStore(act).loadGame())
    }

    // ───────────── 설정 탭 ─────────────

    @Test
    fun settingsTab_themeDialog_appliesDarkAndSaves() {
        val act = launch()
        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "settings_screen"))
        assertEquals("시스템", textOf(act, "theme_value"))
        clickTag(act, "btn_theme")
        val list = (ShadowDialog.getLatestDialog() as AlertDialog).listView
        assertEquals(listOf("시스템", "라이트", "다크"), (0..2).map { list.adapter.getItem(it).toString() })
        clickListItem(2)
        assertEquals(GameSettings.THEME_DARK, act.settings.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())
        assertEquals("다크", textOf(act, "theme_value"))
        assertEquals(GameSettings.THEME_DARK, SudokuStore(act).loadSettings().themeMode)
        // 라이트로 되돌리기
        clickTag(act, "btn_theme")
        clickListItem(1)
        assertEquals(GameSettings.THEME_LIGHT, act.settings.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.getDefaultNightMode())
    }

    @Test
    fun settingsTab_switchesToggleAndPersist() {
        val act = launch()
        clickTag(act, "tab_settings")
        fun switchOf(key: String) = requireTag(act, "switch_$key") as SwitchMaterial
        for (key in listOf("show_mistakes", "mistake_limit", "highlight_same", "vibration")) {
            assertTrue("$key default on", switchOf(key).isChecked)
        }
        clickTag(act, "row_show_mistakes")
        assertFalse(act.settings.showMistakes)
        assertFalse(switchOf("show_mistakes").isChecked)
        assertFalse(SudokuStore(act).loadSettings().showMistakes)

        clickTag(act, "row_mistake_limit")
        assertFalse(act.settings.mistakeLimit)
        clickTag(act, "row_highlight_same")
        assertFalse(act.settings.highlightSame)
        clickTag(act, "row_vibration")
        assertFalse(act.settings.vibration)

        val saved = SudokuStore(act).loadSettings()
        assertFalse(saved.showMistakes)
        assertFalse(saved.mistakeLimit)
        assertFalse(saved.highlightSame)
        assertFalse(saved.vibration)

        // 다시 켜기 (스위치 직접 토글)
        switchOf("show_mistakes").toggle()
        idle()
        assertTrue(act.settings.showMistakes)
        assertTrue(SudokuStore(act).loadSettings().showMistakes)
    }

    @Test
    fun settingsTab_showMistakesOff_hidesMistakeCounterAndDoesNotCount() {
        val act = launch()
        act.settings.showMistakes = false
        SudokuStore(act).saveSettings(act.settings)
        startClassic(act)
        val mistakes = requireTag(act, "mistakes_text")
        assertEquals(View.GONE, mistakes.visibility)
        val board = requireTag(act, "sudoku_board") as SudokuBoardView
        board.tapCell(2)
        idle()
        clickTag(act, "num_1")
        assertEquals(0, act.game!!.mistakes)
    }

    @Test
    fun settingsTab_languageDialog_savesEnglishAndRelaunchShowsEnglishUi() {
        val act = launch()
        clickTag(act, "tab_settings")
        assertEquals("시스템 기본", textOf(act, "language_value"))
        clickTag(act, "btn_language")
        val list = (ShadowDialog.getLatestDialog() as AlertDialog).listView
        assertEquals(11, list.adapter.count)
        clickListItem(2) // English
        assertEquals("en", SudokuStore(act).languageTag())

        // 새로 연 것처럼 새 Activity → 영어 화면
        val c2 = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act2 = c2.get()
        val texts = allTexts(act2)
        assertTrue(texts.contains("Simple Sudoku"))
        assertTrue(texts.contains("Pick a difficulty"))
        assertTrue(texts.contains("Game"))
        assertTrue(texts.contains("Stats"))
        assertTrue(texts.contains("Settings"))
        assertEquals("Easy", textOf(act2, "diff_name_easy"))
    }

    @Test
    fun settingsTab_resetStats_showsConfirmAndClearsRecords() {
        val act = launch()
        act.stats[Difficulty.EASY].clears = 4
        act.stats[Difficulty.EASY].bestSec = 100
        act.stats[Difficulty.EASY].streak = 2
        act.stats.recent.add(RecentGame(Difficulty.EASY, 100, AppClock.nowMillis(), 0, 0))
        SudokuStore(act).saveStats(act.stats)
        clickTag(act, "tab_settings")
        clickTag(act, "btn_reset_stats")
        val texts = dialogTexts()
        assertTrue(texts.contains("기록 초기화"))
        assertTrue(texts.any { it.contains("이 기기의 모든 기록과 통계가 삭제돼요") })
        thinkCancel()
        assertEquals(4, act.stats[Difficulty.EASY].clears)
        clickTag(act, "btn_reset_stats")
        clickDialogButton(AlertDialog.BUTTON_POSITIVE)
        assertEquals(0, act.stats.totalClears())
        assertEquals(0, SudokuStore(act).loadStats().totalClears())
        assertEquals("기록을 초기화했어요", ShadowToast.getTextOfLatestToast())
        clickTag(act, "tab_stats")
        assertNotNull(findTag(act.window.decorView, "recent_empty"))
    }

    private fun thinkCancel() {
        clickDialogButton(AlertDialog.BUTTON_NEGATIVE)
    }

    // ───────────── 문의하기 ─────────────

    @Test
    fun settingsContactRow_opensDialogWithOperatorEmailAndActions() {
        // 가이드 15번 — 문의하기 다이얼로그는 설정 탭의 '문의하기 · 앱 정보' 행에서만 연다(헤더 ⓘ 없음).
        val act = launch()
        clickTag(act, "tab_settings")
        clickTag(act, "btn_contact_settings")
        val dialog = ShadowDialog.getLatestDialog()
        assertNotNull(dialog)
        val dRoot = dialog.window!!.decorView
        assertEquals("psdus", (findTag(dRoot, "contact_operator_value") as TextView).text.toString())
        assertEquals("psdus0331@gmail.com", (findTag(dRoot, "contact_email_value") as TextView).text.toString())
        assertNotNull(findTag(dRoot, "contact_send_mail"))
        assertNotNull(findTag(dRoot, "contact_copy_email"))
        assertNotNull(findTag(dRoot, "contact_open_page"))
        assertNotNull(findTag(dRoot, "contact_privacy"))

        // 이메일 복사
        findTag(dRoot, "contact_copy_email")!!.performClick()
        idle()
        val cm = act.getSystemService(ClipboardManager::class.java)!!
        assertEquals("psdus0331@gmail.com", cm.primaryClip!!.getItemAt(0).text.toString())
        assertEquals("이메일을 복사했어요", ShadowToast.getTextOfLatestToast())

        // 메일 보내기 → mailto 인텐트(메일 앱이 없으면 안내 메시지)
        findTag(dRoot, "contact_send_mail")!!.performClick()
        idle()
        val started = shadowOf(act).nextStartedActivity
        if (started != null) {
            assertEquals(Intent.ACTION_SENDTO, started.action)
            assertEquals("mailto:psdus0331@gmail.com", started.dataString)
        } else {
            assertEquals("메일 앱을 찾을 수 없어요", ShadowToast.getTextOfLatestToast())
        }
    }

    @Test
    fun settingsContactAndPrivacyRows_arePresent() {
        val act = launch()
        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "btn_contact_settings"))
        assertNotNull(findTag(act.window.decorView, "btn_contact_page"))
        assertNotNull(findTag(act.window.decorView, "btn_privacy_policy"))
        assertEquals("v1.0.2", textOf(act, "app_version"))
        assertTrue(allTexts(act).contains("운영자 psdus · psdus0331@gmail.com"))
        clickTag(act, "btn_contact_settings")
        val texts = dialogTexts()
        assertTrue(texts.contains("문의하기"))
        assertTrue(texts.contains("psdus0331@gmail.com"))
        thinkCancel()
        // 개인정보처리방침·문의 페이지 링크 클릭이 앱을 죽이지 않는다
        clickTag(act, "btn_privacy_policy")
        clickTag(act, "btn_contact_page")
    }

    // ───────────── 광고 배너 3단 비겹침 ─────────────

    @Test
    fun layout_threeTier_bannerNeverCoversContentOrTabBar() {
        val act = launch()
        startClassic(act)
        layoutAt(act)
        val root = requireTag(act, "root_column") as LinearLayout
        val pageHost = requireTag(act, "page_host")
        val bannerSlot = requireTag(act, "banner_slot")
        val tabBar = requireTag(act, "tab_bar")
        val density = act.resources.displayMetrics.density

        // 1) 배너 없음(기본 GONE) → 높이 0, 본문이 탭바 위까지 꽉 찬다
        assertEquals(View.GONE, bannerSlot.visibility)
        val page0 = boundsIn(root, pageHost)
        val tab0 = boundsIn(root, tabBar)
        val slot0 = boundsIn(root, bannerSlot)
        assertEquals(0, slot0.height())
        assertTrue("본문이 탭바 위에서 끝난다", page0.bottom <= tab0.top)
        assertTrue("본문이 남는 높이 전부 차지", page0.height() > 1920 - tab0.height() - 40)
        assertTrue("탭바는 화면 하단 고정", tab0.bottom >= 1920 - 40 * density.toInt())
        // 보드는 본문 안에 있다 (배너·탭바 위)
        val board = requireTag(act, "sudoku_board")
        val boardBounds = boundsIn(root, board)
        assertTrue("보드가 본문 안", boardBounds.bottom <= page0.bottom)

        // 2) 배너가 떴을 때(모의 60dp 배너) → 슬롯이 전용 줄을 차지하고 본문만 그만큼 줄어든다
        val bannerH = (60 * density).toInt()
        act.bannerAdContainer.addView(View(act), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bannerH))
        bannerSlot.visibility = View.VISIBLE
        layoutAt(act)

        val page1 = boundsIn(root, pageHost)
        val tab1 = boundsIn(root, tabBar)
        val slot1 = boundsIn(root, bannerSlot)
        assertTrue("배너 슬롯이 실제로 높이를 가진다", slot1.height() >= bannerH)
        assertTrue("본문이 배너 위에서 끝난다", page1.bottom <= slot1.top)
        assertTrue("배너가 탭바를 가리지 않는다", slot1.bottom <= tab1.top)
        assertEquals("탭바는 배너 유무와 무관하게 하단 고정", tab0.top.toDouble(), tab1.top.toDouble(), 1.0)
        assertEquals("본문이 슬롯 높이만큼 정확히 줄어든다", (page0.height() - slot1.height()).toDouble(), page1.height().toDouble(), 2.0)

        // 3) 배너가 다시 닫히면(GONE) 원래대로
        bannerSlot.visibility = View.GONE
        layoutAt(act)
        val page2 = boundsIn(root, pageHost)
        assertEquals(page0.height(), page2.height())

        // 4) 난이도 선택 화면에서도 같은 3단 구조
        act.goToDifficultySelect()
        layoutAt(act)
        val pageD = boundsIn(root, pageHost)
        val tabD = boundsIn(root, tabBar)
        assertTrue(pageD.bottom <= tabD.top)
    }
}
