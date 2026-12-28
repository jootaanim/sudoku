package com.jootaanim.sudoku

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** 3×3 미니 격자 배지 — 난이도 카드 왼쪽 아이콘. */
internal class MiniGridIcon(context: Context, private val colorRes: Int) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val size = minOf(w, h)
        val gap = size * 0.09f
        val cell = (size - gap * 2f) / 3f
        paint.color = context.col(colorRes)
        for (r in 0..2) {
            for (c in 0..2) {
                val l = c * (cell + gap)
                val t = r * (cell + gap)
                canvas.drawRoundRect(l, t, l + cell, t + cell, cell * 0.28f, cell * 0.28f, paint)
            }
        }
    }
}

/** 공통 헤더 — 왼쪽 제목, 오른쪽 ⓘ 문의하기 버튼. */
internal fun MainActivity.buildHeader(title: String, titleTag: String): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "header_row"
    }
    row.addView(
        styledText(title, 19f, col(R.color.text_primary), bold = true).apply { tag = titleTag },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    val info = TextView(this).apply {
        text = "ⓘ"
        gravity = Gravity.CENTER
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
        setTextColor(col(R.color.text_secondary))
        includeFontPadding = false
        isClickable = true
        isFocusable = true
        tag = "btn_contact"
        contentDescription = getString(R.string.contact_title)
        background = rippleBg(col(R.color.card), 18f, strokeWidthDp = 1f, strokeColor = col(R.color.card_stroke))
        setOnClickListener { showContactDialog() }
    }
    row.addView(info, LinearLayout.LayoutParams(dp(36f), dp(36f)))
    return row
}

// ───────────────────────── 난이도 선택 화면 ─────────────────────────

internal fun MainActivity.buildDifficultyScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16f), dp(8f), dp(16f), dp(20f))
        tag = "difficulty_screen"
    }
    col.addView(buildHeader(getString(R.string.app_name), "game_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.select_difficulty_title), 26f, col(R.color.text_primary), bold = true).apply {
            setPadding(0, dp(14f), 0, 0)
            tag = "difficulty_title"
        },
        matchWrap(),
    )
    col.addView(
        styledText(getString(R.string.select_difficulty_sub), 13.5f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(6f), 0, 0)
            setLineSpacing(0f, 1.25f)
        },
        matchWrap(),
    )
    for (d in Difficulty.entries) {
        col.addView(buildDifficultyCard(d), matchWrap().apply { topMargin = dp(10f) })
    }
    col.addView(
        styledText(
            getString(R.string.difficulty_footer_format, stats.totalClears(), stats.bestStreakOverall()),
            12.5f,
            col(R.color.text_muted),
        ).apply {
            setPadding(0, dp(16f), 0, 0)
            tag = "difficulty_footer"
        },
        matchWrap(),
    )
    return col
}

private fun MainActivity.buildDifficultyCard(d: Difficulty): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = rippleBg(
            col(R.color.card),
            20f,
            strokeWidthDp = 1f,
            strokeColor = col(R.color.card_stroke),
        )
        setPadding(dp(16f), dp(14f), dp(14f), dp(14f))
        isClickable = true
        isFocusable = true
        tag = "diff_${d.key}"
        setOnClickListener { startNewGame(d) }
    }
    val badge = FrameLayout(this).apply {
        background = rounded(col(difficultyBgRes(d)), 15f)
    }
    val icon = MiniGridIcon(this, difficultyFgRes(d))
    badge.addView(icon, FrameLayout.LayoutParams(dp(26f), dp(26f)).apply { gravity = Gravity.CENTER })
    card.addView(badge, LinearLayout.LayoutParams(dp(46f), dp(46f)))

    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12f), 0, dp(8f), 0)
    }
    texts.addView(
        styledText(getString(difficultyNameRes(d)), 17f, col(R.color.text_primary), bold = true).apply {
            tag = "diff_name_${d.key}"
        }
    )
    texts.addView(
        styledText(getString(difficultyClueHintRes(d)), 12f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(3f), 0, 0)
        }
    )
    card.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    card.addView(styledText("›", 22f, col(R.color.text_muted), bold = true))
    return card
}

// ───────────────────────── 게임 화면 ─────────────────────────

