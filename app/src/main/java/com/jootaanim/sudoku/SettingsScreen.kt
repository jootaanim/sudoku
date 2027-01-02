package com.jootaanim.sudoku

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.switchmaterial.SwitchMaterial

/** ‘설정’ 화면 — 앱 공유, 화면 테마, 게임 옵션, 언어, 문의하기 · 앱 정보, 데이터. */
internal fun MainActivity.buildSettingsScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
        tag = "settings_screen"
    }
    col.addView(buildHeader(getString(R.string.tab_settings), "settings_title"), matchWrap())
    // 가이드 16번 — 제목만 봐도 아는 항목(상단 부제·공유·문의/개인정보 행)에는 회색 설명 문구를 넣지 않는다.
    // 가이드 14번 — `앱 공유하기` · `개발자의 다른 앱 보기` 카드를 설정 탭 제일 위(헤더 바로 아래 첫 카드)에 둔다.
    col.addView(buildShareCard(), matchWrap().apply { topMargin = dp(12f) })
    col.addView(buildDisplayCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildGameplayCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildLanguageCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildInfoCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildDataCard(), matchWrap().apply { topMargin = dp(10f) })
    return col
}

// ───────────────────────── 앱 공유 · 개발자의 다른 앱 보기 (가이드 14번) ─────────────────────────

private fun MainActivity.buildShareCard(): View {
    val card = sectionCard(getString(R.string.share_section_title), "settings_share_card")
    card.addView(
        linkRow(getString(R.string.settings_share_title), "btn_share_app") { shareApp() },
        matchWrap(),
    )
    card.addView(cardDivider())
    card.addView(
        linkRow(getString(R.string.settings_more_apps_title), "btn_more_apps") { openDeveloperApps() },
        matchWrap(),
    )
    return card
}

// ───────────────────────── 화면 (테마) ─────────────────────────

private fun MainActivity.buildDisplayCard(): View {
    val card = sectionCard(getString(R.string.section_appearance), "settings_display_card")
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(4f), 0, 0)
    }
    row.addView(
        styledText(getString(R.string.theme_label), 14.5f, col(R.color.text_primary), bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(
        styledText(themeDisplayName(), 13.5f, col(R.color.indigo), bold = true).apply { tag = "theme_value" },
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            rightMargin = dp(8f)
        },
    )
    row.addView(smallPill(getString(R.string.btn_change), "btn_theme", col(R.color.indigo)) { showThemeDialog() })
    card.addView(row, matchWrap())
    return card
}

internal fun MainActivity.themeDisplayName(): String = when (settings.themeMode) {
    GameSettings.THEME_LIGHT -> getString(R.string.theme_light)
    GameSettings.THEME_DARK -> getString(R.string.theme_dark)
    else -> getString(R.string.theme_system)
}

// ───────────────────────── 게임 옵션 ─────────────────────────

private fun MainActivity.buildGameplayCard(): View {
    val card = sectionCard(getString(R.string.section_game), "settings_game_card")
    card.addView(
        switchRow(
            title = getString(R.string.setting_show_mistakes),
            sub = getString(R.string.setting_show_mistakes_sub),
            key = "show_mistakes",
            checked = settings.showMistakes,
        ) { checked ->
            settings.showMistakes = checked
            saveSettingsAndRender()
        },
        matchWrap().apply { topMargin = dp(2f) },
    )
    card.addView(cardDivider())
    card.addView(
        switchRow(
            title = getString(R.string.setting_mistake_limit),
            sub = getString(R.string.setting_mistake_limit_sub),
            key = "mistake_limit",
            checked = settings.mistakeLimit,
        ) { checked ->
            settings.mistakeLimit = checked
            saveSettingsAndRender()
        },
        matchWrap(),
    )
    card.addView(cardDivider())
    card.addView(
        switchRow(
            title = getString(R.string.setting_highlight_same),
            sub = getString(R.string.setting_highlight_same_sub),
            key = "highlight_same",
            checked = settings.highlightSame,
        ) { checked ->
            settings.highlightSame = checked
            saveSettingsAndRender()
        },
        matchWrap(),
    )
    card.addView(cardDivider())
    card.addView(
        switchRow(
            title = getString(R.string.setting_vibration),
            sub = getString(R.string.setting_vibration_sub),
            key = "vibration",
            checked = settings.vibration,
        ) { checked ->
            settings.vibration = checked
            saveSettingsAndRender()
        },
        matchWrap(),
    )
    return card
}

