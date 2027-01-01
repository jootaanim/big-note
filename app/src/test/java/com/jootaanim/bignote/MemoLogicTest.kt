package com.jootaanim.bignote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 순수 로직 테스트 — 글자 크기 단계, 체크리스트 변환, 검색·필터, 제목·미리보기, 읽기 문장. */
class MemoLogicTest {

    // ───────────── 글자 크기 18~44sp · 2sp 단계 ─────────────
    @Test
    fun clampFontSize_keepsRange18to44AndEvenSteps() {
        assertEquals(18, MemoLogic.clampFontSize(10))
        assertEquals(18, MemoLogic.clampFontSize(18))
        assertEquals(24, MemoLogic.clampFontSize(24))
        assertEquals(24, MemoLogic.clampFontSize(25))
        assertEquals(44, MemoLogic.clampFontSize(44))
        assertEquals(44, MemoLogic.clampFontSize(99))
        assertEquals(44, MemoLogic.clampFontSize(45))
        // 2sp 단계 유지
        for (sp in 18..44) {
            val c = MemoLogic.clampFontSize(sp)
            assertEquals(0, c % 2)
            assertTrue(c in 18..44)
        }
    }

    // ───────────── 체크리스트 ─────────────
    @Test
    fun toChecklist_prefixesEachNonBlankLine_andFromChecklistStripsThem() {
        val body = "우유 사기\n\n빵 사기"
        val cl = MemoLogic.toChecklist(body)
        assertEquals("[ ] 우유 사기\n\n[ ] 빵 사기", cl)
        assertEquals(body, MemoLogic.fromChecklist(cl))
        // 이미 체크리스트인 본문은 그대로
        assertEquals(cl, MemoLogic.toChecklist(cl))
        assertEquals("", MemoLogic.toChecklist(""))
    }

    @Test
    fun checklistItems_parsesCheckedAndUnchecked() {
        val cl = "[ ] 우유 사기\n[x] 빵 사기\n\n[ ] 약 먹기"
        val items = MemoLogic.checklistItems(cl)
        assertEquals(3, items.size)
        assertEquals("우유 사기" to false, items[0])
        assertEquals("빵 사기" to true, items[1])
        assertEquals("약 먹기" to false, items[2])
        assertTrue(MemoLogic.checklistItems("").isEmpty())
    }

    @Test
    fun toggleChecklistItem_flipsOnlyThatItem() {
        val cl = "[ ] 우유 사기\n[ ] 빵 사기\n[ ] 약 먹기"
        val one = MemoLogic.toggleChecklistItem(cl, 1, true)
        assertEquals("[ ] 우유 사기\n[x] 빵 사기\n[ ] 약 먹기", one)
        val two = MemoLogic.toggleChecklistItem(one, 1, false)
        assertEquals(cl, two)
        val three = MemoLogic.toggleChecklistItem(cl, 0, true)
        assertEquals("[x] 우유 사기\n[ ] 빵 사기\n[ ] 약 먹기", three)
    }

    @Test
    fun appendChecklistItem_addsLineAtEnd() {
        assertEquals("[ ] 우유", MemoLogic.appendChecklistItem("", "우유"))
        assertEquals("[ ] 우유\n[ ] 빵", MemoLogic.appendChecklistItem("[ ] 우유", "빵"))
        assertEquals("[ ] 우유", MemoLogic.appendChecklistItem("[ ] 우유", "   "))
        assertEquals("[ ] 우유\n[ ] 빵", MemoLogic.appendChecklistItem("[ ] 우유\n", "빵"))
    }

    @Test
    fun plainText_removesChecklistMarkers() {
        assertEquals("우유\n빵", MemoLogic.plainText("[ ] 우유\n[x] 빵"))
    }

    // ───────────── 제목 · 미리보기 ─────────────
    @Test
    fun displayTitle_usesTitleOrFirstBodyLine() {
        val withTitle = Memo(title = "제목", body = "본문")
        assertEquals("제목", MemoLogic.displayTitle(withTitle))
        val noTitle = Memo(title = "", body = "\n첫째 줄\n둘째 줄")
        assertEquals("첫째 줄", MemoLogic.displayTitle(noTitle))
        val longFirst = Memo(title = "", body = "가".repeat(40))
        assertEquals(29, MemoLogic.displayTitle(longFirst).length)
        assertTrue(MemoLogic.displayTitle(longFirst).endsWith("…"))
        assertEquals("", MemoLogic.displayTitle(Memo()))
        val cl = Memo(title = "", body = "[x] 약 먹기\n[ ] 산책")
        assertEquals("약 먹기", MemoLogic.displayTitle(cl))
    }

    @Test
    fun previewOf_skipsTitleLineAndCollapsesNewlines() {
        assertEquals("본문 첫째  ·  둘째", MemoLogic.previewOf(Memo(title = "제목", body = "본문 첫째\n둘째")))
        assertEquals("둘째", MemoLogic.previewOf(Memo(title = "", body = "첫째\n둘째")))
        assertEquals("", MemoLogic.previewOf(Memo(title = "", body = "한 줄만")))
        assertEquals("", MemoLogic.previewOf(Memo()))
        val long = Memo(title = "t", body = "가".repeat(200))
        assertTrue(MemoLogic.previewOf(long).length <= 141)
        assertEquals("약 먹기  ·  산책", MemoLogic.previewOf(Memo(title = "제목", body = "[x] 약 먹기\n[ ] 산책")))
    }

