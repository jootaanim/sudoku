package com.jootaanim.sudoku

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class MainActivity : AppCompatActivity() {

    internal lateinit var store: SudokuStore
    internal lateinit var settings: GameSettings
    internal lateinit var stats: GameStats

    /** 진행 중인 판 — null 이면 난이도 선택 화면. */
    internal var game: GameState? = null
    internal var tab: Int = TAB_GAME

    internal var scrollToTopOnRender = false
    internal var boardView: SudokuBoardView? = null
    internal var timerView: TextView? = null
    internal var mistakesView: TextView? = null
    internal var notesButton: TextView? = null
    internal val numberButtons = ArrayList<TextView>()

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var tabBar: LinearLayout
    internal var pageScroll: ScrollView? = null
    internal var bannerAdView: AdView? = null
    internal val tabViews = ArrayList<TextView>()

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구 · v1.0.1)
    internal lateinit var billing: BillingManager
    internal var adsRemoved = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null

    private var timerTicks = 0

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            tickTimer()
            handler.postDelayed(this, TICK_MS)
        }
    }

    /** 앱 언어 설정을 attachBaseContext 단계에서 바로 적용한다. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapLanguage(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLocale.attach(resources)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = SudokuStore(this)
        settings = store.loadSettings()
        stats = store.loadStats()
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })

        // 저장된 테마 모드(시스템/라이트/다크)를 앱 시작 시 적용한다.
        applyThemeMode(settings.themeMode)

        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_GAME).coerceIn(0, TAB_SETTINGS)
        }
        if (game == null && savedInstanceState == null) {
            // 진행 상태 자동 저장 복원 — 앱을 껐다 켜면 풀던 판이 그대로 남아 있고,
            // 화면을 떠나던 순간 일시정지 상태로 저장되어 ‘계속하기’로 이어진다.
            store.loadGame()?.let { saved ->
                if (!saved.completed) {
                    if (saved.limitReached) saved.limitReached = false
                    game = saved
                }
            }
        }

        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight()
            isAppearanceLightNavigationBars = !isNight()
        }

        render()
        setupBanner()
        if (billingEnabled()) billing.start()
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
    }

    override fun onResume() {
        super.onResume()
        startTicker()
        if (!adsRemoved) bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
    }

    override fun onPause() {
        stopTicker()
        // 앱을 떠나면 자동 일시정지 — 타이머가 흐르지 않고, 돌아오면 ‘계속하기’를 누른다.
        val st = game
        if (st != null && !st.completed && !st.limitReached && !st.paused) {
            st.paused = true
            store.saveGame(st)
        }
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        stopTicker()
        bannerAdView?.destroy()
        bannerAdView = null
        if (::billing.isInitialized) billing.destroy()
        super.onDestroy()
    }

    // ───────────────────────── 타이머 ─────────────────────────

    private fun startTicker() {
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, TICK_MS)
    }

    private fun stopTicker() {
        handler.removeCallbacks(ticker)
    }

    /** 1초마다 불린다 — 진행 중이고 일시정지·완성·실수 초과가 아니면 시간을 1초 더한다. */
    internal fun tickTimer() {
        val st = game ?: return
        if (st.completed || st.paused || st.limitReached) return
        st.elapsedSec++
        timerTicks++
        if (timerTicks % 5 == 0) store.saveGame(st)
        refreshTimerText()
    }

    internal fun refreshTimerText() {
        val st = game ?: return
        timerView?.text = Formats.clock(st.elapsedSec)
    }

    // ───────────────────────── 화면 구성 ─────────────────────────

    internal fun selectTab(index: Int) {
        val next = index.coerceIn(0, TAB_SETTINGS)
        if (tab == next) return
        tab = next
        scrollToTopOnRender = true
        render()
    }

    internal fun render() {
        if (!::pageHost.isInitialized) return
        pageHost.removeAllViews()
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
        boardView = null
        timerView = null
        mistakesView = null
        notesButton = null
        numberButtons.clear()
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            tag = "page_scroll"
            setPadding(0, 0, 0, dp(6f))
        }
        val content: View = when (tab) {
            TAB_GAME -> {
                val g = game
                if (g == null) buildDifficultyScreen() else buildGameScreen(g)
            }
            TAB_STATS -> buildStatsScreen()
            else -> buildSettingsScreen()
        }
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        pageHost.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
        pageScroll = scroll
        updateTabBar()
        if (scrollToTopOnRender) {
            scrollToTopOnRender = false
            scroll.scrollTo(0, 0)
        }
    }

    private fun updateTabBar() {
        for ((i, v) in tabViews.withIndex()) {
            val selected = i == tab
            v.setTextColor(col(if (selected) R.color.indigo else R.color.text_secondary))
            v.background = rounded(col(if (selected) R.color.indigo_soft else R.color.card), 15f)
        }
    }

    // ───────────────────────── 게임 동작 ─────────────────────────

    internal fun startNewGame(difficulty: Difficulty) {
        launchNewGame(SudokuEngine.generate(difficulty))
    }

    /** 준비된 퍼즐로 새 판을 시작한다(생성과 테스트 주입 공용). */
    internal fun launchNewGame(puzzle: Puzzle) {
        val st = GameLogic.newGame(puzzle)
        game = st
        store.saveGame(st)
        tab = TAB_GAME
        scrollToTopOnRender = true
        render()
    }

    internal fun goToDifficultySelect() {
        game = null
        store.clearGame()
        tab = TAB_GAME
        scrollToTopOnRender = true
        render()
    }

    internal fun confirmNewGame() {
        val st = game ?: return
        if (st.completed || st.limitReached) {
            goToDifficultySelect()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirm_new_title)
            .setMessage(R.string.confirm_new_msg)
            .setPositiveButton(R.string.btn_start) { _, _ -> goToDifficultySelect() }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun restartCurrentPuzzle() {
        val st = game ?: return
        val fresh = GameLogic.restart(st)
        game = fresh
        store.saveGame(fresh)
        scrollToTopOnRender = true
        render()
    }

    internal fun pauseGame() {
        val st = game ?: return
        if (st.completed || st.limitReached || st.paused) return
        st.paused = true
        store.saveGame(st)
        render()
    }

    internal fun resumeGame() {
        val st = game ?: return
        if (!st.paused) return
        st.paused = false
        store.saveGame(st)
        render()
    }

    internal fun onCellSelected(index: Int) {
        val st = game ?: return
        if (GameLogic.select(st, index)) {
            store.saveGame(st)
            refreshGameUi()
        }
    }

    internal fun onNumber(digit: Int) {
        val st = game ?: return
        when (GameLogic.input(st, digit, settings)) {
            InputResult.BLOCKED -> {
                if (st.selected !in 0 until SudokuEngine.CELLS && !st.completed && !st.paused && !st.limitReached) {
                    toast(getString(R.string.toast_select_cell))
                }
            }
            InputResult.GIVEN -> toast(getString(R.string.toast_cell_locked))
            InputResult.SAME -> Unit
            InputResult.NOTE -> {
                store.saveGame(st)
                refreshGameUi()
            }
            InputResult.CORRECT -> {
                store.saveGame(st)
                refreshGameUi()
            }
            InputResult.WRONG -> {
                vibrateShort()
                store.saveGame(st)
                refreshGameUi()
            }
            InputResult.COMPLETED -> handleCompleted()
            InputResult.LIMIT_REACHED -> handleLimitReached()
        }
    }

    internal fun onErase() {
        val st = game ?: return
        if (GameLogic.erase(st)) {
            store.saveGame(st)
            refreshGameUi()
        } else if (st.selected in 0 until SudokuEngine.CELLS && st.isGiven(st.selected)) {
            toast(getString(R.string.toast_cell_locked))
        } else if (st.selected !in 0 until SudokuEngine.CELLS && !st.completed && !st.paused && !st.limitReached) {
            toast(getString(R.string.toast_select_cell))
        }
    }

    internal fun onUndo() {
        val st = game ?: return
        if (GameLogic.undo(st)) {
            store.saveGame(st)
            refreshGameUi()
        } else {
            toast(getString(R.string.toast_undo_empty))
        }
    }

    internal fun onToggleNotes() {
        val st = game ?: return
        if (st.completed || st.limitReached) return
        val on = GameLogic.toggleNoteMode(st)
        store.saveGame(st)
        refreshGameUi()
        toast(getString(if (on) R.string.toast_notes_on else R.string.toast_notes_off))
    }

    internal fun onHint() {
        val st = game ?: return
        val target = GameLogic.hint(st)
        if (target < 0) {
            if (!st.completed && !st.limitReached && !st.paused) toast(getString(R.string.toast_hint_none))
            return
        }
        if (st.completed) {
            handleCompleted()
        } else {
            store.saveGame(st)
            refreshGameUi()
            toast(getString(R.string.toast_hint_added))
        }
    }

    private fun handleCompleted() {
        val st = game ?: return
        val prevBest = stats[st.difficulty].bestSec
        val newBest = prevBest == 0 || st.elapsedSec < prevBest
        StatsLogic.recordCompletion(stats, st, AppClock.nowMillis())
        store.saveStats(stats)
        store.clearGame()
        render()
        showWinDialog(st, newBest)
    }

    private fun handleLimitReached() {
        val st = game ?: return
        StatsLogic.recordFailure(stats, st.difficulty)
        store.saveStats(stats)
        store.saveGame(st)
        vibrateShort()
        render()
        showGameOverDialog()
    }

    internal fun showWinDialog(st: GameState, newBest: Boolean) {
        val message = buildString {
            append(getString(R.string.win_msg, getString(difficultyNameRes(st.difficulty)), Formats.clock(st.elapsedSec)))
            append("\n")
            append(getString(R.string.win_mistakes_hints, st.mistakes, st.hintsUsed))
            if (newBest) {
                append("\n")
                append(getString(R.string.win_new_record))
            }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.win_title)
            .setMessage(message)
            .setPositiveButton(R.string.btn_new_puzzle) { _, _ -> goToDifficultySelect() }
            .setNegativeButton(R.string.btn_close, null)
            .setCancelable(false)
            .show()
    }

    internal fun showGameOverDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.game_over_title)
            .setMessage(R.string.game_over_msg)
            .setPositiveButton(R.string.btn_retry_puzzle) { _, _ -> restartCurrentPuzzle() }
            .setNegativeButton(R.string.btn_new_puzzle) { _, _ -> goToDifficultySelect() }
            .setCancelable(false)
            .show()
    }

    /** 숫자 입력·메모·실행취소 뒤 보드·숫자패드·버튼만 가볍게 다시 칠한다. */
    internal fun refreshGameUi() {
        val st = game ?: return
        val b = boardView ?: return
        b.state = st
        b.settings = settings
        b.invalidate()
        b.contentDescription = if (st.selected in 0 until SudokuEngine.CELLS) {
            getString(R.string.cell_desc, st.selected / 9 + 1, st.selected % 9 + 1)
        } else {
            getString(R.string.board_desc)
        }
        timerView?.text = Formats.clock(st.elapsedSec)
        updateMistakesText(st)
        updateNotesButton(st)
        updateNumberButtons(st)
    }

    internal fun updateMistakesText(st: GameState) {
        val tv = mistakesView ?: return
        if (!settings.showMistakes) {
            tv.visibility = View.GONE
            return
        }
        tv.visibility = View.VISIBLE
        tv.text = if (settings.mistakeLimit) {
            getString(R.string.mistakes_format, st.mistakes, GameLogic.MISTAKE_LIMIT)
        } else {
            getString(R.string.mistakes_unlimited, st.mistakes)
        }
        tv.setTextColor(col(if (st.mistakes > 0) R.color.red_now else R.color.text_secondary))
    }

    internal fun updateNotesButton(st: GameState) {
        val b = notesButton ?: return
        val active = st.noteMode
        b.background = rippleBg(
            col(if (active) R.color.indigo else R.color.fill),
            13f,
            strokeWidthDp = if (active) 0f else 1f,
            strokeColor = if (active) 0 else col(R.color.card_stroke),
        )
        b.setTextColor(col(if (active) R.color.white else R.color.text_primary))
    }

    internal fun updateNumberButtons(st: GameState) {
        for ((i, tv) in numberButtons.withIndex()) {
            val digit = i + 1
            val done = isDigitComplete(st, digit)
            val disabled = done || st.completed || st.paused || st.limitReached
            tv.setTextColor(col(if (disabled) R.color.number_disabled else R.color.text_primary))
            tv.background = rounded(
                col(if (disabled) R.color.fill else R.color.number_bg),
                12f,
                1f,
                col(R.color.card_stroke),
            )
            tv.isClickable = !disabled
            tv.isEnabled = !disabled
        }
    }

    private fun isDigitComplete(st: GameState, digit: Int): Boolean {
        var correct = 0
        for (i in 0 until SudokuEngine.CELLS) {
            if (st.values[i] == digit && st.solution[i] == digit) correct++
        }
        return correct >= 9
    }

    private fun vibrateShort() {
        if (!settings.vibration || isTestEnvironment()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Vibrator::class.java)
                v?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Throwable) {
            // 진동을 못 울려도 게임 진행에는 지장이 없다.
        }
    }

    // ───────────────────────── 테마 · 언어 ─────────────────────────

    internal fun applyThemeMode(mode: Int) {
        val target = when (mode) {
            GameSettings.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            GameSettings.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != target) {
            AppCompatDelegate.setDefaultNightMode(target)
        }
    }

    internal fun setThemeMode(mode: Int) {
        val m = mode.coerceIn(0, 2)
        settings.themeMode = m
        store.saveSettings(settings)
        applyThemeMode(m)
        // recreate 가 즉시 일어나지 않는 환경(테스트 등)을 위해 한 번 더 그린다.
        render()
    }

    internal fun currentLanguageTag(): String = store.languageTag()

    internal fun showThemeDialog() {
        val labels = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark),
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_theme_title)
            .setSingleChoiceItems(labels, settings.themeMode.coerceIn(0, 2)) { dialog, which ->
                dialog.dismiss()
                setThemeMode(which)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun showLanguageDialog() {
        val tags = LANGUAGE_TAGS
        val labels = arrayOf(
            getString(R.string.language_system),
            "한국어", "English", "日本語", "繁體中文", "Español",
            "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt",
        )
        val current = currentLanguageTag()
        val checked = tags.indexOf(current).let { if (it < 0) 0 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_language_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                if (tags[which] != current) applyLanguage(tags[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** 앱 언어를 저장하고 화면을 다시 만든다. 빈 문자열이면 시스템 기본. */
    internal fun applyLanguage(tag: String) {
        store.setLanguageTag(tag)
        try {
            recreate()
        } catch (_: Throwable) {
            // 테스트 환경 등에서 recreate 가 지원되지 않아도 저장은 끝났다.
        }
    }

    // ───────────────────────── 설정 동작 ─────────────────────────

    internal fun saveSettingsAndRender() {
        store.saveSettings(settings)
        render()
    }

    internal fun confirmResetStats() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_reset_stats_title)
            .setMessage(R.string.dialog_reset_stats_msg)
            .setPositiveButton(R.string.btn_reset) { _, _ ->
                StatsLogic.reset(stats)
                store.saveStats(stats)
                toast(getString(R.string.toast_reset_done))
                render()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    // ───────────────────────── 문의하기 · 링크 ─────────────────────────

    internal fun showContactDialog() {
        val email = getString(R.string.contact_email_value)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22f), dp(8f), dp(22f), 0)
            tag = "contact_dialog_body"
        }
        fun infoRow(label: String, value: String, valueTag: String) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(6f), 0, dp(6f))
            }
            row.addView(
                styledText(label, 13.5f, col(R.color.text_secondary)),
                LinearLayout.LayoutParams(dp(76f), ViewGroup.LayoutParams.WRAP_CONTENT),
            )
            row.addView(
                styledText(value, 15f, col(R.color.text_primary), bold = true).apply { tag = valueTag },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
            )
            box.addView(row, matchWrap())
        }
        infoRow(getString(R.string.contact_operator), "psdus", "contact_operator_value")
        infoRow(getString(R.string.contact_email_label), email, "contact_email_value")

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10f), 0, 0)
        }
        val mail = pillButton(
            text = getString(R.string.contact_send_mail),
            textColor = col(R.color.white),
            bg = col(R.color.indigo),
            tag = "contact_send_mail",
            heightDp = 40f,
            radiusDp = 13f,
            sizeSp = 13.5f,
        ).apply { setOnClickListener { sendEmail(email) } }
        val copy = pillButton(
            text = getString(R.string.contact_copy_email),
            textColor = col(R.color.text_primary),
            bg = col(R.color.fill),
            strokeColor = col(R.color.card_stroke),
            tag = "contact_copy_email",
            heightDp = 40f,
            radiusDp = 13f,
            sizeSp = 13.5f,
        ).apply { setOnClickListener { copyEmail(email) } }
        actions.addView(mail, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        actions.addView(
            copy,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(8f) },
        )
        box.addView(actions, matchWrap())

        val links = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8f), 0, 0)
        }
        val page = pillButton(
            text = getString(R.string.contact_page),
            textColor = col(R.color.indigo),
            bg = col(R.color.indigo_soft),
            strokeColor = col(R.color.indigo_border),
            tag = "contact_open_page",
            heightDp = 38f,
            radiusDp = 12f,
            sizeSp = 13f,
        ).apply { setOnClickListener { openUrl(getString(R.string.contact_url)) } }
        val privacy = pillButton(
            text = getString(R.string.privacy_policy),
            textColor = col(R.color.text_secondary),
            bg = col(R.color.fill),
            tag = "contact_privacy",
            heightDp = 38f,
            radiusDp = 12f,
            sizeSp = 12.5f,
        ).apply { setOnClickListener { openUrl(getString(R.string.privacy_policy_url)) } }
        links.addView(page, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        links.addView(
            privacy,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(8f) },
        )
        box.addView(links, matchWrap())

        box.addView(
            styledText(getString(R.string.contact_note), 11.5f, col(R.color.text_muted)).apply {
                setLineSpacing(0f, 1.25f)
                setPadding(0, dp(12f), 0, dp(4f))
                tag = "contact_note"
            },
            matchWrap(),
        )

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.contact_title)
            .setView(box)
            .setNegativeButton(R.string.btn_close, null)
            .show()
    }

    internal fun sendEmail(email: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_mail_subject))
            }
            startActivity(intent)
        } catch (_: Throwable) {
            toast(getString(R.string.toast_no_mail_app))
        }
    }

    internal fun copyEmail(email: String) {
        try {
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText("email", email))
            toast(getString(R.string.toast_email_copied))
        } catch (_: Throwable) {
            // 복사 실패는 조용히 넘긴다.
        }
    }

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Throwable) {
                toast(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        // 로드가 끝나는 사이에 광고 제거를 구매했을 수 있다 — 다시 보이지 않게 차단한다.
                        if (adsRemoved || AdFreeStore.isAdFree(this@MainActivity)) {
                            bannerSlot.visibility = View.GONE
                            return
                        }
                        // 배너 슬롯은 본문 아래 전용 줄을 차지한다 — 본문을 가리지 않고 그만큼 본문이 줄어든다.
                        bannerSlot.visibility = View.VISIBLE
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // 로드 실패·광고 없음 상태에서는 슬롯을 접어(높이 0) 빈 공간을 남기지 않는다.
                        bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK를 초기화하지 않는다. */
    private fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 설정 화면 '광고 제거' 가격 버튼 — Play 결제 화면을 연다. */
    internal fun requestRemoveAdsPurchase() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 설정 화면 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun requestRemoveAdsRestore() {
        if (::billing.isInitialized) billing.restore()
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 설정 화면의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            toast(getString(R.string.remove_ads_status_purchased))
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 설정 화면의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(col(when (st.status) {
                BillingManager.Status.PURCHASED,
                BillingManager.Status.RESTORED,
                BillingManager.Status.CONNECTED -> R.color.blue
                BillingManager.Status.CANCELED,
                BillingManager.Status.RESTORE_EMPTY,
                BillingManager.Status.UNAVAILABLE -> R.color.text_secondary
                BillingManager.Status.FAILED,
                BillingManager.Status.PRODUCT_UNAVAILABLE -> R.color.red_now
                else -> R.color.indigo
            }))
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
    }

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(R.color.ground))
            tag = "root_column"
        }

        // 1) 본문 — 남는 높이 전부. 배너가 뜨면 그 높이만큼 줄어든다.
        pageHost = FrameLayout(this).apply { tag = "page_host" }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        // 2) AdMob 적응형 배너 슬롯 — 로드 전·실패 시 GONE(높이 0). 위쪽에 얇은 1dp 구분선.
        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(col(R.color.card))
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        val topLine = View(this).apply {
            setBackgroundColor(col(R.color.divider))
            tag = "banner_top_line"
        }
        bannerSlot.addView(topLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        // 3) 하단 탭 내비게이션 — 본문·배너 아래 전용 줄.
        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(col(R.color.card), 21f)
            elevation = dp(10f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(56f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            R.string.tab_game to "tab_game",
            R.string.tab_stats to "tab_stats",
            R.string.tab_settings to "tab_settings",
        )
        for ((i, entry) in entries.withIndex()) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f)
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                tag = entry.second
                layoutParams = LinearLayout.LayoutParams(0, dp(44f), 1f).apply {
                    topMargin = dp(6f)
                    bottomMargin = dp(6f)
                }
                setOnClickListener { selectTab(i) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    companion object {
        const val TAB_GAME = 0
        const val TAB_STATS = 1
        const val TAB_SETTINGS = 2

        /** 1초마다 타이머 갱신 */
        const val TICK_MS = 1_000L

        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

        /** 언어 선택지 — "" 은 시스템 기본. */
        val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

        /** 저장된 앱 언어 설정이 있으면 그 로케일로 리소스를 감싼다. */
        fun wrapLanguage(base: Context): Context {
            val tag = base.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(SudokuStore.KEY_LANGUAGE, "") ?: ""
            if (tag.isEmpty()) return base
            val locale = Locale.forLanguageTag(tag)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}
