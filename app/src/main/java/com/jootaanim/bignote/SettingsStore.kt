package com.jootaanim.bignote

import android.content.Context

/** 앱 설정 값 — 전부 기기 안 SharedPreferences 에만 저장한다. */
data class MemoSettings(
    val themeId: String = AppThemes.LIGHT,
    val fontSizeSp: Int = SettingsStore.DEFAULT_FONT_SP,
    val lineSpacingStep: Int = SettingsStore.DEFAULT_LINE_STEP,
    val language: String = "",
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MemoSettings = MemoSettings(
        themeId = prefs.getString(KEY_THEME, AppThemes.LIGHT) ?: AppThemes.LIGHT,
        fontSizeSp = MemoLogic.clampFontSize(prefs.getInt(KEY_FONT_SIZE, DEFAULT_FONT_SP)),
        lineSpacingStep = prefs.getInt(KEY_LINE_STEP, DEFAULT_LINE_STEP).coerceIn(0, 2),
        language = prefs.getString(KEY_LANGUAGE, "") ?: "",
    )

    fun save(settings: MemoSettings) {
        prefs.edit()
            .putString(KEY_THEME, if (settings.themeId in AppThemes.IDS) settings.themeId else AppThemes.LIGHT)
            .putInt(KEY_FONT_SIZE, MemoLogic.clampFontSize(settings.fontSizeSp))
            .putInt(KEY_LINE_STEP, settings.lineSpacingStep.coerceIn(0, 2))
            .putString(KEY_LANGUAGE, settings.language)
            .commit()
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    companion object {
        const val PREFS_NAME = "big_note_prefs"
        const val KEY_THEME = "theme_id"
        const val KEY_FONT_SIZE = "font_size_sp"
        const val KEY_LINE_STEP = "line_spacing_step"
        const val KEY_LANGUAGE = "language"

        const val MIN_FONT_SP = 18
        const val MAX_FONT_SP = 44
        const val FONT_STEP = 2
        const val DEFAULT_FONT_SP = 24
        const val DEFAULT_LINE_STEP = 1

        /** 글자 크기 단계 → 줄 간격 배수 (0 좁게 / 1 보통 / 2 넓게). */
        fun lineSpacingMultiplier(step: Int): Float = when (step.coerceIn(0, 2)) {
            0 -> 0.95f
            1 -> 1.3f
            else -> 1.65f
        }

        fun readLanguage(context: Context): String =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, "") ?: ""
    }
}
