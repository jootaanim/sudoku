package com.jootaanim.sudoku

import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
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
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.util.Locale

/**
 * v1.0.2 (가이드 15번 · 16번) 검증.
 * - 15번: 모든 화면 헤더에는 제목만 두고 ⓘ(i)·문의 버튼이 없다. 문의하기는 설정 탭의 '문의하기 · 앱 정보' 행에서만 연다.
 * - 16번: 설정 탭의 불필요한 회색 부제(설정 헤더 부제 · 기록 초기화 부제)를 표시하지 않고,
 *   게임 옵션 4종 설명 · 이메일 · 앱 버전 아래 안내 2문단은 그대로 둔다.
 * - 10개 언어 모두 동일, 버전 v1.0.2(versionCode 3)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class Rule15And16Test {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

    // 화면에서 제거한 부제(리소스 키는 10개 언어 키 일치를 위해 유지)
    private val removedFromUi = listOf(
        R.string.settings_subtitle,
        R.string.reset_stats_sub,
    )
    // 화면에 남긴 설명 문구
    private val keptInUi = listOf(
        R.string.setting_show_mistakes_sub,
        R.string.setting_mistake_limit_sub,
        R.string.setting_highlight_same_sub,
        R.string.setting_vibration_sub,
        R.string.contact_inline_format,
        R.string.local_only_notice,
        R.string.admob_notice,
    )

    @Before
    fun setUp() {
        reset()
    }

    @After
    fun tearDown() {
        reset()
    }

    private fun reset() {
        try {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        } catch (_: Throwable) {
        }
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    // ───────────── 도우미 ─────────────

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE)
        if (tag.isEmpty()) prefs.edit().remove(SudokuStore.KEY_LANGUAGE).commit()
        else prefs.edit().putString(SudokuStore.KEY_LANGUAGE, tag).commit()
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

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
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
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
        idle()
    }

    // ───────────── 가이드 15번: 헤더 ⓘ·문의 버튼 없음 ─────────────

    @Test
    fun everyTabHeader_hasTitleOnly_andNoInfoOrContactButton() {
        val act = launchWith("ko")

        // 난이도 선택 화면(게임 탭)
        assertHeaderTitleOnly(act, "game_title", "초간단 스도쿠")

        // 게임 화면(진행 중)
        act.launchNewGame(TestPuzzles.classic(Difficulty.MEDIUM))
        idle()
        assertHeaderTitleOnly(act, "game_title", "초간단 스도쿠")

        // 기록 탭
        clickTag(act, "tab_stats")
        assertHeaderTitleOnly(act, "stats_title", "기록")

        // 설정 탭
        clickTag(act, "tab_settings")
        assertHeaderTitleOnly(act, "settings_title", "설정")

        // 어느 화면에도 헤더 ⓘ 버튼·문의 버튼이 없다
        assertNull(findTag(act.window.decorView, "btn_contact"))
        assertFalse(allTexts(act).contains("ⓘ"))
    }

    private fun assertHeaderTitleOnly(act: MainActivity, titleTag: String, expectedTitle: String) {
        val header = requireTag(act, "header_row") as ViewGroup
        assertEquals("헤더 자식은 제목 하나여야 한다(버튼 없음)", 1, header.childCount)
        val child = header.getChildAt(0)
        assertEquals("제목 태그", titleTag, child.tag)
        assertEquals("제목 텍스트", expectedTitle, (child as TextView).text.toString())
        assertFalse("헤더 자식은 클릭 버튼이 아니다", child.isClickable)
        val texts = ArrayList<String>()
        collectTexts(header, texts)
        assertEquals(listOf(expectedTitle), texts)
        assertTrue("헤더에 ⓘ 없음", texts.none { it.contains("ⓘ") || it == "i" })
        assertTrue("헤더에 문의 없음", texts.none { it.contains("문의") })
    }

    // ───────────── 가이드 16번: 설정 탭 부제 정리 ─────────────

    @Test
    fun settingsTab_hidesRedundantSubtitles_andKeepsEssentialDescriptions() {
        val act = launchWith("ko")
        clickTag(act, "tab_settings")
        val texts = allTexts(act)

        // 화면에서 뺀 부제 2개 — 리소스에는 남아 있지만 화면에는 보이지 않는다.
        for (id in removedFromUi) {
            val name = act.resources.getResourceEntryName(id)
            val s = act.getString(id)
            assertTrue("리소스 유지: $name", s.isNotBlank())
            assertFalse("설정 탭에 제거된 부제가 보이면 안 된다($name): $s", texts.contains(s))
        }

        // 남긴 설명 — 게임 옵션 4종 · 이메일 · 앱 버전 아래 안내 2문단
        for (id in keptInUi) {
            val s = act.getString(id)
            assertTrue("유지 설명(${act.resources.getResourceEntryName(id)}): $s", texts.contains(s))
        }
        assertTrue(texts.contains("운영자 psdus · psdus0331@gmail.com"))

        // 항목 제목·버전은 그대로 보인다.
        for (label in listOf(
            "앱 공유하기", "개발자의 다른 앱 보기", "화면", "테마", "게임", "실수 표시",
            "실수 3회 제한", "같은 숫자 강조", "진동", "언어", "문의하기 · 앱 정보",
            "문의 페이지", "개인정보처리방침", "앱 버전", "v1.0.2", "기록 초기화",
        )) {
            assertTrue("텍스트 $label", texts.contains(label))
        }
        // 인앱 결제(광고 제거) 카드는 없다
        assertNull(findTag(act.window.decorView, "remove_ads_card"))
        assertTrue("광고 제거 문구 없음", texts.none { it.contains("광고 제거") })
    }

    @Test
    fun settingsTab_spacingStaysCrisp_afterSubtitleRemoval() {
        val act = launchWith("ko")
        clickTag(act, "tab_settings")
        layoutAt(act)
        val screen = requireTag(act, "settings_screen")
        val header = requireTag(act, "header_row")
        val shareCard = requireTag(act, "settings_share_card")
        val headerRect = boundsIn(screen, header)
        val shareRect = boundsIn(screen, shareCard)
        // 상단 부제가 빠진 자리만큼 공유 카드가 헤더 바로 아래에 자연스럽게 붙는다.
        val gap = shareRect.top - headerRect.bottom
        assertTrue("헤더 아래 공유 카드 간격: ${gap}px", gap in 0..act.dp(24f))
        // 부제 없는 공유 행 2개는 같은 높이의 한 줄 행이다.
        val shareRow = requireTag(act, "btn_share_app")
        val moreRow = requireTag(act, "btn_more_apps")
        assertEquals(shareRow.height, moreRow.height)
        assertTrue("부제 없는 행 높이: ${shareRow.height}px", shareRow.height <= act.dp(48f))
        // 기록 초기화 행도 제목 한 줄 높이다.
        val reset = requireTag(act, "btn_reset_stats")
        assertTrue("기록 초기화 행 높이: ${reset.height}px", reset.height <= act.dp(48f))
        // 공유 카드가 테마 카드보다 위에 있고 첫 화면 안에 들어온다
        val displayRect = boundsIn(screen, requireTag(act, "settings_display_card"))
        assertTrue(shareRect.top < displayRect.top)
        assertTrue(shareRect.bottom <= boundsIn(screen, screen).bottom)
    }

    @Test
    fun settingsTab_resetRecords_stillAsksForConfirmation() {
        val act = launchWith("ko")
        clickTag(act, "tab_settings")
        val texts = allTexts(act)
        assertFalse("기록 초기화 부제는 화면에 없다", texts.contains(act.getString(R.string.reset_stats_sub)))
        clickTag(act, "btn_reset_stats")
        val dialog = ShadowDialog.getLatestDialog()
        assertNotNull(dialog)
        val dialogTexts = ArrayList<String>()
        collectTexts(dialog.window!!.decorView, dialogTexts)
        assertTrue(dialogTexts.contains("기록 초기화"))
        assertTrue(dialogTexts.any { it.contains("이 기기의 모든 기록과 통계가 삭제돼요") })
        (dialog as AlertDialog).getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        idle()
    }

    // ───────────── 10개 언어 모두 같은 규칙 ─────────────

    @Test
    fun allTenLanguages_hideRedundantSubtitles_andKeepEssentialOnes() {
        for (tag in locales) {
            val c = localized(tag)
            val act = launchWith(tag)
            try {
                clickTag(act, "tab_settings")
                val texts = allTexts(act)
                assertTrue("$tag: 설정 제목", texts.contains(c.getString(R.string.tab_settings)))
                for (id in removedFromUi) {
                    val s = c.getString(id)
                    assertFalse("$tag: 제거 부제가 보이면 안 된다: $s", texts.contains(s))
                }
                for (id in keptInUi) {
                    val s = c.getString(id)
                    assertTrue("$tag: 유지 설명이 보여야 한다: $s", texts.contains(s))
                }
                for (id in listOf(
                    R.string.settings_share_title, R.string.settings_more_apps_title,
                    R.string.contact_open, R.string.contact_page, R.string.privacy_policy,
                    R.string.section_appearance, R.string.section_game, R.string.section_language,
                    R.string.section_info, R.string.section_data, R.string.app_version,
                    R.string.reset_stats_title,
                )) {
                    val s = c.getString(id)
                    assertTrue("$tag: 항목 제목 $s", texts.contains(s))
                }
                assertTrue("$tag: 버전", texts.contains("v1.0.2"))
            } finally {
                act.finish()
                idle()
            }
        }
    }

    // ───────────── 버전 · 유지 규칙 ─────────────

    @Test
    fun versionBumped_andStringsForRemovedSubtitlesStayInResources() {
        assertEquals("1.0.2", BuildConfig.VERSION_NAME)
        assertEquals(3, BuildConfig.VERSION_CODE)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("v1.0.2", ctx.getString(R.string.app_version_label))

        // 10개 언어 키 일치를 위해 제거한 부제의 문자열 리소스는 남겨 둔다.
        val names = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.name }
        for (key in listOf("settings_subtitle", "reset_stats_sub")) {
            assertTrue("리소스 키 유지: $key", names.contains(key))
        }
    }
}
