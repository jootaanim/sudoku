package com.jootaanim.sudoku

import java.util.Random

/**
 * 9×9 클래식 스도쿠 엔진.
 *
 * - [generate] 는 답이 정확히 하나(유일해)인 퍼즐만 만든다.
 * - [countSolutions] 는 비트마스크 + 최소 후보 수(MRV) 백트래킹으로 해를 센다.
 */
object SudokuEngine {

    const val CELLS = 81
    private const val FULL_MASK = 0x3FE // 1~9 비트(1 shl 1 .. 1 shl 9)

    /** 난이도별 목표 주어진 숫자 수(힌트 수)와 허용 범위. */
    val TARGET_CLUES = mapOf(
        Difficulty.EASY to 42,
        Difficulty.MEDIUM to 33,
        Difficulty.HARD to 28,
        Difficulty.EXPERT to 24,
    )
    val ACCEPT_CLUES = mapOf(
        Difficulty.EASY to (36..48),
        Difficulty.MEDIUM to (29..38),
        Difficulty.HARD to (25..32),
        Difficulty.EXPERT to (21..28),
    )

    private val peerTable: Array<IntArray> = Array(CELLS) { index ->
        val r = index / 9
        val c = index % 9
        val b = (index / 27) * 3 + (index % 9) / 3
        val list = ArrayList<Int>(20)
        for (i in 0 until CELLS) {
            if (i == index) continue
            val ir = i / 9
            val ic = i % 9
            val ib = (i / 27) * 3 + (i % 9) / 3
            if (ir == r || ic == c || ib == b) list.add(i)
        }
        list.toIntArray()
    }

    private val units: Array<IntArray> = Array(27) { u ->
        when {
            u < 9 -> IntArray(9) { u * 9 + it } // 행
            u < 18 -> IntArray(9) { (u - 9) + it * 9 } // 열
            else -> {
                val box = u - 18
                val br = (box / 3) * 3
                val bc = (box % 3) * 3
                IntArray(9) { br * 9 + bc + (it / 3) * 9 + (it % 3) }
            }
        }
    }

    fun rowOf(index: Int): Int = index / 9
    fun colOf(index: Int): Int = index % 9
    fun boxOf(index: Int): Int = (index / 27) * 3 + (index % 9) / 3

    fun peers(index: Int): IntArray = peerTable[index]

    /** 같은 행·열·3×3 박스에 중복이 있는 칸을 표시한다. */
    fun findConflicts(grid: IntArray): BooleanArray {
        val out = BooleanArray(CELLS)
        for (unit in units) {
            val counts = IntArray(10)
            for (i in unit) {
                val v = grid[i]
                if (v in 1..9) counts[v]++
            }
            for (i in unit) {
                val v = grid[i]
                if (v in 1..9 && counts[v] > 1) out[i] = true
            }
        }
        return out
    }

    /** 한 칸에 들어갈 수 있는 숫자 비트마스크(1~9). 이미 채워진 칸은 0. */
    fun candidatesMask(grid: IntArray, index: Int): Int {
        if (grid[index] != 0) return 0
        var used = 0
        for (p in peerTable[index]) used = used or (1 shl grid[p])
        return FULL_MASK and used.inv()
    }

    /** 규칙에 맞는 완성 격자(모든 칸 1~9)인지 검사한다. */
    fun isValidComplete(grid: IntArray): Boolean {
        if (grid.size != CELLS) return false
        for (i in 0 until CELLS) if (grid[i] !in 1..9) return false
        return findConflicts(grid).none { it }
    }

    /** 빈칸만 있는 규칙 위반이 없는 문제 상태인지 검사한다(0 허용, 중복 불가). */
    fun isValidPartial(grid: IntArray): Boolean {
        if (grid.size != CELLS) return false
        for (i in 0 until CELLS) if (grid[i] !in 0..9) return false
        return findConflicts(grid).none { it }
    }

    /** 해의 개수를 센다(최대 [limit] 까지만 세고 멈춤). 유일해 확인에는 limit = 2. */
    fun countSolutions(grid: IntArray, limit: Int = 2): Int {
        if (grid.size != CELLS) return 0
        val g = grid.copyOf()
        val rows = IntArray(9)
        val cols = IntArray(9)
        val boxes = IntArray(9)
        for (i in 0 until CELLS) {
            val v = g[i]
            if (v == 0) continue
            if (v !in 1..9) return 0
            val bit = 1 shl v
            val r = i / 9
            val c = i % 9
            val b = boxOf(i)
            if ((rows[r] or cols[c] or boxes[b]) and bit != 0) return 0
            rows[r] = rows[r] or bit
            cols[c] = cols[c] or bit
            boxes[b] = boxes[b] or bit
        }
        var count = 0

        fun rec() {
            if (count >= limit) return
            // 후보가 가장 적은 빈칸(MRV)을 고른다.
            var best = -1
            var bestMask = 0
            var bestCount = 10
            for (i in 0 until CELLS) {
                if (g[i] != 0) continue
                val r = i / 9
                val c = i % 9
                val b = boxOf(i)
                val mask = FULL_MASK and (rows[r] or cols[c] or boxes[b]).inv()
                val n = Integer.bitCount(mask)
                if (n == 0) return
                if (n < bestCount) {
                    bestCount = n
                    best = i
                    bestMask = mask
                    if (n == 1) break
                }
            }
            if (best < 0) {
                count++
                return
            }
            val r = best / 9
            val c = best % 9
            val b = boxOf(best)
            var m = bestMask
            while (m != 0 && count < limit) {
                val bit = m and -m
                m = m xor bit
                g[best] = Integer.numberOfTrailingZeros(bit)
                rows[r] = rows[r] or bit
                cols[c] = cols[c] or bit
                boxes[b] = boxes[b] or bit
                rec()
                g[best] = 0
                rows[r] = rows[r] xor bit
                cols[c] = cols[c] xor bit
                boxes[b] = boxes[b] xor bit
            }
        }
        rec()
        return count
    }

