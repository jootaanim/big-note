package com.jootaanim.bignote

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 설정 저장소 + 메모 저장소(JSON) 왕복·경계값 검증. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StoreTest {

    @Before
    fun setUp() = clearPrefs()

    @After
    fun tearDown() = clearPrefs()

    @Test
    fun settings_defaultsAndRoundTrip() {
        val store = SettingsStore(appContext())
        val d = store.load()
        assertEquals(AppThemes.LIGHT, d.themeId)
        assertEquals(24, d.fontSizeSp)
        assertEquals(1, d.lineSpacingStep)
        assertEquals("", d.language)

        store.save(MemoSettings(themeId = AppThemes.HIGH_CONTRAST, fontSizeSp = 38, lineSpacingStep = 2, language = "ja"))
        val l = store.load()
        assertEquals(AppThemes.HIGH_CONTRAST, l.themeId)
        assertEquals(38, l.fontSizeSp)
        assertEquals(2, l.lineSpacingStep)
        assertEquals("ja", l.language)
        assertEquals("ja", SettingsStore.readLanguage(appContext()))
    }

    @Test
    fun settings_outOfRangeValuesAreClamped() {
        val store = SettingsStore(appContext())
        store.save(MemoSettings(themeId = "unknown", fontSizeSp = 100, lineSpacingStep = 9, language = ""))
        val l = store.load()
        assertEquals(AppThemes.LIGHT, l.themeId)
        assertEquals(44, l.fontSizeSp)
        assertEquals(2, l.lineSpacingStep)

        store.save(MemoSettings(fontSizeSp = 4))
        assertEquals(18, store.load().fontSizeSp)
    }

    @Test
    fun memoStore_saveAssignsIdsAndPersists() {
        val store = MemoStore(appContext())
        assertTrue(store.all().isEmpty())
        val a = store.save(Memo(title = "첫째", body = "본문", color = 2, pinned = true, checklist = true))
        assertEquals(1L, a.id)
        val b = store.save(Memo(title = "둘째", body = "본문 2", color = 4, createdAt = 10, updatedAt = 20))
        assertEquals(2L, b.id)
        assertEquals(2, store.all().size)

        val got = store.get(2L)
        assertNotNull(got)
        assertEquals("둘째", got!!.title)
        assertEquals(4, got.color)
        assertEquals(10L, got.createdAt)
        assertEquals(20L, got.updatedAt)
        assertFalse(got.pinned)

        // 같은 id 로 저장하면 교체
        store.save(got.copy(title = "둘째 수정", pinned = true))
        assertEquals(2, store.all().size)
        assertEquals("둘째 수정", store.get(2L)!!.title)
        assertTrue(store.get(2L)!!.pinned)

        store.delete(1L)
        assertNull(store.get(1L))
        assertEquals(1, store.all().size)

        store.clear()
        assertTrue(store.all().isEmpty())
    }

    @Test
    fun memoStore_specialCharactersRoundTrip() {
        val store = MemoStore(appContext())
        val body = "줄1\n\"따옴표\" · 한글&기호 <tag> \\역슬래시\n[x] 체크"
        val saved = store.save(Memo(title = "제목 ‘특수’", body = body, color = 3))
        val got = store.get(saved.id)!!
        assertEquals("제목 ‘특수’", got.title)
        assertEquals(body, got.body)
        assertEquals(3, got.color)
    }

    @Test
    fun memoStore_corruptJsonReturnsEmpty() {
        appContext().getSharedPreferences(MemoStore.PREFS_NAME, 0).edit()
            .putString(MemoStore.KEY_MEMOS, "{not json").commit()
        assertTrue(MemoStore(appContext()).all().isEmpty())
    }
}
