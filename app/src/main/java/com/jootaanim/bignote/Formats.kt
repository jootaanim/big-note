package com.jootaanim.bignote

import android.content.res.Resources
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * 앱 전역에서 현재 언어(로케일)의 리소스 문자열·날짜 표기를 읽는 도우미.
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

    /** 날짜·시각 포맷에 쓸 로케일. resources 가 고른 언어와 같은 언어로 맞춘다. */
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
                // values-zh-rTW(번체)만 제공하므로 번체가 아니면 기본 영어로 폴백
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

/** 날짜·시각 표기(현재 앱 언어 기준). */
object Formats {

    /** “2026년 12월 29일 화요일” — 날짜 + 요일 전체 이름. */
    fun fullDate(date: LocalDate): String {
        val fmt = DateFormat.getDateInstance(DateFormat.FULL, AppLocale.locale())
        val instant = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
        return fmt.format(Date.from(instant))
    }

    /** 메모 카드에 쓰는 짧은 날짜 + 시각 (예: “2026. 12. 29. 오후 4:20”). */
    fun shortDateTime(millis: Long): String {
        if (millis <= 0L) return ""
        val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, AppLocale.locale())
        return fmt.format(Date(millis))
    }
}
