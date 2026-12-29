package com.jootaanim.sudoku

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime

/**
 * Robolectric API 35 · 360×640dp(xxhdpi = 1080×1920) 환경에서 핵심 화면 4장을 실제로 렌더해 PNG 로 저장한다.
 * 저장 위치: downloads/sudoku-store-v1.0.0/screenshots/
 * 그리고 v1.0.1 인앱 결제 스크린샷 2장은 downloads/sudoku-store-v1.0.1/ 에 저장한다:
 *  remove_ads.png (구매 전 — 광고 제거 · ₩2,900 + 구매 복원) · ad_removed.png (구매 완료 — 광고 제거 완료 ✓ 배지)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val now = LocalDateTime.of(2026, 12, 29, 9, 30)

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/sudoku-store-v1.0.0/screenshots")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    private val outDirV101: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/sudoku-store-v1.0.1")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots-v1.0.1"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots-v1.0.1").apply { mkdirs() }
        }

    @Before
    fun setUp() {
        AppClock.overrideNow = now
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        SudokuStore(ctx).saveSettings(GameSettings())
    }

    @After
    fun tearDown() {
        AppClock.reset()
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launch(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle()
    }

    private fun captureBitmap(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(242, 244, 246))
        decor.draw(canvas)
        return bmp
    }

    private fun save(bmp: Bitmap, name: String): File = saveIn(outDir, bmp, name)

    private fun saveIn(dir: File, bmp: Bitmap, name: String): File {
        val file = File(dir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    private fun clickTag(act: MainActivity, tag: String) {
        val v = findTag(act.window.decorView, tag) ?: error("view not found: $tag")
        v.performClick()
        idle()
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is android.view.ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    @Test
    fun renderCoreScreens() {
        val act = launch()
        idle()

        // ── 01 플레이(라이트): 선택 칸·같은 숫자·같은 행/열/박스 하이라이트, 사용자 입력 숫자(파랑) ──
        act.launchNewGame(TestPuzzles.classic(Difficulty.MEDIUM))
        idle()
        val st1 = act.game!!
        for (i in listOf(11, 18, 28, 37, 46, 63, 64, 75)) st1.values[i] = st1.solution[i]
        st1.values[40] = 5 // 선택할 칸 — 정답 5 (사용자 입력)
        st1.selected = 40
        st1.elapsedSec = 154 // 02:34
        st1.mistakes = 0
        act.refreshGameUi()
        idle()
        save(captureBitmap(act), "01_play_light.png")

        // ── 02 메모(연필) 모드: 메모가 켜진 상태, 여러 칸에 작은 후보 숫자 ──
        act.goToDifficultySelect()
        idle()
        act.launchNewGame(TestPuzzles.classic(Difficulty.MEDIUM))
        idle()
        val st2 = act.game!!
        for (i in listOf(11, 28, 46, 63)) st2.values[i] = st2.solution[i]
        st2.notes[2] = bits(3, 4, 6)
        st2.notes[6] = bits(2, 6, 8)
        st2.notes[5] = bits(2, 4, 8)
        st2.notes[10] = bits(2, 7)
        st2.notes[16] = bits(3, 4)
        st2.notes[21] = bits(3, 4, 7)
        st2.notes[24] = bits(5, 7)
        st2.notes[30] = bits(7, 9)
        st2.notes[38] = bits(6, 9)
        st2.notes[40] = bits(5, 7)
        st2.notes[57] = bits(3, 5, 7)
        st2.selected = 40
        st2.elapsedSec = 251 // 04:11
        GameLogic.toggleNoteMode(st2)
        act.refreshGameUi()
        idle()
        save(captureBitmap(act), "02_play_notes.png")

        // ── 03 기록 탭: 난이도별 클리어·최고 기록·평균·연승 + 최근 기록 ──
        val stats = act.stats
        stats[Difficulty.EASY].apply { clears = 12; bestSec = 142; totalSec = 2400; streak = 3; bestStreak = 5 }
        stats[Difficulty.MEDIUM].apply { clears = 7; bestSec = 328; totalSec = 3100; streak = 2; bestStreak = 4 }
        stats[Difficulty.HARD].apply { clears = 3; bestSec = 611; totalSec = 2400; streak = 1; bestStreak = 2 }
        stats[Difficulty.EXPERT].apply { clears = 1; bestSec = 1205; totalSec = 1205; streak = 0; bestStreak = 1 }
        stats.recent.add(RecentGame(Difficulty.MEDIUM, 328, 1_766_980_200_000L, 0, 0))
        stats.recent.add(RecentGame(Difficulty.EASY, 142, 1_766_976_000_000L, 1, 0))
        stats.recent.add(RecentGame(Difficulty.HARD, 611, 1_766_971_800_000L, 2, 1))
        stats.recent.add(RecentGame(Difficulty.EXPERT, 1205, 1_766_968_200_000L, 1, 2))
        SudokuStore(act).saveStats(stats)
        clickTag(act, "tab_stats")
        save(captureBitmap(act), "03_stats.png")

        // ── 04 설정 탭: 테마·게임 옵션·언어 ──
        clickTag(act, "tab_settings")
        save(captureBitmap(act), "04_settings.png")
    }

    /** v1.0.1 인앱 결제 스크린샷 2장 — 구매 전 '광고 제거' 카드와 구매 완료 '광고 제거 완료 ✓' 배지. */
    @Test
    fun renderRemoveAdsScreens() {
        ctx.getSharedPreferences(SudokuStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val act = launch()
        clickTag(act, "tab_settings")
        layoutFull(act)
        // Play 연결 + 실시간 가격(₩2,900) 상태
        act.billing.simulateConnectedForTest("₩2,900")
        idle()
        saveIn(outDirV101, captureBitmap(act), "remove_ads.png")

        // 구매 완료 — '광고 제거 완료 ✓' 배지 + 가격 버튼 숨김
        val json = "{\"orderId\":\"GPA.0000-0000-0000-00000\",\"packageName\":\"com.jootaanim.sudoku\"," +
            "\"productId\":\"remove_ads\",\"purchaseTime\":1767000000000,\"purchaseState\":0," +
            "\"purchaseToken\":\"tok-screenshot\",\"acknowledged\":false,\"quantity\":1}"
        val purchase = Purchase(json, "test-signature")
        val result = BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()
        act.billing.simulatePurchasesUpdatedForTest(result, listOf(purchase))
        idle()
        saveIn(outDirV101, captureBitmap(act), "ad_removed.png")
        act.finish()
    }

    private fun bits(vararg digits: Int): Int {
        var m = 0
        for (d in digits) m = m or (1 shl d)
        return m
    }
}
