package com.jootaanim.sudoku

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.time.LocalDateTime
import java.util.Locale

/**
 * 10개 언어 리소스 · 금지 브랜드명 0건 · locales_config 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

    // 금지 낱말 — 코드에 그대로 남지 않게 조합해서 만든다
    private val forbidden = listOf("\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle")

    private fun containsForbidden(text: String): Boolean =
        forbidden.any { if (it[0].code < 128) text.contains(it, ignoreCase = true) else text.contains(it) }

    @Before
    fun setUp() {
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 9, 30)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory } ?: error("res dir not found")
    }

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    // ───────────── 금지 브랜드명 0건 ─────────────

    @Test
    fun noForbiddenBranding_inAnyLocaleStringResource() {
        val stringFields = R.string::class.java.declaredFields.map { it.getInt(null) as Int }
        assertTrue("문자열 리소스가 충분히 많다 (${stringFields.size})", stringFields.size > 100)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in stringFields) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsForbidden(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("브랜드명 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noForbiddenBranding_inResXmlSourcesDocsReadmeAndStoreTexts() {
        val hits = ArrayList<String>()
        resDir().walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsForbidden(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        File("src").walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            if (containsForbidden(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val extras = listOf(
            File("../docs/index.html"),
            File("../docs/contact.html"),
            File("../docs/privacy-policy.html"),
            File("../README.md"),
            File("/workspace/downloads/sudoku-store-v1.0.0/playstore_listings_10lang.json"),
            File("/workspace/downloads/sudoku-store-v1.0.0/playstore_listings_10lang.md"),
        )
        for (f in extras) {
            if (f.isFile) {
                if (containsForbidden(f.readText(Charsets.UTF_8))) hits.add(f.path)
            }
        }
        assertTrue("브랜드명 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 ─────────────

    @Test
    fun allTenLocales_haveExactAppNamesAndTranslatedCoreStrings() {
        val expectedNames = mapOf(
            "ko" to "초간단 스도쿠",
            "en" to "Simple Sudoku",
            "ja" to "シンプル数独",
            "zh-TW" to "簡易數獨",
            "es" to "Sudoku Simple",
            "pt-BR" to "Sudoku Simples",
            "de" to "Einfaches Sudoku",
            "fr" to "Sudoku Simple",
            "id" to "Sudoku Sederhana",
            "vi" to "Sudoku Đơn Giản",
        )
        val ko = localized("ko")
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in listOf(
                R.string.tab_game, R.string.tab_stats, R.string.tab_settings,
                R.string.difficulty_easy, R.string.difficulty_medium, R.string.difficulty_hard, R.string.difficulty_expert,
                R.string.select_difficulty_title, R.string.select_difficulty_sub,
                R.string.btn_undo, R.string.btn_erase, R.string.btn_notes, R.string.btn_hint,
                R.string.btn_pause, R.string.btn_new_game, R.string.btn_resume_play,
                R.string.win_title, R.string.game_over_title, R.string.contact_title,
                R.string.privacy_policy, R.string.local_only_notice, R.string.admob_notice,
                R.string.section_game, R.string.section_appearance, R.string.section_language,
                R.string.remove_ads_title, R.string.remove_ads_sub, R.string.remove_ads_button,
                R.string.remove_ads_done_badge, R.string.remove_ads_done_sub, R.string.remove_ads_restore,
                R.string.remove_ads_play_note, R.string.remove_ads_status_connecting,
                R.string.remove_ads_status_connected, R.string.remove_ads_status_unavailable,
                R.string.remove_ads_status_product_unavailable, R.string.remove_ads_status_purchasing,
                R.string.remove_ads_status_pending, R.string.remove_ads_status_purchased,
                R.string.remove_ads_status_restored, R.string.remove_ads_status_restore_empty,
                R.string.remove_ads_status_canceled, R.string.remove_ads_status_failed,
                R.string.remove_ads_status_already_owned,
            )) {
                assertTrue("non-blank $tag $id", c.getString(id).isNotBlank())
            }
            // 번역되면 안 되는 값은 10개 언어 모두 같다
            assertEquals("v1.0.1", c.getString(R.string.app_version_label))
            assertEquals("psdus0331@gmail.com", c.getString(R.string.contact_email_value))
            assertEquals("https://jootaanim.github.io/sudoku/privacy-policy.html", c.getString(R.string.privacy_policy_url))
            assertEquals("https://jootaanim.github.io/sudoku/contact.html", c.getString(R.string.contact_url))
            if (tag != "ko") {
                assertFalse("app_name differs from ko $tag", c.getString(R.string.app_name) == ko.getString(R.string.app_name))
            }
            if (tag != "en") {
                assertFalse("tab_settings translated $tag", c.getString(R.string.tab_settings) == "Settings")
                assertFalse("difficulty_medium translated $tag", c.getString(R.string.difficulty_medium) == "Medium")
            }
            // 접근성 셀 설명 형식
            assertTrue(c.getString(R.string.cell_desc, 1, 2).contains("1"))
            assertTrue(c.getString(R.string.cell_desc, 1, 2).contains("2"))
        }
        assertEquals("1행 2열", ko.getString(R.string.cell_desc, 1, 2))
        assertEquals("Row 1, column 2", localized("en").getString(R.string.cell_desc, 1, 2))
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        val untranslated = setOf("privacy_policy_url", "contact_url", "admob_banner_unit_id", "app_version_label")
        val defaultKeys = stringKeys(File(res, "values/strings.xml")) - untranslated
        assertTrue("default keys > 90", defaultKeys.size > 90)
        assertTrue(defaultKeys.containsAll(listOf(
            "app_name", "tab_game", "tab_stats", "tab_settings", "difficulty_easy", "difficulty_expert",
            "btn_notes", "btn_hint", "win_title", "game_over_title", "recent_title", "contact_title",
        )))
        val dirs = listOf(
            "values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )
        for (d in dirs) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            assertEquals("$d has same keys", defaultKeys, stringKeys(f))
        }
        // 기본 리소스에는 번역 안 하는 값 4개가 정확히 있다
        val allDefault = stringKeys(File(res, "values/strings.xml"))
        assertTrue(allDefault.containsAll(untranslated))
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parser = ctx.resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        assertTrue(tags.containsAll(locales))
    }

    // ───────────── 기기·앱 언어별 화면 ─────────────

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        if (tag.isEmpty()) {
            ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().remove(SudokuStore.KEY_LANGUAGE).commit()
        } else {
            ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().putString(SudokuStore.KEY_LANGUAGE, tag).commit()
        }
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_japanese_showsJapaneseUi() {
        val act = launchWith("ja")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("シンプル数独"))
        assertTrue(texts.contains("ゲーム"))
        assertTrue(texts.contains("記録"))
        assertTrue(texts.contains("設定"))
        assertTrue(texts.contains("難易度を選んでください"))
        assertEquals("やさしい", (findTag(act.window.decorView, "diff_name_easy") as TextView).text.toString())
        // 일본어 로케일 날짜 표기 확인용으로 기록 탭도 열어 본다
        (findTag(act.window.decorView, "tab_stats") as TextView).performClick()
        idle()
        val texts2 = ArrayList<String>()
        collectTexts(act.window.decorView, texts2)
        assertTrue(texts2.contains("最近の記録"))
        assertTrue(texts2.contains("まだ記録がありません。最初のパズルを解いてみましょう！"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_vietnameseAndTraditionalChinese() {
        val vi = launchWith("vi")
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("Sudoku Đơn Giản"))
        assertTrue(viTexts.contains("Trò chơi"))
        assertTrue(viTexts.contains("Chọn độ khó"))

        val zh = launchWith("zh-TW")
        val zhTexts = ArrayList<String>()
        collectTexts(zh.window.decorView, zhTexts)
        assertTrue(zhTexts.contains("簡易數獨"))
        assertTrue(zhTexts.contains("遊戲"))
        assertTrue(zhTexts.contains("請選擇難度"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS")
    fun deviceEnglish_showsEnglishByDefault() {
        val act = launchWith("")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple Sudoku"))
        assertTrue(texts.contains("Game"))
        assertTrue(texts.contains("Stats"))
        assertTrue(texts.contains("Settings"))
        assertTrue(texts.contains("Pick a difficulty"))
        assertTrue(texts.contains("Easy"))
        assertTrue(texts.contains("Solved 0 · Best streak 0"))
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
}
