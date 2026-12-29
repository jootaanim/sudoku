package com.jootaanim.sudoku

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDateTime
import java.util.Locale
import java.util.zip.ZipFile

/**
 * v1.0.1 인앱 결제(Billing 8.3.0) — 광고 제거(remove_ads, ₩2,900) 검증.
 * - AdFreeStore 캐시(SharedPreferences) 왕복
 * - Play 미연결(Robolectric) 환경에서 크래시 0건 + 기본가 ₩2,900 + 구매 복원 버튼
 * - 구매 완료 시 즉시 배너 숨김·재로드 차단·`광고 제거 완료 ✓` 배지·재시작 후 유지
 * - 10개 언어 결제 문자열·금지 브랜드명 0건
 * - Billing 8.3.0 라이브러리·DEX("8.3.0" 확인 / "7.1.1" 0건) 확인
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class BillingTest {

    private val now = LocalDateTime.of(2026, 12, 29, 9, 30)
    private val billingStrings = listOf(
        R.string.remove_ads_title, R.string.remove_ads_sub, R.string.remove_ads_button,
        R.string.remove_ads_done_badge, R.string.remove_ads_done_sub, R.string.remove_ads_restore,
        R.string.remove_ads_play_note, R.string.remove_ads_status_connecting,
        R.string.remove_ads_status_connected, R.string.remove_ads_status_unavailable,
        R.string.remove_ads_status_product_unavailable, R.string.remove_ads_status_purchasing,
        R.string.remove_ads_status_pending, R.string.remove_ads_status_purchased,
        R.string.remove_ads_status_restored, R.string.remove_ads_status_restore_empty,
        R.string.remove_ads_status_canceled, R.string.remove_ads_status_failed,
        R.string.remove_ads_status_already_owned,
    )
    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle")

    @Before
    fun setUp() {
        AppClock.overrideNow = now
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun clearPrefs() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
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

    private fun ok(): BillingResult =
        BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()

    private fun code(c: Int): BillingResult =
        BillingResult.newBuilder().setResponseCode(c).build()

    // Billing 8.3.0 의 JSON 원시값: 0 → PURCHASED, 4 → PENDING (getPurchaseState 가 4만 PENDING 으로 매핑)
    private fun purchase(token: String, state: Int = 0, acknowledged: Boolean = false): Purchase =
        Purchase(
            """{"orderId":"GPA.1234-5678-1234-56789","packageName":"com.jootaanim.sudoku",""" +
                """"productId":"remove_ads","purchaseTime":1767000000000,"purchaseState":$state,""" +
                """"purchaseToken":"$token","acknowledged":$acknowledged}""",
            "sig"
        )

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun containsBanned(text: String): Boolean = banned.any { text.contains(it, ignoreCase = true) }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    // ───────────── AdFreeStore ─────────────

    @Test
    fun adFreeStore_roundTrip_productIdAndDefaultPrice() {
        assertEquals("remove_ads", AdFreeStore.PRODUCT_ID)
        assertEquals("₩2,900", AdFreeStore.DEFAULT_PRICE)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(AdFreeStore.isAdFree(ctx))
        AdFreeStore.setAdFree(ctx, true, "tok-1")
        idle()
        assertTrue(AdFreeStore.isAdFree(ctx))
        assertEquals("tok-1", AdFreeStore.purchaseToken(ctx))
        AdFreeStore.setAdFree(ctx, false)
        idle()
        assertFalse(AdFreeStore.isAdFree(ctx))
        assertEquals(null, AdFreeStore.purchaseToken(ctx))
    }

    // ───────────── 설정 화면 '광고 제거' 카드 (Play 미연결 fallback) ─────────────

    @Test
    fun settings_removeAdsCard_showsDefaultPriceRestoreAndFallback_noCrash() {
        val act = launch()
        assertTrue("스토어 빌드는 결제 사용", act.resources.getBoolean(R.bool.billing_enabled))
        // 게임 탭이 기본 — 배너 없음(GONE) 상태
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)

        clickTag(act, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "remove_ads_card"))
        assertTrue(allTexts(act).contains("광고 제거"))
        assertEquals("광고 제거 · ₩2,900", textOf(act, "remove_ads_price_btn"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals("구매 복원", textOf(act, "remove_ads_restore_btn"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_restore_btn").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
        assertTrue(textOf(act, "remove_ads_sub").contains("영구히"))
        assertTrue(textOf(act, "remove_ads_play_note").contains("Google Play"))
        // Play 스토어가 없는 Robolectric 에서는 연결할 수 없다는 안내만 남는다(크래시 0건)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_status").visibility)
        assertEquals("Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.", textOf(act, "remove_ads_status"))
        assertFalse(act.billing.state.connected)
        assertFalse(act.billing.state.productReady)
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)

        // 버튼을 눌러도 예외 없이 안내 상태를 유지한다
        clickTag(act, "remove_ads_price_btn")
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)
        clickTag(act, "remove_ads_restore_btn")
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)
        assertFalse(AdFreeStore.isAdFree(act))
    }

    @Test
    fun formattedPriceFromPlay_isShownOnButton() {
        val act = launch()
        clickTag(act, "tab_settings")
        act.billing.simulateProductPriceForTest("$2.99")
        idle()
        assertEquals("광고 제거 · $2.99", textOf(act, "remove_ads_price_btn"))
        assertTrue(act.billing.state.productReady)
    }

    // ───────────── 구매 → 즉시 배너 숨김 · 배지 · 재시작 유지 ─────────────

    @Test
    fun purchase_hidesBannerImmediately_showsBadge_persistsAndSurvivesRelaunch() {
        val act = launch()
        clickTag(act, "tab_settings")
        // 배너가 떠 있던 상태를 흉내 낸다(테스트 환경에서는 AdMob SDK를 부르지 않음)
        val slot = requireTag(act, "banner_slot")
        val container = requireTag(act, "banner_ad_container") as FrameLayout
        container.addView(View(act))
        slot.visibility = View.VISIBLE

        act.billing.simulatePurchasesUpdatedForTest(ok(), listOf(purchase("tok-purchase-001")))
        idle()

        assertTrue(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PURCHASED, act.billing.state.status)
        assertTrue(AdFreeStore.isAdFree(act))
        assertEquals("tok-purchase-001", AdFreeStore.purchaseToken(act))
        assertEquals("광고 제거가 완료됐어요.", ShadowToast.getTextOfLatestToast())
        // 즉시 배너 슬롯 숨김 + 배너 뷰 제거(여백 복구)
        assertEquals(View.GONE, slot.visibility)
        assertEquals(0, container.childCount)
        // 설정 카드: 완료 배지 표시, 가격 버튼 숨김
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals("광고 제거 완료 ✓", textOf(act, "remove_ads_badge"))
        assertEquals(View.GONE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals("광고가 더 이상 표시되지 않아요.", textOf(act, "remove_ads_sub"))
        assertEquals("광고 제거가 완료됐어요.", textOf(act, "remove_ads_status"))
        assertTrue(allTexts(act).contains("광고 제거 완료 ✓"))
        // 구매 복원 버튼은 계속 보인다
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_restore_btn").visibility)

        // 앱을 껐다 켜도(재시작) 캐시로 광고 숨김 유지 — 배너 슬롯은 GONE
        act.finish()
        val again = launch()
        assertTrue(again.billing.state.adFree)
        assertEquals(View.GONE, requireTag(again, "banner_slot").visibility)
        clickTag(again, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(again, "remove_ads_badge").visibility)
        assertEquals(View.GONE, requireTag(again, "remove_ads_price_btn").visibility)
    }

    @Test
    fun cachedAdFree_removesBannerAtLaunch() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        AdFreeStore.setAdFree(ctx, true, "tok-cached")
        idle()
        val act = launch()
        assertTrue(act.adsRemoved)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        clickTag(act, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_price_btn").visibility)
    }

    @Test
    fun pendingPurchase_showsPendingMessage_andKeepsAds() {
        val act = launch()
        clickTag(act, "tab_settings")
        act.billing.simulatePurchasesUpdatedForTest(ok(), listOf(purchase("tok-pending", state = 4)))
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PENDING, act.billing.state.status)
        assertEquals("결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", textOf(act, "remove_ads_status"))
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertFalse(AdFreeStore.isAdFree(act))
    }

    @Test
    fun canceledPurchase_showsCanceledMessage() {
        val act = launch()
        clickTag(act, "tab_settings")
        act.billing.simulatePurchasesUpdatedForTest(
            code(BillingClient.BillingResponseCode.USER_CANCELED), emptyList()
        )
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.CANCELED, act.billing.state.status)
        assertEquals("결제가 취소됐어요.", textOf(act, "remove_ads_status"))
    }

    @Test
    fun restoreWithCachedPurchase_reportsRestored() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        AdFreeStore.setAdFree(ctx, true, "tok-restore")
        idle()
        val act = launch()
        clickTag(act, "tab_settings")
        clickTag(act, "remove_ads_restore_btn")
        assertEquals(BillingManager.Status.RESTORED, act.billing.state.status)
        assertTrue(act.billing.state.adFree)
        assertEquals("기존 구매를 복원했어요.", textOf(act, "remove_ads_status"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
    }

    @Test
    fun refundedPurchase_clearsCacheAndTurnsAdsBackOn() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        AdFreeStore.setAdFree(ctx, true, "tok-refund")
        idle()
        val act = launch()
        assertTrue(act.adsRemoved)
        // Play 구매 내역 조회 결과 구매가 사라진 것이 확인된다(환불·취소)
        act.billing.simulateQueryPurchasesForTest(BillingClient.BillingResponseCode.OK, emptyList(), manual = false)
        idle()
        assertFalse(act.billing.state.adFree)
        assertFalse(act.adsRemoved)
        assertFalse(AdFreeStore.isAdFree(act))
        clickTag(act, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
    }

    @Test
    fun restoreFromPlayQuery_restoresPurchaseAndHidesAds() {
        val act = launch()
        clickTag(act, "tab_settings")
        // 재설치·기기 변경 후: 캐시는 비어 있지만 Play에 구매가 남아 있다
        act.billing.simulateQueryPurchasesForTest(
            BillingClient.BillingResponseCode.OK,
            listOf(purchase("tok-restored-002", acknowledged = true)),
            manual = true,
        )
        idle()
        assertTrue(act.billing.state.adFree)
        assertEquals(BillingManager.Status.RESTORED, act.billing.state.status)
        assertTrue(AdFreeStore.isAdFree(act))
        assertEquals("tok-restored-002", AdFreeStore.purchaseToken(act))
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals("기존 구매를 복원했어요.", textOf(act, "remove_ads_status"))
    }

    @Test
    fun restoreQuery_empty_showsNoPurchaseMessage() {
        val act = launch()
        clickTag(act, "tab_settings")
        act.billing.simulateQueryPurchasesForTest(BillingClient.BillingResponseCode.OK, emptyList(), manual = true)
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.RESTORE_EMPTY, act.billing.state.status)
        assertEquals("복원할 구매 내역이 없어요.", textOf(act, "remove_ads_status"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
    }

    @Test
    fun pendingQuery_showsPendingMessage() {
        val act = launch()
        clickTag(act, "tab_settings")
        act.billing.simulateQueryPurchasesForTest(
            BillingClient.BillingResponseCode.OK,
            listOf(purchase("tok-pending-query", state = 4)),
            manual = false,
        )
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PENDING, act.billing.state.status)
        assertEquals("결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", textOf(act, "remove_ads_status"))
    }

    // ───────────── 10개 언어 결제 문자열 ─────────────

    @Test
    fun billingStrings_existInAllTenLocales_andAreTranslated() {
        val en = localized("en")
        for (tag in locales) {
            val c = localized(tag)
            for (id in billingStrings) {
                assertTrue("non-blank $tag ${c.resources.getResourceEntryName(id)}", c.getString(id).isNotBlank())
            }
            // 가격 자리표시자가 있는 버튼 문구
            assertTrue("button has price $tag", c.getString(R.string.remove_ads_button, "₩2,900").contains("₩2,900"))
            if (tag != "en") {
                for (id in listOf(
                    R.string.remove_ads_title, R.string.remove_ads_button,
                    R.string.remove_ads_done_badge, R.string.remove_ads_restore,
                )) {
                    assertTrue(
                        "translated $tag ${c.resources.getResourceEntryName(id)}",
                        c.getString(id) != en.getString(id),
                    )
                }
            }
        }
        // 한국어 대표 문구
        val ko = localized("ko")
        assertEquals("광고 제거", ko.getString(R.string.remove_ads_title))
        assertEquals("광고 제거 완료 ✓", ko.getString(R.string.remove_ads_done_badge))
        assertEquals("구매 복원", ko.getString(R.string.remove_ads_restore))
    }

    @Test
    fun billingStrings_sameKeysInAllTenLocaleFiles() {
        val root = projectRoot()
        val res = File(root, "app/src/main/res")
        fun keys(f: File): Set<String> = Regex("<string name=\"([^\"]+)\"").findAll(f.readText(Charsets.UTF_8))
            .map { it.groupValues[1] }.toSet()
        val baseKeys = keys(File(res, "values/strings.xml"))
        // 기본 파일에만 있는 non-translatable 키
        val untranslated = setOf("privacy_policy_url", "contact_url", "admob_banner_unit_id", "app_version_label")
        val translatable = baseKeys - untranslated
        val billingKeys = listOf(
            "remove_ads_title", "remove_ads_sub", "remove_ads_button", "remove_ads_done_badge",
            "remove_ads_done_sub", "remove_ads_restore", "remove_ads_play_note",
            "remove_ads_status_connecting", "remove_ads_status_connected",
            "remove_ads_status_unavailable", "remove_ads_status_product_unavailable",
            "remove_ads_status_purchasing", "remove_ads_status_pending",
            "remove_ads_status_purchased", "remove_ads_status_restored",
            "remove_ads_status_restore_empty", "remove_ads_status_canceled",
            "remove_ads_status_failed", "remove_ads_status_already_owned",
        )
        assertTrue("default has all billing keys", baseKeys.containsAll(billingKeys))
        for (d in listOf(
            "values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )) {
            val k = keys(File(res, "$d/strings.xml"))
            assertTrue("$d has billing keys", k.containsAll(billingKeys))
            assertEquals("$d same keys as default", translatable, k)
        }
    }

    // ───────────── Google Play Billing 8.3.0 확인 ─────────────

    @Test
    fun billingLibrary_is8_3_0_andExposes8xApi() {
        // 런타임에 실제로 로드된 Billing 라이브러리 버전
        assertEquals("8.3.0", com.android.billingclient.BuildConfig.VERSION_NAME)
        // 8.x에서 새로 생긴 QueryProductDetailsResult — 7.x에는 없는 클래스다.
        val queryResult = Class.forName("com.android.billingclient.api.QueryProductDetailsResult")
        assertNotNull(queryResult.getMethod("getProductDetailsList"))
        // 8.x 1회성 상품 오퍼 목록과 offerToken
        val details = Class.forName("com.android.billingclient.api.ProductDetails")
        assertNotNull(details.getMethod("getOneTimePurchaseOfferDetailsList"))
        val offer = Class.forName("com.android.billingclient.api.ProductDetails\$OneTimePurchaseOfferDetails")
        assertNotNull(offer.getMethod("getOfferToken"))
        assertNotNull(offer.getMethod("getFormattedPrice"))
        // 8.x 자동 재연결·1회성 상품 pending 구매 파라미터
        val builder = Class.forName("com.android.billingclient.api.BillingClient\$Builder")
        assertNotNull(builder.getMethod("enableAutoServiceReconnection"))
        assertNotNull(Class.forName("com.android.billingclient.api.PendingPurchasesParams"))
        // BillingManager가 8.x API를 실제로 쓰는지(소스 기준)
        val manager = File(projectRoot(), "app/src/main/java/com/jootaanim/sudoku/BillingManager.kt")
            .readText(Charsets.UTF_8)
        assertTrue(manager.contains("QueryProductDetailsResult"))
        assertTrue(manager.contains("oneTimePurchaseOfferDetailsList"))
        assertTrue(manager.contains("enableAutoServiceReconnection()"))
        assertTrue(manager.contains("setOfferToken("))
        // 의존성: billing-ktx:8.3.0, 7.1.1 없음
        val gradle = File(projectRoot(), "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue(gradle.contains("com.android.billingclient:billing-ktx:8.3.0"))
        assertFalse("7.1.1 제거됨", gradle.contains("billing-ktx:7.1.1"))
        // 버전: v1.0.1 (versionCode 2)
        assertEquals("1.0.1", BuildConfig.VERSION_NAME)
        assertEquals(2, BuildConfig.VERSION_CODE)
    }

    /** DEX 문자열 검사 — 빌드된 APK/AAB/DEX 가 있으면 그 안에 "8.3.0"이 있고 "7.1.1"이 0건인지 확인한다. */
    @Test
    fun dexContainsBilling8_3_0_andNo7_1_1() {
        val root = projectRoot()
        val dexBlobs = ArrayList<Pair<String, ByteArray>>()

        fun scanFile(f: File) {
            if (!f.isFile || f.length() < 1000) return
            val lower = f.name.lowercase()
            try {
                if (lower.endsWith(".apk") || lower.endsWith(".aab") || lower.endsWith(".zip")) {
                    ZipFile(f).use { zip ->
                        val entries = zip.entries()
                        while (entries.hasMoreElements()) {
                            val e = entries.nextElement()
                            if (e.name.endsWith(".dex")) {
                                zip.getInputStream(e).use { ins ->
                                    val out = ByteArrayOutputStream()
                                    ins.copyTo(out)
                                    dexBlobs.add("${f.name}/${e.name}" to out.toByteArray())
                                }
                            }
                        }
                    }
                } else if (lower.endsWith(".dex")) {
                    dexBlobs.add(f.name to f.readBytes())
                }
            } catch (_: Throwable) {
                // 깨진 중간 산출물은 건너뛴다
            }
        }

        fun walk(dir: File, depth: Int = 0) {
            if (!dir.isDirectory || depth > 6) return
            dir.listFiles()?.forEach { f ->
                if (f.isDirectory) {
                    val n = f.name
                    if (n == "intermediates" || n == "outputs" || n == "dex" || n == "tmp" ||
                        n.startsWith("dexBuilder") || n.startsWith("mergeExtDex") || n.startsWith("mergeLibDex") ||
                        n.startsWith("mergeProjectDex") || n == "runtime_library_classes_jar" || n == "apk" || n == "bundle"
                    ) walk(f, depth + 1)
                } else if (f.name.endsWith(".dex") || f.name.endsWith(".apk") || f.name.endsWith(".aab")) {
                    scanFile(f)
                }
            }
        }
        walk(File(root, "app/build"))
        val downloads = File("/workspace/downloads")
        if (downloads.isDirectory) {
            downloads.listFiles()
                ?.filter { it.name.startsWith("sudoku-v1.0.1") && (it.name.endsWith(".apk") || it.name.endsWith(".aab")) }
                ?.forEach { scanFile(it) }
        }

        if (dexBlobs.isEmpty()) {
            // 단위 테스트만 먼저 도는 CI(클린 체크아웃)에서는 아직 DEX가 없다 — 라이브러리 버전으로 대체 확인한다.
            assertEquals("8.3.0", com.android.billingclient.BuildConfig.VERSION_NAME)
            return
        }
        assertTrue("DEX 안에 Billing 8.3.0 문자열이 있다 (${dexBlobs.size} dex)", dexBlobs.any { (_, b) ->
            String(b, Charsets.ISO_8859_1).contains("8.3.0")
        })
        assertTrue("DEX 안에 billing@@8.3.0 마커가 있다", dexBlobs.any { (_, b) ->
            String(b, Charsets.ISO_8859_1).contains("billing@@8.3.0")
        })
        val hits711 = dexBlobs.filter { (_, b) ->
            val t = String(b, Charsets.ISO_8859_1)
            t.contains("7.1.1") || t.contains("billing@@7.1.1")
        }.map { it.first }
        assertTrue("DEX 안에 7.1.1 이 0건: $hits711", hits711.isEmpty())
    }

    // ───────────── 금지 브랜드명 0건 ─────────────

    @Test
    fun noBannedBranding_inAllLocaleStringsAndPublicFiles() {
        val ids = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.getInt(null) as Int }
        assertTrue(ids.size >= 100)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in ids) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        val root = projectRoot()
        val xmlFiles = File(root, "app/src/main/res").walkTopDown().filter { it.isFile && it.extension == "xml" }.toList()
        val javaFiles = File(root, "app/src/main/java").walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.toList()
        val publicFiles = listOf(
            File(root, "docs/index.html"), File(root, "docs/privacy-policy.html"),
            File(root, "docs/contact.html"), File(root, "README.md"),
        )
        for (f in xmlFiles + javaFiles + publicFiles) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }
}
