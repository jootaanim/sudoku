package com.jootaanim.sudoku

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDateTime

/** 실제 픽셀(네이티브 그래픽)로 스도쿠 보드 드로잉을 검증한다. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BoardRenderTest {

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

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    @Test
    fun boardView_drawsHighlightSelectionSameDigitsWrongCellAndNotes() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        shadowOf(Looper.getMainLooper()).idle()
        val act = controller.get()
        act.launchNewGame(TestPuzzles.classic(Difficulty.MEDIUM))
        shadowOf(Looper.getMainLooper()).idle()
        val st = act.game!!
        assertNotNull(st)
        st.values[40] = 5 // r5c5 사용자 입력 5 (정답)
        st.values[2] = 1  // r1c3 틀린 숫자
        st.notes[3] = (1 shl 1) or (1 shl 2) or (1 shl 3) or (1 shl 4) or (1 shl 5)
        st.selected = 40
        act.refreshGameUi()
        shadowOf(Looper.getMainLooper()).idle()

        val board = findTag(act.window.decorView, "sudoku_board") as SudokuBoardView
        board.measure(
            View.MeasureSpec.makeMeasureSpec(900, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )
        assertEquals(900, board.measuredWidth)
        assertEquals(900, board.measuredHeight)
        board.layout(0, 0, 900, 900)
        val bmp = Bitmap.createBitmap(900, 900, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        board.draw(canvas)

        // 선택 칸(r4c4) → cell_selected
        assertEquals(act.col(R.color.cell_selected), bmp.getPixel(4 * 100 + 15, 4 * 100 + 15))
        // 같은 행(r4c5) → cell_peer
        assertEquals(act.col(R.color.cell_peer), bmp.getPixel(5 * 100 + 15, 4 * 100 + 15))
        // 같은 숫자 5(r0c0, 주어진 5) → cell_same
        assertEquals(act.col(R.color.cell_same), bmp.getPixel(0 * 100 + 15, 0 * 100 + 15))
        // 틀린 숫자(r0c2) → cell_wrong
        assertEquals(act.col(R.color.cell_wrong), bmp.getPixel(2 * 100 + 15, 0 * 100 + 15))
        // 메모가 있는 칸(r0c3)은 작은 숫자가 그려져 바탕색이 아닌 픽셀이 있다
        var notePixels = 0
        for (y in 3 * 100 until 4 * 100) for (x in 3 * 100 until 4 * 100) {
            if (bmp.getPixel(x, y) != act.col(R.color.board_bg)) notePixels++
        }
        assertTrue("메모 글자 픽셀 > 20 (=$notePixels)", notePixels > 20)
        // 3×3 굵은 경계(x=300 부근)는 어둡고, 얇은 선(x=100)은 옅다
        var boldDark = 255
        for (x in 296..304) boldDark = minOf(boldDark, Color.red(bmp.getPixel(x, 50)))
        assertTrue("굵은 경계 어두움 ($boldDark)", boldDark < 120)
        var thinMin = 255
        for (x in 99..101) thinMin = minOf(thinMin, Color.red(bmp.getPixel(x, 50)))
        assertTrue("얇은 선은 굵은 선보다 밝다 ($thinMin)", thinMin > 160)

        // 틀린 숫자 칸 안의 글자는 빨강 계열 픽셀이 그려진다
        var redPixels = 0
        for (y in 10 until 90) for (x in 210 until 290) {
            val p = bmp.getPixel(x, y)
            if (Color.red(p) > 200 && Color.green(p) < 130 && Color.blue(p) < 130) redPixels++
        }
        assertTrue("틀린 숫자 빨간 글씨 픽셀 > 10 (=$redPixels)", redPixels > 10)

        // 사용자 입력 정답 숫자(파랑 계열) — r5c5(40) 칸
        var bluePixels = 0
        for (y in 420 until 480) for (x in 420 until 480) {
            val p = bmp.getPixel(x, y)
            if (Color.blue(p) > 180 && Color.red(p) < 140) bluePixels++
        }
        assertTrue("사용자 숫자 파란 글씨 픽셀 > 10 (=$bluePixels)", bluePixels > 10)
    }
}
