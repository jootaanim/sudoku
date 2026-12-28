package com.jootaanim.sudoku

/** 테스트 공용 퍼즐 — 클래식 스도쿠 예제 한 판(유일해). */
object TestPuzzles {
    const val SOLUTION_STR = "534678912672195348198342567859761423426853791713924856961537284287419635345286179"
    const val CLASSIC_STR = "53..7....6..195....98....6.8...6...34..8.3..17...2...6.6....28....419..5....8..79"

    fun grid(s: String): IntArray = IntArray(81) { i ->
        val ch = s[i]
        if (ch == '.' || ch == '0') 0 else ch - '0'
    }

    val SOLUTION: IntArray get() = grid(SOLUTION_STR)
    val CLASSIC: IntArray get() = grid(CLASSIC_STR)

    fun classic(difficulty: Difficulty = Difficulty.MEDIUM): Puzzle =
        Puzzle(CLASSIC, SOLUTION, difficulty)

    /** 정답에서 [emptyIndex] 한 칸만 비운 퍼즐 — 완성·힌트 완성 테스트용. */
    fun almostDone(difficulty: Difficulty = Difficulty.MEDIUM, emptyIndex: Int = 0): Puzzle {
        val g = SOLUTION
        g[emptyIndex] = 0
        return Puzzle(g, SOLUTION, difficulty)
    }
}
