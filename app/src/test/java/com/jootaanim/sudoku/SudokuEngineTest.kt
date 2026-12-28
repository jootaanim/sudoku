package com.jootaanim.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class SudokuEngineTest {

    @Test
    fun classicPuzzle_isValid_uniqueAndSolvedCorrectly() {
        val givens = TestPuzzles.CLASSIC
        val solution = TestPuzzles.SOLUTION
        assertTrue(SudokuEngine.isValidPartial(givens))
        assertTrue(SudokuEngine.isValidComplete(solution))
        assertTrue("클래식 문제 해는 정답과 같다", SudokuEngine.solve(givens)!!.contentEquals(solution))
        assertEquals(1, SudokuEngine.countSolutions(givens, 2))
        // 주어진 칸은 정답과 일치
        for (i in 0 until 81) if (givens[i] != 0) assertEquals(solution[i], givens[i])
        // 빈칸 수 51 (클래식 문제)
        assertEquals(51, givens.count { it == 0 })
    }

    @Test
    fun countSolutions_emptyGridHasMany_duplicateHasZero_invalidValueHasZero() {
        assertEquals(2, SudokuEngine.countSolutions(IntArray(81), 2))
        val dup = IntArray(81)
        dup[0] = 5
        dup[1] = 5
        assertEquals(0, SudokuEngine.countSolutions(dup))
        val bad = IntArray(81)
        bad[0] = 10
        assertEquals(0, SudokuEngine.countSolutions(bad))
    }

    @Test
    fun findConflicts_flagsDuplicatesInRowColBox() {
        val g = IntArray(81)
        g[0] = 7
        g[8] = 7 // 같은 행
        val c = SudokuEngine.findConflicts(g)
        assertTrue(c[0]); assertTrue(c[8])
        assertFalse(c[1])

        val g2 = IntArray(81)
        g2[0] = 4
        g2[36] = 4 // 같은 열
        val c2 = SudokuEngine.findConflicts(g2)
        assertTrue(c2[0]); assertTrue(c2[36])

        val g3 = IntArray(81)
        g3[0] = 3
        g3[20] = 3 // 같은 박스(좌상단 3×3)
        val c3 = SudokuEngine.findConflicts(g3)
        assertTrue(c3[0]); assertTrue(c3[20])

        val ok = IntArray(81)
        ok[0] = 1
        ok[1] = 2
        ok[9] = 3
        ok[12] = 4
        assertTrue(SudokuEngine.findConflicts(ok).none { it })
    }

    @Test
    fun candidatesMask_listsOnlyDigitsMissingFromPeers() {
        // 칸 0(좌상단)에 같은 행으로 1~7이 보이면 후보는 8·9 두 개
        val g = IntArray(81)
        for (d in 1..7) g[d] = d
        assertEquals((1 shl 8) or (1 shl 9), SudokuEngine.candidatesMask(g, 0))
        // 이미 채워진 칸은 후보 없음
        assertEquals(0, SudokuEngine.candidatesMask(g, 1))
        // 마지막 빈칸(인덱스 8)도 행에 1~7이 있으니 후보는 8·9, 9가 모두 아니면 9 하나만
        assertEquals((1 shl 8) or (1 shl 9), SudokuEngine.candidatesMask(g, 8))
        g[8] = 9 // 같은 행에 9 추가 → 칸 0의 후보는 8 하나만, 채워진 칸 8은 후보 없음
        assertEquals(1 shl 8, SudokuEngine.candidatesMask(g, 0))
        assertEquals(0, SudokuEngine.candidatesMask(g, 8))
    }

    @Test
    fun generateFull_producesValidCompleteGrid() {
        for (seed in 1..5) {
            val full = SudokuEngine.generateFull(Random(seed.toLong()))
            assertEquals(81, full.count { it in 1..9 })
            assertTrue(SudokuEngine.isValidComplete(full))
        }
    }

    @Test
    fun generate_allDifficulties_uniqueSolution_validCluesAndRange() {
        for (d in Difficulty.entries) {
            for (seed in 1..2) {
                val start = System.nanoTime()
                val p = SudokuEngine.generate(d, Random(seed.toLong() * 100 + d.ordinal))
                val ms = (System.nanoTime() - start) / 1_000_000
                println("GENERATE $d seed=$seed clues=${p.givens.count { it != 0 }} time=${ms}ms")
                assertTrue("$d partial valid", SudokuEngine.isValidPartial(p.givens))
                assertTrue("$d solution valid", SudokuEngine.isValidComplete(p.solution))
                // 주어진 숫자는 정답과 같다
                for (i in 0 until 81) if (p.givens[i] != 0) assertEquals("$d given $i", p.solution[i], p.givens[i])
                assertEquals("$d unique solution", 1, SudokuEngine.countSolutions(p.givens, 2))
                val clues = p.givens.count { it != 0 }
                val range = SudokuEngine.ACCEPT_CLUES.getValue(d)
                assertTrue("$d clues=$clues in $range", clues in range)
                assertEquals(d, p.difficulty)
            }
        }
    }

    @Test
    fun generate_easyHasMoreCluesThanExpert() {
        val easy = SudokuEngine.generate(Difficulty.EASY, Random(42)).givens.count { it != 0 }
        val expert = SudokuEngine.generate(Difficulty.EXPERT, Random(42)).givens.count { it != 0 }
        assertTrue("easy=$easy expert=$expert", easy > expert)
        assertTrue(easy >= 36)
        assertTrue(expert <= 28)
    }

    @Test
    fun hintTarget_prefersSelectedEmptyCell_thenFirstEmpty_thenNone() {
        val p = TestPuzzles.classic()
        val values = p.givens.copyOf()
        // 선택한 빈칸 2번이 대상
        assertEquals(2, SudokuEngine.hintTarget(p.givens, values, p.solution, 2))
        // 선택한 칸이 이미 채워진(주어진) 칸이면 첫 빈칸
        assertEquals(2, SudokuEngine.hintTarget(p.givens, values, p.solution, 0))
        // 선택이 없으면 첫 빈칸
        assertEquals(2, SudokuEngine.hintTarget(p.givens, values, p.solution, -1))
        // 선택한 칸에 틀린 숫자가 있으면 그 칸을 고쳐 준다
        values[2] = 9 // 정답은 4
        assertEquals(2, SudokuEngine.hintTarget(p.givens, values, p.solution, 2))
        // 모두 맞으면 -1
        val solvedValues = p.solution.copyOf()
        assertEquals(-1, SudokuEngine.hintTarget(p.givens, solvedValues, p.solution, -1))
    }

    @Test
    fun solve_returnsNullForContradiction() {
        val g = IntArray(81)
        g[0] = 5
        g[1] = 5
        assertNull(SudokuEngine.solve(g))
        val almost = TestPuzzles.almostDone()
        val solution = SudokuEngine.solve(almost.givens)
        assertNotNull(solution)
        assertTrue(solution!!.contentEquals(TestPuzzles.SOLUTION))
    }
}