private fun MainActivity.switchRow(
    title: String,
    sub: String,
    key: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        isFocusable = true
        tag = "row_$key"
    }
    val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    texts.addView(styledText(title, 14.5f, col(R.color.text_primary), bold = true))
    texts.addView(
        styledText(sub, 11.5f, col(R.color.text_muted)).apply {
            setPadding(0, dp(3f), 0, 0)
            setLineSpacing(0f, 1.2f)
        }
    )
    row.addView(
        texts,
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(10f) },
    )
    val sw = SwitchMaterial(this).apply {
        isChecked = checked
        tag = "switch_$key"
        setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
    }
    row.addView(sw)
    row.setOnClickListener { sw.toggle() }
    return row
}

// ───────────────────────── 언어 ─────────────────────────

private fun MainActivity.buildLanguageCard(): View {
    val card = sectionCard(getString(R.string.section_language), "settings_language_card")
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(4f), 0, 0)
    }
    row.addView(
        styledText(getString(R.string.language_label), 14.5f, col(R.color.text_primary), bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(
        styledText(languageDisplayName(), 13.5f, col(R.color.indigo), bold = true).apply { tag = "language_value" },
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            rightMargin = dp(8f)
        },
    )
    row.addView(smallPill(getString(R.string.btn_change), "btn_language", col(R.color.indigo)) { showLanguageDialog() })
    card.addView(row, matchWrap())
    return card
}

/** 현재 언어 설정의 표시 이름. */
internal fun MainActivity.languageDisplayName(): String = when (currentLanguageTag()) {
    "" -> getString(R.string.language_system)
    "ko" -> "한국어"
    "en" -> "English"
    "ja" -> "日本語"
    "zh-TW" -> "繁體中文"
    "es" -> "Español"
    "pt-BR" -> "Português (Brasil)"
    "de" -> "Deutsch"
    "fr" -> "Français"
    "id" -> "Bahasa Indonesia"
    "vi" -> "Tiếng Việt"
    else -> getString(R.string.language_system)
}

// ───────────────────────── 문의하기 · 앱 정보 ─────────────────────────

private fun MainActivity.buildInfoCard(): View {
    val card = sectionCard(getString(R.string.section_info), "settings_info_card")

    val contact = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isClickable = true
        isFocusable = true
        tag = "btn_contact_settings"
        background = rippleBg(col(R.color.card), 12f)
        setOnClickListener { showContactDialog() }
    }
    contact.addView(styledText(getString(R.string.contact_open), 14.5f, col(R.color.indigo), bold = true))
    contact.addView(
        styledText(getString(R.string.contact_inline_format), 12f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(3f), 0, 0)
        }
    )
    card.addView(contact, matchWrap())
    card.addView(cardDivider())

    card.addView(linkRow(getString(R.string.contact_page), "btn_contact_page") {
        openUrl(getString(R.string.contact_url))
    }, matchWrap())
    card.addView(cardDivider())
    card.addView(linkRow(getString(R.string.privacy_policy), "btn_privacy_policy") { openPrivacyPolicy() }, matchWrap())
    card.addView(cardDivider())

    val versionRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    versionRow.addView(
        styledText(getString(R.string.app_version), 14.5f, col(R.color.text_primary), bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    versionRow.addView(
        styledText(getString(R.string.app_version_label), 14f, col(R.color.text_secondary), bold = true).apply {
            tag = "app_version"
        }
    )
    card.addView(versionRow, matchWrap())
    card.addView(cardDivider())
    card.addView(hintText(getString(R.string.local_only_notice), "local_only_notice"))
    card.addView(
        hintText(getString(R.string.admob_notice), "admob_notice").apply {
            setPadding(0, dp(8f), 0, 0)
        }
    )
    return card
}

private fun MainActivity.linkRow(title: String, tag: String, onClick: () -> Unit): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        isFocusable = true
        this.tag = tag
        background = rippleBg(col(R.color.card), 12f)
        setOnClickListener { onClick() }
    }
    row.addView(
        styledText(title, 14.5f, col(R.color.indigo), bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(styledText("›", 16f, col(R.color.text_muted), bold = true))
    return row
}

// ───────────────────────── 데이터 ─────────────────────────

private fun MainActivity.buildDataCard(): View {
    val card = sectionCard(getString(R.string.section_data), "settings_data_card")
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isClickable = true
        isFocusable = true
        tag = "btn_reset_stats"
        background = rippleBg(col(R.color.card), 12f)
        setOnClickListener { confirmResetStats() }
    }
    // 가이드 16번 — '기록 초기화'는 제목만으로 충분해 회색 설명 문구를 두지 않는다(확인 다이얼로그에서 다시 안내).
    row.addView(styledText(getString(R.string.reset_stats_title), 14.5f, col(R.color.red_now), bold = true))
    card.addView(row, matchWrap())
    return card
}
