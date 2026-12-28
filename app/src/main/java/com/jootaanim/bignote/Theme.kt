package com.jootaanim.bignote

/**
 * 메모장 테마 팔레트 — 라이트 · 다크 · 고대비 노랑(검정 바탕에 노랑 글씨) 3종.
 * 선택한 테마가 목록·편집·설정·탭바·상태바 밝기까지 전체에 함께 적용된다.
 */
data class ThemePalette(
    val id: String,
    val bg: Int,
    val bgAlt: Int,
    val card: Int,
    val text: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val accent: Int,
    val accentSoft: Int,
    val divider: Int,
    val onAccent: Int,
    val ripple: Int,
    val isDark: Boolean,
    val labelColors: List<Int>,
    val labelCheck: List<Int>,
)

object AppThemes {
    const val LIGHT = "light"
    const val DARK = "dark"
    const val HIGH_CONTRAST = "high_contrast"

    val IDS = listOf(LIGHT, DARK, HIGH_CONTRAST)

    val LIGHT_PALETTE = ThemePalette(
        id = LIGHT,
        bg = 0xFFF4F6FA.toInt(),
        bgAlt = 0xFFFFFFFF.toInt(),
        card = 0xFFFFFFFF.toInt(),
        text = 0xFF0B1220.toInt(),
        textSecondary = 0xFF44505F.toInt(),
        textMuted = 0xFF7D8896.toInt(),
        accent = 0xFF1F6FEB.toInt(),
        accentSoft = 0xFFE7F0FF.toInt(),
        divider = 0xFFE3E8EE.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        ripple = 0x141F6FEB,
        isDark = false,
        labelColors = listOf(
            0xFF2F7DF6.toInt(), 0xFFF2B01E.toInt(), 0xFF1FA971.toInt(), 0xFFE5484D.toInt(), 0xFF8B5CF6.toInt(),
        ),
        labelCheck = listOf(
            0xFFFFFFFF.toInt(), 0xFF1A1200.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(),
        ),
    )

    val DARK_PALETTE = ThemePalette(
        id = DARK,
        bg = 0xFF0F1114.toInt(),
        bgAlt = 0xFF1A1D23.toInt(),
        card = 0xFF1E2229.toInt(),
        text = 0xFFF5F7FA.toInt(),
        textSecondary = 0xFFB3BCC8.toInt(),
        textMuted = 0xFF7A8592.toInt(),
        accent = 0xFF6AA6FF.toInt(),
        accentSoft = 0xFF1B2A44.toInt(),
        divider = 0xFF2B3038.toInt(),
        onAccent = 0xFF061124.toInt(),
        ripple = 0x22FFFFFF,
        isDark = true,
        labelColors = listOf(
            0xFF6AA6FF.toInt(), 0xFFFFC94D.toInt(), 0xFF4AD69A.toInt(), 0xFFFF6B6B.toInt(), 0xFFB694FF.toInt(),
        ),
        labelCheck = listOf(
            0xFF061124.toInt(), 0xFF1A1200.toInt(), 0xFF05261A.toInt(), 0xFF2A0606.toInt(), 0xFF1A0F33.toInt(),
        ),
    )

    val HIGH_CONTRAST_PALETTE = ThemePalette(
        id = HIGH_CONTRAST,
        bg = 0xFF000000.toInt(),
        bgAlt = 0xFF141400.toInt(),
        card = 0xFF171700.toInt(),
        text = 0xFFFFE600.toInt(),
        textSecondary = 0xFFF2D84A.toInt(),
        textMuted = 0xFFB8A826.toInt(),
        accent = 0xFFFFE600.toInt(),
        accentSoft = 0xFF33300A.toInt(),
        divider = 0xFF4A4400.toInt(),
        onAccent = 0xFF000000.toInt(),
        ripple = 0x33FFE600,
        isDark = true,
        labelColors = listOf(
            0xFF4DA3FF.toInt(), 0xFFFFE600.toInt(), 0xFF3CE38A.toInt(), 0xFFFF5C5C.toInt(), 0xFFC39BFF.toInt(),
        ),
        labelCheck = listOf(
            0xFF001428.toInt(), 0xFF000000.toInt(), 0xFF00230F.toInt(), 0xFF2A0000.toInt(), 0xFF170633.toInt(),
        ),
    )

    val ALL: List<ThemePalette> = listOf(LIGHT_PALETTE, DARK_PALETTE, HIGH_CONTRAST_PALETTE)

    fun byId(id: String?): ThemePalette = ALL.firstOrNull { it.id == id } ?: LIGHT_PALETTE

    fun nameRes(id: String): Int = when (id) {
        DARK -> R.string.theme_dark
        HIGH_CONTRAST -> R.string.theme_high_contrast
        else -> R.string.theme_light
    }

    /** 컬러 라벨 이름 리소스 (0..4). */
    fun labelNameRes(index: Int): Int = when (index.coerceIn(0, 4)) {
        0 -> R.string.color_0
        1 -> R.string.color_1
        2 -> R.string.color_2
        3 -> R.string.color_3
        else -> R.string.color_4
    }
}
