package com.jootaanim.bignote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * 메모 컬러 라벨 10색 팔레트 검증 — 테마 3종 모두 정확히 10색, 서로 다른 색,
 * 기존 0~4 색은 v1.0.0 그대로(하위 호환), ✓ 체크 표시·라벨 글씨 대비(가독성) 확보.
 */
class ColorPaletteTest {

    private fun lum(color: Int): Double {
        fun channel(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    private fun contrast(a: Int, b: Int): Double {
        val la = lum(a)
        val lb = lum(b)
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test
    fun labelCountIsTen() {
        assertEquals(10, AppThemes.LABEL_COUNT)
        assertEquals(0, AppThemes.clampLabel(-5))
        assertEquals(0, AppThemes.clampLabel(0))
        assertEquals(9, AppThemes.clampLabel(9))
        assertEquals(9, AppThemes.clampLabel(10))
        assertEquals(9, AppThemes.clampLabel(999))
    }

    @Test
    fun everyThemeHasTenDistinctOpaqueLabelColorsAndCheckColors() {
        for (theme in AppThemes.ALL) {
            assertEquals("${theme.id} labelColors", 10, theme.labelColors.size)
            assertEquals("${theme.id} labelCheck", 10, theme.labelCheck.size)
            assertEquals("${theme.id} distinct", 10, theme.labelColors.distinct().size)
            for ((i, c) in theme.labelColors.withIndex()) {
                assertEquals("${theme.id} color $i alpha", 0xFF, (c ushr 24) and 0xFF)
                // 선택 표시 ✓ 글자는 그 색 위에서 또렷해야 한다
                assertTrue(
                    "${theme.id} check $i contrast=${contrast(c, theme.labelCheck[i])}",
                    contrast(c, theme.labelCheck[i]) >= 3.0,
                )
            }
        }
    }

    @Test
    fun legacyFiveColorsAreUnchanged_fromV100() {
        assertEquals(
            listOf(0xFF2F7DF6.toInt(), 0xFFF2B01E.toInt(), 0xFF1FA971.toInt(), 0xFFE5484D.toInt(), 0xFF8B5CF6.toInt()),
            AppThemes.LIGHT_PALETTE.labelColors.take(5),
        )
        assertEquals(
            listOf(0xFF6AA6FF.toInt(), 0xFFFFC94D.toInt(), 0xFF4AD69A.toInt(), 0xFFFF6B6B.toInt(), 0xFFB694FF.toInt()),
            AppThemes.DARK_PALETTE.labelColors.take(5),
        )
        assertEquals(
            listOf(0xFF4DA3FF.toInt(), 0xFFFFE600.toInt(), 0xFF3CE38A.toInt(), 0xFFFF5C5C.toInt(), 0xFFC39BFF.toInt()),
            AppThemes.HIGH_CONTRAST_PALETTE.labelColors.take(5),
        )
    }

    @Test
    fun labelColorsAreReadableOnCardBackground() {
        for (theme in AppThemes.ALL) {
            for ((i, c) in theme.labelColors.withIndex()) {
                // 기존 노랑(v1.0.0 그대로)만 예외 — 흰 카드 위에서도 다른 9색은 WCAG 큰 글씨 기준 3:1 이상
                if (theme.id == AppThemes.LIGHT && i == 1) continue
                assertTrue(
                    "${theme.id} color $i on card contrast=${contrast(c, theme.card)}",
                    contrast(c, theme.card) >= 3.0,
                )
            }
        }
    }

    @Test
    fun bodyTextStaysHighContrastOnEveryTheme() {
        for (theme in AppThemes.ALL) {
            assertTrue("${theme.id} text on bg", contrast(theme.text, theme.bg) >= 7.0)
            assertTrue("${theme.id} text on card", contrast(theme.text, theme.card) >= 7.0)
        }
    }
}