internal fun MainActivity.buildGameScreen(st: GameState): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16f), dp(6f), dp(16f), dp(4f))
        tag = "game_screen"
    }
    col.addView(buildHeader(getString(R.string.app_name), "game_title"), matchWrap())

    // 상태 카드: 난이도 칩 · 타이머 / 실수 · 일시정지 · 새 게임
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(18f)
        setPadding(dp(12f), dp(9f), dp(12f), dp(8f))
        tag = "status_card"
    }
    val row1 = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val chip = TextView(this).apply {
        text = getString(difficultyNameRes(st.difficulty))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
        setTextColor(col(difficultyFgRes(st.difficulty)))
        typeface = boldTypeface()
        includeFontPadding = false
        gravity = Gravity.CENTER
        background = rounded(col(difficultyBgRes(st.difficulty)), 10f)
        setPadding(dp(10f), dp(5f), dp(10f), dp(5f))
        tag = "difficulty_chip"
    }
    row1.addView(chip, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
    row1.addView(View(this), LinearLayout.LayoutParams(0, dp(1f), 1f))
    val timer = styledText(Formats.clock(st.elapsedSec), 21f, col(R.color.text_primary), bold = true).apply {
        tag = "timer_text"
    }
    timerView = timer
    row1.addView(timer)
    card.addView(row1, matchWrap())

    val row2 = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val mistakes = styledText("", 12.5f, col(R.color.text_secondary), medium = true).apply { tag = "mistakes_text" }
    mistakesView = mistakes
    row2.addView(mistakes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
    val pauseBtn = pillButton(
        text = getString(R.string.btn_pause),
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        strokeColor = col(R.color.card_stroke),
        tag = "btn_pause",
        heightDp = 30f,
        radiusDp = 10f,
        sizeSp = 12f,
        hPadDp = 10f,
    ).apply { setOnClickListener { pauseGame() } }
    row2.addView(pauseBtn)
    val newBtn = pillButton(
        text = getString(R.string.btn_new_game),
        textColor = col(R.color.indigo),
        bg = col(R.color.indigo_soft),
        strokeColor = col(R.color.indigo_border),
        tag = "btn_new_game",
        heightDp = 30f,
        radiusDp = 10f,
        sizeSp = 12f,
        hPadDp = 10f,
    ).apply { setOnClickListener { confirmNewGame() } }
    row2.addView(newBtn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
        leftMargin = dp(6f)
    })
    card.addView(row2, matchWrap().apply { topMargin = dp(6f) })
    col.addView(card, matchWrap().apply { topMargin = dp(6f) })

    // 보드 카드
    val boardCard = FrameLayout(this).apply {
        background = cardBackground(20f)
        clipToOutline = true
        setPadding(dp(3f), dp(3f), dp(3f), dp(3f))
        tag = "board_card"
    }
    val actSettings = settings
    val board = SudokuBoardView(this).apply {
        tag = "sudoku_board"
        state = st
        settings = actSettings
        contentDescription = if (st.selected in 0 until SudokuEngine.CELLS) {
            getString(R.string.cell_desc, st.selected / 9 + 1, st.selected % 9 + 1)
        } else {
            getString(R.string.board_desc)
        }
        onCellTap = { idx -> onCellSelected(idx) }
    }
    boardView = board
    boardCard.addView(board, FrameLayout.LayoutParams(MainActivity.MATCH, MainActivity.WRAP))
    if (st.paused) {
        boardCard.addView(buildPauseOverlay(), FrameLayout.LayoutParams(MainActivity.MATCH, MainActivity.MATCH))
    }
    col.addView(boardCard, matchWrap().apply { topMargin = dp(6f) })

    // 동작 버튼: 실행 취소 · 지우기 · 메모 · 힌트
    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "action_row"
    }
    fun actionBtn(text: String, tag: String, onClick: () -> Unit): TextView = pillButton(
        text = text,
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        strokeColor = col(R.color.card_stroke),
        tag = tag,
        heightDp = 38f,
        radiusDp = 13f,
        sizeSp = 13f,
        hPadDp = 4f,
    ).apply { setOnClickListener { onClick() } }
    val undo = actionBtn(getString(R.string.btn_undo), "btn_undo") { onUndo() }
    val erase = actionBtn(getString(R.string.btn_erase), "btn_erase") { onErase() }
    val notes = actionBtn(getString(R.string.btn_notes), "btn_notes") { onToggleNotes() }
    notesButton = notes
    val hint = actionBtn(getString(R.string.btn_hint), "btn_hint") { onHint() }
    for ((i, b) in listOf(undo, erase, notes, hint).withIndex()) {
        actions.addView(
            b,
            LinearLayout.LayoutParams(0, dp(38f), 1f).apply { leftMargin = if (i == 0) 0 else dp(6f) },
        )
    }
    col.addView(actions, matchWrap().apply { topMargin = dp(6f) })

    // 숫자 패드 1~9
    val pad = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "number_pad"
    }
    for (d in 1..9) {
        val tv = TextView(this).apply {
            text = d.toString()
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = boldTypeface()
            includeFontPadding = false
            setTextColor(col(R.color.text_primary))
            background = rounded(col(R.color.number_bg), 12f, 1f, col(R.color.card_stroke))
            isClickable = true
            isFocusable = true
            tag = "num_$d"
            setOnClickListener { onNumber(d) }
        }
        numberButtons.add(tv)
        pad.addView(tv, LinearLayout.LayoutParams(0, dp(44f), 1f).apply { leftMargin = if (d == 1) 0 else dp(3f) })
    }
    col.addView(pad, matchWrap().apply { topMargin = dp(6f) })

    updateMistakesText(st)
    updateNotesButton(st)
    updateNumberButtons(st)
    return col
}

/** 일시정지 오버레이 — 보드 위를 불투명하게 덮고 ‘계속하기’ 버튼을 보여 준다. */
private fun MainActivity.buildPauseOverlay(): View {
    val overlay = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        background = rounded(col(R.color.board_bg), 20f)
        tag = "pause_overlay"
        isClickable = true
        isFocusable = true
    }
    overlay.addView(
        styledText(getString(R.string.paused_title), 22f, col(R.color.text_primary), bold = true).apply {
            tag = "paused_title"
        },
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        },
    )
    overlay.addView(
        styledText(getString(R.string.paused_sub), 13f, col(R.color.text_secondary)).apply {
            gravity = Gravity.CENTER
            setPadding(dp(28f), dp(8f), dp(28f), dp(18f))
        },
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        },
    )
    val resume = pillButton(
        text = getString(R.string.btn_resume_play),
        textColor = col(R.color.white),
        bg = col(R.color.indigo),
        tag = "btn_resume_play",
        heightDp = 44f,
        radiusDp = 14f,
        sizeSp = 14.5f,
        hPadDp = 24f,
    ).apply { setOnClickListener { resumeGame() } }
    overlay.addView(
        resume,
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(44f)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        },
    )
    return overlay
}
