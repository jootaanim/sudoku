package com.jootaanim.sudoku

import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

/** 공용 카드 조각 — 제목이 있는 둥근 카드. */
internal fun MainActivity.sectionCard(title: String, tag: String): LinearLayout {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(20f)
        setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        this.tag = tag
    }
    card.addView(
        styledText(title, 16f, col(R.color.text_primary), bold = true).apply {
            setPadding(0, 0, 0, dp(6f))
        }
    )
    return card
}

internal fun MainActivity.hintText(text: String, tag: String? = null): TextView =
    styledText(text, 11.5f, col(R.color.text_muted)).apply {
        setLineSpacing(0f, 1.25f)
        if (tag != null) this.tag = tag
    }

internal fun MainActivity.cardDivider(): View = View(this).apply {
    setBackgroundColor(col(R.color.divider))
    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)).apply {
        topMargin = dp(10f)
        bottomMargin = dp(10f)
    }
}

internal fun MainActivity.smallPill(text: String, tag: String, tint: Int, onClick: () -> Unit): TextView =
    pillButton(
        text = text,
        textColor = tint,
        bg = col(R.color.fill),
        tag = tag,
        heightDp = 28f,
        radiusDp = 9f,
        sizeSp = 11.5f,
        hPadDp = 9f,
    ).apply { setOnClickListener { onClick() } }

// ───────────────────────── 기록 화면 ─────────────────────────

internal fun MainActivity.buildStatsScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
        tag = "stats_screen"
    }
    col.addView(buildHeader(getString(R.string.tab_stats), "stats_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.stats_subtitle), 12.5f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(4f), 0, 0)
        },
        matchWrap(),
    )

    // 요약 카드: 완성한 퍼즐 · 최고 연승
    val summary = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = cardBackground(20f)
        setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        tag = "stats_summary_card"
    }
    summary.addView(
        summaryColumn(
            value = stats.totalClears().toString(),
            label = getString(R.string.stat_total_clears),
            valueTag = "stat_total_clears",
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    summary.addView(
        summaryColumn(
            value = stats.bestStreakOverall().toString(),
            label = getString(R.string.stat_best_streak),
            valueTag = "stat_best_streak",
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    col.addView(summary, matchWrap().apply { topMargin = dp(12f) })

    // 난이도별 카드 4개
    for (d in Difficulty.entries) {
        col.addView(buildDifficultyStatsCard(d), matchWrap().apply { topMargin = dp(10f) })
    }
    col.addView(hintText(getString(R.string.stats_hint), "stats_hint").apply {
        setPadding(0, dp(10f), 0, 0)
    }, matchWrap())

    // 최근 기록
    val recentCard = sectionCard(getString(R.string.recent_title), "stats_recent_card").apply {
        layoutParams = matchWrap().apply { topMargin = dp(10f) }
    }
    if (stats.recent.isEmpty()) {
        recentCard.addView(hintText(getString(R.string.recent_empty), "recent_empty"))
    } else {
        for ((i, r) in stats.recent.take(10).withIndex()) {
            if (i > 0) recentCard.addView(cardDivider())
            recentCard.addView(buildRecentRow(i, r), matchWrap())
        }
    }
    col.addView(recentCard, matchWrap().apply { topMargin = dp(10f) })
    return col
}

private fun MainActivity.summaryColumn(value: String, label: String, valueTag: String): View {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    box.addView(
        styledText(value, 26f, col(R.color.text_primary), bold = true).apply { tag = valueTag }
    )
    box.addView(
        styledText(label, 12f, col(R.color.text_secondary)).apply { setPadding(0, dp(4f), 0, 0) }
    )
    return box
}

private fun MainActivity.buildDifficultyStatsCard(d: Difficulty): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(20f)
        setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        tag = "stats_card_${d.key}"
    }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(difficultyChip(d))
    head.addView(View(this), LinearLayout.LayoutParams(0, dp(1f), 1f))
    head.addView(
        styledText(getString(R.string.stat_clears_format, stats[d].clears), 13f, col(R.color.text_secondary), medium = true).apply {
            tag = "stat_clears_${d.key}"
        }
    )
    card.addView(head, matchWrap())

    val s = stats[d]
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(12f), 0, 0)
    }
    row.addView(
        statCell(
            value = if (s.bestSec > 0) Formats.clock(s.bestSec) else "—",
            label = getString(R.string.stat_best_time),
            valueTag = "stat_best_${d.key}",
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(
        statCell(
            value = if (s.clears > 0) Formats.clock(s.avgSec()) else "—",
            label = getString(R.string.stat_avg_time),
            valueTag = "stat_avg_${d.key}",
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(
        statCell(
            value = s.streak.toString(),
            label = getString(R.string.stat_streak_label),
            valueTag = "stat_streak_${d.key}",
        ),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    card.addView(row, matchWrap())
    return card
}

private fun MainActivity.statCell(value: String, label: String, valueTag: String): View {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    box.addView(
        styledText(value, 16f, col(R.color.text_primary), bold = true).apply { tag = valueTag }
    )
    box.addView(
        styledText(label, 11f, col(R.color.text_muted)).apply { setPadding(0, dp(3f), 0, 0) }
    )
    return box
}

internal fun MainActivity.difficultyChip(d: Difficulty): TextView = TextView(this).apply {
    text = getString(difficultyNameRes(d))
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
    setTextColor(col(difficultyFgRes(d)))
    typeface = boldTypeface()
    includeFontPadding = false
    gravity = Gravity.CENTER
    background = rounded(col(difficultyBgRes(d)), 10f)
    setPadding(dp(10f), dp(5f), dp(10f), dp(5f))
}

private fun MainActivity.buildRecentRow(index: Int, r: RecentGame): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "recent_row_$index"
    }
    row.addView(difficultyChip(r.difficulty))
    val mid = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10f), 0, dp(6f), 0)
    }
    mid.addView(
        styledText(Formats.clock(r.sec), 15f, col(R.color.text_primary), bold = true)
    )
    mid.addView(
        styledText(
            getString(R.string.recent_meta_format, r.mistakes, r.hints),
            11f,
            col(R.color.text_muted),
        ).apply { setPadding(0, dp(2f), 0, 0) }
    )
    row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    row.addView(
        styledText(Formats.dateTime(r.atMillis), 11.5f, col(R.color.text_muted)).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
    )
    return row
}
