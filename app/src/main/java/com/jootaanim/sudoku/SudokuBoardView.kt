package com.jootaanim.sudoku

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 9×9 스도쿠 보드.
 *
 * - 3×3 굵은 경계, 선택 칸·같은 행/열/박스·같은 숫자 하이라이트
 * - 틀린 숫자(실수 표시) 빨간 표시
 * - 메모(연필) 모드의 3×3 작은 숫자
 */
class SudokuBoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var state: GameState? = null
        set(value) {
            field = value
            invalidate()
        }

    var settings: GameSettings? = null
        set(value) {
            field = value
            invalidate()
        }

    var onCellTap: ((Int) -> Unit)? = null

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val digitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    init {
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val hMode = MeasureSpec.getMode(heightMeasureSpec)
        val size = if (hMode == MeasureSpec.UNSPECIFIED) w else minOf(w, MeasureSpec.getSize(heightMeasureSpec))
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        if (size <= 0f) return
        val cell = size / 9f
        val originX = (width - size) / 2f
        val originY = (height - size) / 2f

        // 보드 바탕
        fillPaint.color = context.col(R.color.board_bg)
        canvas.drawRect(originX, originY, originX + size, originY + size, fillPaint)

        val st = state ?: return
        val showMistakes = settings?.showMistakes ?: true
        val highlightSame = settings?.highlightSame ?: true
        val sel = st.selected.takeIf { it in 0 until SudokuEngine.CELLS } ?: -1
        val selRow = if (sel >= 0) sel / 9 else -1
        val selCol = if (sel >= 0) sel % 9 else -1
        val selBox = if (sel >= 0) SudokuEngine.boxOf(sel) else -1
        val selVal = if (sel >= 0) st.values[sel] else 0
        val conflicts = SudokuEngine.findConflicts(st.values)

        // 1) 칸 배경(선택·같은 행/열/박스·같은 숫자·틀린 숫자)
        for (i in 0 until SudokuEngine.CELLS) {
            val r = i / 9
            val c = i % 9
            var color = 0
            if (sel >= 0) {
                if (i == sel) {
                    color = context.col(R.color.cell_selected)
                } else if (r == selRow || c == selCol || SudokuEngine.boxOf(i) == selBox) {
                    color = context.col(R.color.cell_peer)
                }
                if (highlightSame && i != sel && selVal in 1..9 && st.values[i] == selVal) {
                    color = context.col(R.color.cell_same)
                }
            }
            val v = st.values[i]
            val wrong = v != 0 && (v != st.solution[i] || conflicts[i])
            if (wrong && showMistakes) color = context.col(R.color.cell_wrong)
            if (color != 0) {
                fillPaint.color = color
                canvas.drawRect(
                    originX + c * cell,
                    originY + r * cell,
                    originX + (c + 1) * cell,
                    originY + (r + 1) * cell,
                    fillPaint,
                )
            }
        }

        // 2) 격자선 — 얇은 선 + 3×3 굵은 경계
        val thinW = context.dp(1f).toFloat()
        val thickW = context.dp(2.4f).toFloat()
        for (k in 0..9) {
            val bold = k % 3 == 0
            linePaint.strokeWidth = if (bold) thickW else thinW
            linePaint.color = context.col(if (bold) R.color.grid_line_bold else R.color.grid_line)
            val vPos = when {
                k == 0 -> originY + thickW / 2f
                k == 9 -> originY + size - thickW / 2f
                else -> originY + k * cell
            }
            val hPos = when {
                k == 0 -> originX + thickW / 2f
                k == 9 -> originX + size - thickW / 2f
                else -> originX + k * cell
            }
            if (bold) {
                canvas.drawLine(hPos, originY + thickW / 2f, hPos, originY + size - thickW / 2f, linePaint)
                canvas.drawLine(originX + thickW / 2f, vPos, originX + size - thickW / 2f, vPos, linePaint)
            } else {
                canvas.drawLine(hPos, originY, hPos, originY + size, linePaint)
                canvas.drawLine(originX, vPos, originX + size, vPos, linePaint)
            }
        }

        // 3) 숫자·메모
        digitPaint.textSize = cell * 0.56f
        val dfm = digitPaint.fontMetrics
        val digitOffset = -(dfm.ascent + dfm.descent) / 2f
        notePaint.textSize = cell * 0.235f
        val nfm = notePaint.fontMetrics
        val noteOffset = -(nfm.ascent + nfm.descent) / 2f
        val sub = cell / 3f

        for (i in 0 until SudokuEngine.CELLS) {
            val r = i / 9
            val c = i % 9
            val cellLeft = originX + c * cell
            val cellTop = originY + r * cell
            val v = st.values[i]
            if (v != 0) {
                val given = st.isGiven(i)
                val wrong = v != st.solution[i]
                digitPaint.color = when {
                    wrong && showMistakes -> context.col(R.color.red_now)
                    given -> context.col(R.color.given_text)
                    else -> context.col(R.color.user_text)
                }
                digitPaint.typeface = if (given) context.boldTypeface() else context.mediumTypeface()
                canvas.drawText(
                    v.toString(),
                    cellLeft + cell / 2f,
                    cellTop + cell / 2f + digitOffset,
                    digitPaint,
                )
            } else if (st.notes[i] != 0) {
                val mask = st.notes[i]
                val sameAsSel = highlightSame && selVal in 1..9 && (mask and (1 shl selVal)) != 0
                notePaint.color = if (sameAsSel) context.col(R.color.note_selected_text) else context.col(R.color.note_text)
                notePaint.typeface = context.mediumTypeface()
                for (d in 1..9) {
                    if ((mask and (1 shl d)) == 0) continue
                    val sr = (d - 1) / 3
                    val sc = (d - 1) % 3
                    canvas.drawText(
                        d.toString(),
                        cellLeft + (sc + 0.5f) * sub,
                        cellTop + (sr + 0.5f) * sub + noteOffset,
                        notePaint,
                    )
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val st = state ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (st.paused || st.limitReached) return false
                val size = minOf(width, height).toFloat()
                if (size <= 0f) return false
                val x = event.x
                val y = event.y
                if (x < 0f || y < 0f || x >= size || y >= size) return false
                val cell = size / 9f
                val c = (x / cell).toInt().coerceIn(0, 8)
                val r = (y / cell).toInt().coerceIn(0, 8)
                tapCell(r * 9 + c)
                return true
            }
            MotionEvent.ACTION_UP -> {
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    /** 칸을 누른 것과 같은 동작(테스트용). */
    internal fun tapCell(index: Int) {
        onCellTap?.invoke(index)
    }
}
