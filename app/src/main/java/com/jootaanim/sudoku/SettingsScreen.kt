package com.jootaanim.sudoku

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.switchmaterial.SwitchMaterial

/** ‘설정’ 화면 — 화면 테마, 게임 옵션, 언어, 문의하기 · 앱 정보, 데이터. */
internal fun MainActivity.buildSettingsScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
        tag = "settings_screen"
    }
    col.addView(buildHeader(getString(R.string.tab_settings), "settings_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.settings_subtitle), 12.5f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(4f), 0, 0)
        },
        matchWrap(),
    )

    // 광고 제거(인앱 결제) 카드 — 개인용 무광고 빌드(billing_enabled=false)에는 나오지 않는다.
    if (billingEnabled()) {
        col.addView(buildRemoveAdsCard(), matchWrap().apply { topMargin = dp(12f) })
    }
    col.addView(buildDisplayCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildGameplayCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildLanguageCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildInfoCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildDataCard(), matchWrap().apply { topMargin = dp(10f) })
    return col
}

// ───────────────────────── 광고 제거 (인앱 결제) ─────────────────────────

private fun MainActivity.buildRemoveAdsCard(): View {
    val card = sectionCard(getString(R.string.remove_ads_title), "remove_ads_card")
    removeAdsCard = card

    val badge = styledText(getString(R.string.remove_ads_done_badge), 12.5f, col(R.color.blue), bold = true).apply {
        gravity = Gravity.CENTER
        includeFontPadding = false
        setPadding(dp(10f), dp(6f), dp(10f), dp(6f))
        background = rounded(col(R.color.blue_soft), 14f)
        visibility = View.GONE
        tag = "remove_ads_badge"
    }
    card.addView(badge, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(10f) })
    removeAdsBadge = badge

    val sub = styledText(getString(R.string.remove_ads_sub), 13f, col(R.color.text_secondary)).apply {
        setLineSpacing(0f, 1.35f)
        tag = "remove_ads_sub"
    }
    card.addView(sub, matchWrap().apply { bottomMargin = dp(14f) })
    removeAdsSub = sub

    val priceBtn = pillButton(
        text = getString(R.string.remove_ads_button, AdFreeStore.DEFAULT_PRICE),
        textColor = col(R.color.white),
        bg = col(R.color.indigo),
        tag = "remove_ads_price_btn",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 15f,
        hPadDp = 14f,
    )
    priceBtn.setOnClickListener { requestRemoveAdsPurchase() }
    card.addView(priceBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52f)))
    removeAdsPriceBtn = priceBtn

    val restoreBtn = pillButton(
        text = getString(R.string.remove_ads_restore),
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        strokeColor = col(R.color.card_stroke),
        tag = "remove_ads_restore_btn",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 14.5f,
        hPadDp = 14f,
    )
    restoreBtn.setOnClickListener { requestRemoveAdsRestore() }
    card.addView(restoreBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52f)).apply { topMargin = dp(8f) })
    removeAdsRestoreBtn = restoreBtn

    val note = hintText(getString(R.string.remove_ads_play_note), "remove_ads_play_note").apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, dp(10f), 0, 0)
    }
    card.addView(note, matchWrap())
    removeAdsPlayNote = note

    val status = styledText("", 12.5f, col(R.color.indigo), bold = true).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, dp(8f), 0, 0)
        visibility = View.GONE
        tag = "remove_ads_status"
    }
    card.addView(status, matchWrap())
    removeAdsStatus = status

    renderRemoveAdsCard()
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
    row.addView(styledText(getString(R.string.reset_stats_title), 14.5f, col(R.color.red_now), bold = true))
    row.addView(
        styledText(getString(R.string.reset_stats_sub), 11.5f, col(R.color.text_muted)).apply {
            setPadding(0, dp(3f), 0, 0)
        }
    )
    card.addView(row, matchWrap())
    return card
}