    /** 첫 번째 해를 돌려준다(없으면 null). */
    fun solve(grid: IntArray): IntArray? {
        if (grid.size != CELLS) return null
        val g = grid.copyOf()
        val rows = IntArray(9)
        val cols = IntArray(9)
        val boxes = IntArray(9)
        for (i in 0 until CELLS) {
            val v = g[i]
            if (v == 0) continue
            if (v !in 1..9) return null
            val bit = 1 shl v
            val r = i / 9
            val c = i % 9
            val b = boxOf(i)
            if ((rows[r] or cols[c] or boxes[b]) and bit != 0) return null
            rows[r] = rows[r] or bit
            cols[c] = cols[c] or bit
            boxes[b] = boxes[b] or bit
        }

        fun rec(): Boolean {
            var best = -1
            var bestMask = 0
            var bestCount = 10
            for (i in 0 until CELLS) {
                if (g[i] != 0) continue
                val r = i / 9
                val c = i % 9
                val b = boxOf(i)
                val mask = FULL_MASK and (rows[r] or cols[c] or boxes[b]).inv()
                val n = Integer.bitCount(mask)
                if (n == 0) return false
                if (n < bestCount) {
                    bestCount = n
                    best = i
                    bestMask = mask
                    if (n == 1) break
                }
            }
            if (best < 0) return true
            val r = best / 9
            val c = best % 9
            val b = boxOf(best)
            var m = bestMask
            while (m != 0) {
                val bit = m and -m
                m = m xor bit
                val v = Integer.numberOfTrailingZeros(bit)
                g[best] = v
                rows[r] = rows[r] or bit
                cols[c] = cols[c] or bit
                boxes[b] = boxes[b] or bit
                if (rec()) return true
                g[best] = 0
                rows[r] = rows[r] xor bit
                cols[c] = cols[c] xor bit
                boxes[b] = boxes[b] xor bit
            }
            return false
        }

        return if (rec()) g else null
    }

    /** 무작위 완성 격자 하나를 만든다. */
    internal fun generateFull(rng: Random): IntArray {
        val g = IntArray(CELLS)
        val rows = IntArray(9)
        val cols = IntArray(9)
        val boxes = IntArray(9)

        fun fill(pos: Int): Boolean {
            if (pos == CELLS) return true
            val r = pos / 9
            val c = pos % 9
            val b = boxOf(pos)
            val used = rows[r] or cols[c] or boxes[b]
            val digits = (1..9).filter { (used and (1 shl it)) == 0 }.toMutableList()
            // 무작위 순서로 시도
            for (i in digits.size - 1 downTo 1) {
                val j = rng.nextInt(i + 1)
                val tmp = digits[i]
                digits[i] = digits[j]
                digits[j] = tmp
            }
            for (v in digits) {
                val bit = 1 shl v
                g[pos] = v
                rows[r] = rows[r] or bit
                cols[c] = cols[c] or bit
                boxes[b] = boxes[b] or bit
                if (fill(pos + 1)) return true
                g[pos] = 0
                rows[r] = rows[r] xor bit
                cols[c] = cols[c] xor bit
                boxes[b] = boxes[b] xor bit
            }
            return false
        }
        fill(0)
        return g
    }

    /**
     * 난이도에 맞는 퍼즐을 만든다. 무작위 순서로 칸을 비워 가며
     * 해가 하나뿐일 때만 비운다 → 항상 유일해.
     */
    fun generate(difficulty: Difficulty, rng: Random = Random()): Puzzle {
        val target = TARGET_CLUES.getValue(difficulty)
        val accept = ACCEPT_CLUES.getValue(difficulty)
        var bestGivens: IntArray? = null
        var bestSolution: IntArray? = null
        var bestClues = Int.MAX_VALUE
        var attempt = 0
        while (attempt < 14) {
            attempt++
            val sol = generateFull(rng)
            val p = sol.copyOf()
            val order = (0 until CELLS).toMutableList()
            for (i in order.size - 1 downTo 1) {
                val j = rng.nextInt(i + 1)
                val tmp = order[i]
                order[i] = order[j]
                order[j] = tmp
            }
            var clues = CELLS
            for (idx in order) {
                if (clues <= target) break
                val saved = p[idx]
                p[idx] = 0
                if (countSolutions(p, 2) == 1) {
                    clues--
                } else {
                    p[idx] = saved
                }
            }
            if (clues < bestClues) {
                bestClues = clues
                bestGivens = p.copyOf()
                bestSolution = sol
            }
            if (clues in accept) {
                return Puzzle(p, sol, difficulty)
            }
        }
        // 드물게 목표 범위에 못 들면 그때까지 가장 적게 남긴 퍼즐(유일해 보장)을 쓴다.
        val g = bestGivens ?: generateFull(rng)
        val s = bestSolution ?: solve(g) ?: g
        return Puzzle(g, s, difficulty)
    }

    /** 힌트로 채울 칸 — 선택한 빈칸(또는 틀린 칸) 우선, 없으면 첫 빈칸. 없으면 -1. */
    fun hintTarget(givens: IntArray, values: IntArray, solution: IntArray, selected: Int): Int {
        if (selected in 0 until CELLS && givens[selected] == 0 &&
            (values[selected] == 0 || values[selected] != solution[selected])
        ) {
            return selected
        }
        for (i in 0 until CELLS) {
            if (givens[i] == 0 && (values[i] == 0 || values[i] != solution[i])) return i
        }
        return -1
    }
}
