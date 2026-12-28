package com.jootaanim.sudoku

import android.content.res.Resources
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 앱 전역에서 현재 언어(로케일)의 리소스 문자열을 읽는 도우미.
 * 커스텀 뷰(SudokuBoardView)에서도 언어별 문자열을 쓰도록 한다.
 */
object AppLocale {
    @Volatile
    private var res: Resources? = null

    fun attach(resources: Resources) {
        res = resources
    }

    fun resources(): Resources? = res

    fun get(id: Int, vararg args: Any): String {
        val r = res ?: return ""
        return if (args.isEmpty()) r.getString(id) else r.getString(id, *args)
    }

    fun locale(): Locale {
        val tag = res?.configuration?.locales?.get(0) ?: return Locale.US
        return supportedLocale(tag)
    }

    private fun supportedLocale(tag: Locale): Locale {
        val lang = tag.language
        return when (lang) {
            "ko" -> Locale.KOREAN
            "ja" -> Locale.JAPANESE
            "zh" -> {
                val traditional = tag.country.equals("TW", ignoreCase = true) ||
                    tag.country.equals("HK", ignoreCase = true) ||
                    tag.country.equals("MO", ignoreCase = true) ||
                    tag.script.equals("Hant", ignoreCase = true)
                if (traditional) Locale.TRADITIONAL_CHINESE else Locale.US
            }
            "es" -> Locale.forLanguageTag("es-ES")
            "pt" -> Locale.forLanguageTag("pt-BR")
            "de" -> Locale.GERMAN
            "fr" -> Locale.FRENCH
            "in", "id" -> Locale.forLanguageTag("id-ID")
            "vi" -> Locale.forLanguageTag("vi-VN")
            else -> Locale.US
        }
    }
}

/** 시간·날짜 표기. */
object Formats {

    /** “00:42”, “12:05”, “1:02:05” */
    fun clock(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, sec)
        else String.format(Locale.US, "%02d:%02d", m, sec)
    }

    /** 최근 기록 날짜 “12/28 15:45” (현재 앱 언어 기준 로컬 시각). */
    fun dateTime(millis: Long): String {
        val fmt = DateTimeFormatter.ofPattern("M/d HH:mm", AppLocale.locale())
        return fmt.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
    }
}
