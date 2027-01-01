package com.jootaanim.bignote

/**
 * 메모장 테마 팔레트 — 라이트 · 다크 · 고대비 노랑(검정 바탕에 노랑 글씨) 3종.
 * 선택한 테마가 목록·편집·설정·탭바·상태바 밝기까지 전체에 함께 적용된다.
 * 메모 컬러 라벨은 테마마다 10색(파랑·노랑·초록·빨강·보라 + 분홍·주황·민트·회색·갈색).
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

    /** 메모 컬러 라벨 개수 — 0..9 (기존 0..4 는 그대로 유지하고 5..9 를 더했다). */
    const val LABEL_COUNT = 10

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
            // 0..4 기존 5색 (그대로 유지)
            0xFF2F7DF6.toInt(), 0xFFF2B01E.toInt(), 0xFF1FA971.toInt(), 0xFFE5484D.toInt(), 0xFF8B5CF6.toInt(),
            // 5..9 추가 5색 — 흰 카드 위 글씨·체크 표시 모두 또렷한 모던 톤
            0xFFD63D7C.toInt(), 0xFFE8701A.toInt(), 0xFF0F9E90.toInt(), 0xFF6E7A8A.toInt(), 0xFF9A6B4A.toInt(),
        ),
        labelCheck = listOf(
            0xFFFFFFFF.toInt(), 0xFF1A1200.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(),
            0xFFFFFFFF.toInt(), 0xFF2A1400.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt(),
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
            0xFFFF7FB0.toInt(), 0xFFFF9A4D.toInt(), 0xFF3DD6C4.toInt(), 0xFFA6B2C0.toInt(), 0xFFD3A17C.toInt(),
        ),
        labelCheck = listOf(
            0xFF061124.toInt(), 0xFF1A1200.toInt(), 0xFF05261A.toInt(), 0xFF2A0606.toInt(), 0xFF1A0F33.toInt(),
            0xFF2A0A18.toInt(), 0xFF2A1200.toInt(), 0xFF04241F.toInt(), 0xFF0F1720.toInt(), 0xFF241207.toInt(),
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
            0xFFFF7EB3.toInt(), 0xFFFF9E3D.toInt(), 0xFF3DE0CE.toInt(), 0xFFB8C2CE.toInt(), 0xFFD9A77F.toInt(),
        ),
        labelCheck = listOf(
            0xFF001428.toInt(), 0xFF000000.toInt(), 0xFF00230F.toInt(), 0xFF2A0000.toInt(), 0xFF170633.toInt(),
            0xFF2A0014.toInt(), 0xFF2A1200.toInt(), 0xFF002420.toInt(), 0xFF10161E.toInt(), 0xFF241206.toInt(),
        ),
    )

    val ALL: List<ThemePalette> = listOf(LIGHT_PALETTE, DARK_PALETTE, HIGH_CONTRAST_PALETTE)

    fun byId(id: String?): ThemePalette = ALL.firstOrNull { it.id == id } ?: LIGHT_PALETTE

    fun nameRes(id: String): Int = when (id) {
        DARK -> R.string.theme_dark
        HIGH_CONTRAST -> R.string.theme_high_contrast
        else -> R.string.theme_light
    }

    private val LABEL_NAME_RES = intArrayOf(
        R.string.color_0, R.string.color_1, R.string.color_2, R.string.color_3, R.string.color_4,
        R.string.color_5, R.string.color_6, R.string.color_7, R.string.color_8, R.string.color_9,
    )

    /** 컬러 라벨 인덱스를 0..LABEL_COUNT-1 범위로 맞춘다. */
    fun clampLabel(index: Int): Int = index.coerceIn(0, LABEL_COUNT - 1)

    /** 컬러 라벨 이름 리소스 (0..9). */
    fun labelNameRes(index: Int): Int = LABEL_NAME_RES[clampLabel(index)]
}
