package com.jootaanim.sudoku

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * 현재 시각 공급자. 테스트에서 시각을 고정할 수 있게 [overrideNow] 를 열어 둔다.
 */
object AppClock {
    @Volatile
    var overrideNow: LocalDateTime? = null

    @Volatile
    var nowProvider: () -> LocalDateTime = { LocalDateTime.now() }

    fun now(): LocalDateTime = overrideNow ?: nowProvider()

    fun today(): LocalDate = now().toLocalDate()

    fun nowMillis(): Long = now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun reset() {
        overrideNow = null
        nowProvider = { LocalDateTime.now() }
    }
}