    // ───────────── 검색 · 필터 · 정렬 ─────────────
    private val memos = listOf(
        Memo(id = 1, title = "장보기", body = "우유", color = 0, pinned = false, updatedAt = 100),
        Memo(id = 2, title = "병원", body = "예약 오전", color = 1, pinned = true, updatedAt = 200),
        Memo(id = 3, title = "운동", body = "우유 마시고 산책", color = 2, pinned = false, updatedAt = 300),
        Memo(id = 4, title = "회의", body = "오후 3시", color = 1, pinned = false, updatedAt = 400),
    )

    @Test
    fun filterAndSort_sortsPinnedFirstThenNewest() {
        val sorted = MemoLogic.filterAndSort(memos, "", MemoLogic.FILTER_ALL)
        assertEquals(listOf(2L, 4L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun filterAndSort_filtersPinnedAndColors() {
        assertEquals(listOf(2L), MemoLogic.filterAndSort(memos, "", MemoLogic.FILTER_PINNED).map { it.id })
        assertEquals(listOf(2L, 4L), MemoLogic.filterAndSort(memos, "", "c1").map { it.id })
        assertEquals(listOf(3L), MemoLogic.filterAndSort(memos, "", "c2").map { it.id })
        assertTrue(MemoLogic.filterAndSort(memos, "", "c3").isEmpty())
    }

    @Test
    fun filterAndSort_supportsAllTenColorLabels() {
        val ten = (0 until AppThemes.LABEL_COUNT).map { c ->
            Memo(id = 10L + c, title = "색 $c", body = "본문", color = c, updatedAt = 1000L + c)
        }
        for (c in 0 until AppThemes.LABEL_COUNT) {
            val got = MemoLogic.filterAndSort(ten, "", "c$c")
            assertEquals(listOf(10L + c), got.map { it.id })
        }
        // 없는 색 필터는 빈 목록
        assertTrue(MemoLogic.filterAndSort(ten, "", "c10").isEmpty())
        assertEquals(AppThemes.LABEL_COUNT, MemoLogic.filterAndSort(ten, "", MemoLogic.FILTER_ALL).size)
    }

    @Test
    fun filterAndSort_searchesTitleAndBodyIgnoringCase() {
        assertEquals(listOf(3L, 1L), MemoLogic.filterAndSort(memos, "우유", MemoLogic.FILTER_ALL).map { it.id })
        assertEquals(listOf(2L), MemoLogic.filterAndSort(memos, "예약", MemoLogic.FILTER_ALL).map { it.id })
        assertTrue(MemoLogic.filterAndSort(memos, "없는말", MemoLogic.FILTER_ALL).isEmpty())
        val en = listOf(Memo(id = 9, title = "Hello", body = "World", updatedAt = 1))
        assertEquals(1, MemoLogic.filterAndSort(en, "world", MemoLogic.FILTER_ALL).size)
        // 검색과 필터 동시 적용
        assertEquals(listOf(3L), MemoLogic.filterAndSort(memos, "우유", "c2").map { it.id })
        assertEquals(listOf(2L), MemoLogic.filterAndSort(memos, "예약", MemoLogic.FILTER_PINNED).map { it.id })
        assertTrue(MemoLogic.filterAndSort(memos, "예약", "c0").isEmpty())
    }

    // ───────────── 읽기 · 공유 문장 ─────────────
    @Test
    fun speakText_andShareText_combineTitleAndPlainBody() {
        assertEquals("제목. 본문", MemoLogic.speakText("제목", "본문"))
        assertEquals("제목. 우유", MemoLogic.speakText("제목", "[x] 우유"))
        assertEquals("제목", MemoLogic.speakText("제목", "  "))
        assertEquals("본문", MemoLogic.speakText(" ", "본문"))
        assertEquals("", MemoLogic.speakText("", ""))

        assertEquals("제목\n본문", MemoLogic.shareText("제목", "본문"))
        assertEquals("제목\n우유", MemoLogic.shareText("제목", "[ ] 우유"))
        assertEquals("본문", MemoLogic.shareText("", "본문"))
        assertEquals("제목", MemoLogic.shareText("제목", ""))
    }

    @Test
    fun lineSpacingMultiplier_threeSteps() {
        assertEquals(0.95f, SettingsStore.lineSpacingMultiplier(0), 0.001f)
        assertEquals(1.3f, SettingsStore.lineSpacingMultiplier(1), 0.001f)
        assertEquals(1.65f, SettingsStore.lineSpacingMultiplier(2), 0.001f)
        assertEquals(1.65f, SettingsStore.lineSpacingMultiplier(7), 0.001f)
        assertFalse(SettingsStore.lineSpacingMultiplier(0) == SettingsStore.lineSpacingMultiplier(2))
    }
}
