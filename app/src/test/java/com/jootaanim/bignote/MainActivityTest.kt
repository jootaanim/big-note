package com.jootaanim.bignote

import android.app.Activity
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Looper
import android.speech.RecognizerIntent
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.time.Duration
import java.time.LocalDateTime
import java.util.Locale

/**
 * 목록 검색·필터·카드 동작, 편집기(가-/가+ 실시간 크기·자동 저장·체크리스트·고정·컬러 라벨·
 * 받아쓰기·읽기·복사/공유/삭제), 설정(테마 3종·줄 간격), 배너 비겹침, 터치 52dp, 문의/정보 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class MainActivityTest {

    private val fixedNow = LocalDateTime.of(2026, 12, 29, 10, 8, 42)

    @Before
    fun setUp() {
        AppClock.overrideNow = fixedNow
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun decor(act: MainActivity): View = act.window.decorView

    private fun text(act: MainActivity, tag: String): TextView =
        findTag(decor(act), tag) as TextView

    private fun cardIds(act: MainActivity): List<Long> =
        findAllTags(decor(act), "memo_card_")
            .filter { Regex("memo_card_\\d+").matches(it.tag.toString()) }
            .map { it.tag.toString().removePrefix("memo_card_").toLong() }

    private fun advanceAutosave() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(MainActivity.AUTOSAVE_DELAY_MS + 100))
        idle()
    }

    private fun openNewEditor(act: MainActivity) {
        clickTag(decor(act), "tab_new")
        assertNotNull(findTag(decor(act), "editor_screen"))
    }

    // ───────────── 빈 목록 · 새 메모 자동 저장 ─────────────

    @Test
    fun emptyList_showsEmptyState_andWriteButtonOpensNewNoteEditor() {
        val act = launchMain()
        assertNotNull(findTag(decor(act), "notes_screen"))
        assertNotNull(findTag(decor(act), "empty_state"))
        assertEquals("아직 메모가 없어요", text(act, "empty_title").text.toString())
        assertNotNull(findTag(decor(act), "btn_empty_new"))

        clickTag(decor(act), "btn_empty_new")
        assertEquals(MainActivity.TAB_EDITOR, act.tab)
        assertNotNull(findTag(decor(act), "editor_screen"))
        assertEquals("새 메모", text(act, "editor_heading").text.toString())
        assertEquals("", (findTag(decor(act), "editor_title_input") as EditText).text.toString())
        assertEquals("", (findTag(decor(act), "editor_body_input") as EditText).text.toString())
        assertEquals(View.GONE, findTag(decor(act), "editor_saved")!!.visibility)
    }

    @Test
    fun newNote_typingAutosavesAfterDelay_andAppearsInListSorted() {
        val act = launchMain()
        clickTag(decor(act), "btn_empty_new")
        (findTag(decor(act), "editor_title_input") as EditText).setText("약속")
        (findTag(decor(act), "editor_body_input") as EditText).setText("내일 10시 치과")
        idle()
        // 500ms 전에는 아직 저장 전
        assertTrue(MemoStore(appContext()).all().isEmpty())

        advanceAutosave()
        val all = MemoStore(appContext()).all()
        assertEquals(1, all.size)
        assertEquals("약속", all[0].title)
        assertEquals("내일 10시 치과", all[0].body)
        assertEquals(
            fixedNow.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
            all[0].updatedAt,
        )
        assertEquals(View.VISIBLE, findTag(decor(act), "editor_saved")!!.visibility)
        assertEquals("자동 저장됨", text(act, "editor_saved").text.toString())
        // 저장되면 편집 제목이 ‘메모 편집’으로 바뀐다
        assertEquals("메모 편집", text(act, "editor_heading").text.toString())

        clickTag(decor(act), "tab_notes")
        assertEquals(listOf(1L), cardIds(act))
        assertEquals("약속", text(act, "memo_card_title_1").text.toString())
        assertEquals("내일 10시 치과", text(act, "memo_card_body_1").text.toString())
    }

    @Test
    fun titlelessMemo_cardShowsFirstLineAsTitle() {
        val act = launchMain()
        clickTag(decor(act), "btn_empty_new")
        (findTag(decor(act), "editor_body_input") as EditText).setText("첫 줄만 적은 메모\n둘째 줄")
        advanceAutosave()
        clickTag(decor(act), "tab_notes")
        assertEquals("첫 줄만 적은 메모", text(act, "memo_card_title_1").text.toString())
        assertEquals("둘째 줄", text(act, "memo_card_body_1").text.toString())
    }

    // ───────────── 목록: 카드 · 정렬 · 검색 · 필터 ─────────────

    @Test
    fun memoList_showsBigCards_pinnedFirst_withColorLabelAndDate() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        layoutActivity(act)
        // 고정이 먼저, 나머지는 최신 수정 순
        assertEquals(listOf(1L, 4L, 3L, 2L), cardIds(act))
        assertEquals("장보기 목록", text(act, "memo_card_title_1").text.toString())
        assertEquals("우유 2개  ·  계란 한 판  ·  바나나", text(act, "memo_card_body_1").text.toString())
        assertNotNull(findTag(decor(act), "memo_pin_badge_1"))
        assertNull(findTag(decor(act), "memo_pin_badge_2"))
        assertTrue(text(act, "memo_card_color_1").text.toString().contains("노랑"))
        assertTrue(text(act, "memo_card_color_2").text.toString().contains("빨강"))
        assertTrue(text(act, "memo_card_color_3").text.toString().contains("초록"))
        assertTrue(text(act, "memo_card_date_1").text.toString().isNotBlank())
        // 컬러 라벨 띠는 테마의 컬러 라벨 색으로 칠해진다
        val stripe = findTag(decor(act), "memo_stripe_1")!!
        assertEquals(act.palette().labelColors[1], (stripe.background as ColorDrawable).color)
        // 큰 카드 글씨 — 기본 24sp 가 실제 픽셀 크기로 반영된다
        assertEquals(act.dpf(24f), text(act, "memo_card_body_1").textSize, 1.0f)
    }

    @Test
    fun search_filtersCardsByTitleAndBody_andShowsEmptyMessage() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        val search = findTag(decor(act), "search_input") as EditText

        search.setText("예약")
        idle()
        assertEquals(listOf(2L), cardIds(act))

        search.setText("우유")
        idle()
        assertEquals(listOf(1L), cardIds(act))

        search.setText("없는 단어")
        idle()
        assertTrue(cardIds(act).isEmpty())
        assertNotNull(findTag(decor(act), "search_empty"))

        search.setText("")
        idle()
        assertEquals(4, cardIds(act).size)
    }

    @Test
    fun filterChips_filterByPinnedAndTenColorLabels() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        layoutActivity(act)
        // 컬러 라벨 필터는 10색 모두 있다
        for (i in 0 until AppThemes.LABEL_COUNT) assertNotNull(findTag(decor(act), "filter_c$i"))

        clickTag(decor(act), "filter_pinned")
        assertEquals(listOf(1L), cardIds(act))
        clickTag(decor(act), "filter_c3")
        assertEquals(listOf(2L), cardIds(act))
        clickTag(decor(act), "filter_c2")
        assertEquals(listOf(3L), cardIds(act))
        clickTag(decor(act), "filter_c4")
        assertEquals(listOf(4L), cardIds(act))
        clickTag(decor(act), "filter_c0")
        assertTrue(cardIds(act).isEmpty())
        assertNotNull(findTag(decor(act), "search_empty"))
        clickTag(decor(act), "filter_all")
        assertEquals(4, cardIds(act).size)

        // 선택한 칩은 강조색으로 표시된다
        val chip = findTag(decor(act), "filter_all") as TextView
        assertEquals(act.palette().onAccent, chip.currentTextColor)
    }

    @Test
    fun filterChips_allTenColors_matchTheirOwnMemos() {
        val store = MemoStore(appContext())
        store.clear()
        val now = AppClock.nowMillis()
        for (c in 0 until AppThemes.LABEL_COUNT) {
            store.save(
                Memo(
                    title = "색상 $c", body = "본문 $c", color = c,
                    createdAt = now - (AppThemes.LABEL_COUNT - c) * 1000L,
                    updatedAt = now - (AppThemes.LABEL_COUNT - c) * 1000L,
                )
            )
        }
        val act = launchMain()
        layoutActivity(act)
        assertEquals(AppThemes.LABEL_COUNT, cardIds(act).size)
        for (c in 0 until AppThemes.LABEL_COUNT) {
            clickTag(decor(act), "filter_c$c")
            assertEquals("filter_c$c", listOf((c + 1).toLong()), cardIds(act))
            // 카드의 컬러 라벨 이름이 그 색 이름과 같다
            val name = text(act, "memo_card_color_${c + 1}").text.toString()
            assertTrue("$name", name.contains(appContext().getString(AppThemes.labelNameRes(c))))
        }
        clickTag(decor(act), "filter_all")
        assertEquals(AppThemes.LABEL_COUNT, cardIds(act).size)
    }

    @Test
    fun cardClick_opensMemoInEditor() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        clickTag(decor(act), "memo_card_2")
        assertEquals(MainActivity.TAB_EDITOR, act.tab)
        assertEquals(2L, act.activeMemoId)
        assertEquals("병원 예약", (findTag(decor(act), "editor_title_input") as EditText).text.toString())
        assertEquals(
            "12월 30일 오전 10시\n정형외과 3층",
            (findTag(decor(act), "editor_body_input") as EditText).text.toString(),
        )
        assertEquals("메모 편집", text(act, "editor_heading").text.toString())
    }

    @Test
    fun cardActions_copy_share_deleteWithConfirm() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        layoutActivity(act)

        clickTag(decor(act), "card_copy_2")
        val cm = act.getSystemService(ClipboardManager::class.java)
        assertEquals("병원 예약\n12월 30일 오전 10시\n정형외과 3층", cm.primaryClip?.getItemAt(0)?.text.toString())
        assertEquals("복사했어요", ShadowToast.getTextOfLatestToast())

        clickTag(decor(act), "card_share_2")
        val chooser = shadowOf(act).nextStartedActivity
        assertNotNull(chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("text/plain", send.type)
        assertEquals("병원 예약\n12월 30일 오전 10시\n정형외과 3층", send.getStringExtra(Intent.EXTRA_TEXT))

        // 삭제 → 확인 창 → 취소하면 그대로
        clickTag(decor(act), "card_delete_2")
        val dialog1 = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog1.isShowing)
        dialog1.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        idle()
        assertEquals(4, MemoStore(appContext()).all().size)

        // 다시 삭제 → 확인 → 지워지고 목록 갱신
        clickTag(decor(act), "card_delete_2")
        val dialog2 = ShadowDialog.getLatestDialog() as AlertDialog
        dialog2.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
        assertNull(MemoStore(appContext()).get(2L))
        assertEquals(listOf(1L, 4L, 3L), cardIds(act))
        assertEquals("메모를 삭제했어요", ShadowToast.getTextOfLatestToast())
    }

    // ───────────── 편집기: 가-/가+ 실시간 글자 크기 ─────────────

    @Test
    fun editor_fontSizeButtons_changeTextLiveWithin18to44_andPersist() {
        val act = launchMain()
        openNewEditor(act)
        layoutActivity(act)
        val body = findTag(decor(act), "editor_body_input") as EditText
        val title = findTag(decor(act), "editor_title_input") as EditText
        assertEquals("24sp", text(act, "editor_font_value").text.toString())
        assertEquals(act.dpf(24f), body.textSize, 1.0f)

        clickTag(decor(act), "btn_font_plus")
        assertEquals(26, act.settings.fontSizeSp)
        assertEquals("26sp", text(act, "editor_font_value").text.toString())
        assertEquals(act.dpf(26f), body.textSize, 1.0f)
        assertEquals(act.dpf(26f), title.textSize, 1.0f)

        clickTag(decor(act), "btn_font_minus")
        clickTag(decor(act), "btn_font_minus")
        assertEquals(22, act.settings.fontSizeSp)
        assertEquals(act.dpf(22f), body.textSize, 1.0f)
        assertEquals(22, SettingsStore(appContext()).load().fontSizeSp)

        // 위쪽 한계 44sp
        repeat(20) { clickTag(decor(act), "btn_font_plus") }
        assertEquals(44, act.settings.fontSizeSp)
        assertEquals("44sp", text(act, "editor_font_value").text.toString())
        assertEquals(act.dpf(44f), body.textSize, 1.0f)

        // 아래쪽 한계 18sp
        repeat(20) { clickTag(decor(act), "btn_font_minus") }
        assertEquals(18, act.settings.fontSizeSp)
        assertEquals("18sp", text(act, "editor_font_value").text.toString())
        assertEquals(act.dpf(18f), body.textSize, 1.0f)
    }

    @Test
    fun settings_fontSizeCard_changesDefaultSizeAndPreview() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        layoutActivity(act)
        assertEquals("24sp", text(act, "font_size_value").text.toString())
        assertEquals(act.dpf(24f), text(act, "font_preview").textSize, 1.0f)

        clickTag(decor(act), "font_size_plus")
        assertEquals(26, act.settings.fontSizeSp)
        assertEquals("26sp", text(act, "font_size_value").text.toString())
        assertEquals(act.dpf(26f), text(act, "font_preview").textSize, 1.0f)
        clickTag(decor(act), "font_size_minus")
        assertEquals(24, act.settings.fontSizeSp)
        assertEquals(24, SettingsStore(appContext()).load().fontSizeSp)
    }

    // ───────────── 편집기: 체크리스트 ─────────────

    @Test
    fun editor_checklistMode_convertsTogglesChecksAddsAndConvertsBack() {
        val act = launchMain()
        openNewEditor(act)
        (findTag(decor(act), "editor_body_input") as EditText).setText("우유 사기\n빵 사기")
        advanceAutosave()

        clickTag(decor(act), "btn_checklist")
        layoutActivity(act)
        assertEquals("[ ] 우유 사기\n[ ] 빵 사기", act.editorDraft!!.body)
        assertTrue(act.editorDraft!!.checklist)
        assertEquals(View.GONE, findTag(decor(act), "editor_body_input")!!.visibility)
        assertEquals(View.VISIBLE, findTag(decor(act), "checklist_panel")!!.visibility)
        assertEquals("우유 사기", (findTag(decor(act), "checklist_text_0") as TextView).text.toString())

        // 첫 항목 체크
        val cb0 = findTag(decor(act), "checklist_check_0") as CheckBox
        assertFalse(cb0.isChecked)
        cb0.performClick()
        idle()
        assertEquals("[x] 우유 사기\n[ ] 빵 사기", act.editorDraft!!.body)
        assertEquals("[x] 우유 사기\n[ ] 빵 사기", MemoStore(appContext()).get(1L)!!.body)

        // 항목 추가
        (findTag(decor(act), "checklist_add_input") as EditText).setText("약 먹기")
        clickTag(decor(act), "btn_checklist_add")
        assertEquals("[x] 우유 사기\n[ ] 빵 사기\n[ ] 약 먹기", act.editorDraft!!.body)
        assertEquals("", (findTag(decor(act), "checklist_add_input") as EditText).text.toString())
        assertEquals(3, MemoLogic.checklistItems(act.editorDraft!!.body).size)

        // 체크리스트 끄면 접두사가 벗겨진 본문으로 돌아간다
        clickTag(decor(act), "btn_checklist")
        assertFalse(act.editorDraft!!.checklist)
        assertEquals("우유 사기\n빵 사기\n약 먹기", act.editorDraft!!.body)
        assertEquals(View.VISIBLE, findTag(decor(act), "editor_body_input")!!.visibility)
        assertEquals("우유 사기\n빵 사기\n약 먹기", (findTag(decor(act), "editor_body_input") as EditText).text.toString())
    }

    // ───────────── 편집기: 고정 · 컬러 라벨 ─────────────

    @Test
    fun editor_pinAndColor_areSavedAndShownInList() {
        val act = launchMain()
        openNewEditor(act)
        (findTag(decor(act), "editor_title_input") as EditText).setText("핀 메모")
        (findTag(decor(act), "editor_body_input") as EditText).setText("본문")
        advanceAutosave()

        clickTag(decor(act), "btn_pin")
        assertTrue(act.editorDraft!!.pinned)
        assertTrue(MemoStore(appContext()).get(1L)!!.pinned)
        assertTrue(text(act, "btn_pin").text.toString().startsWith("★"))

        layoutActivity(act)
        clickTag(decor(act), "color_chip_3")
        assertEquals(3, act.editorDraft!!.color)
        assertEquals(3, MemoStore(appContext()).get(1L)!!.color)
        assertEquals("✓", (findTag(decor(act), "color_chip_3") as TextView).text.toString())
        assertEquals("", (findTag(decor(act), "color_chip_0") as TextView).text.toString())

        clickTag(decor(act), "tab_notes")
        assertNotNull(findTag(decor(act), "memo_pin_badge_1"))
        assertTrue(text(act, "memo_card_color_1").text.toString().contains("빨강"))
    }

    @Test
    fun editor_colorSelector_showsTenColorsInTwoRowsOfFive_withNamesAndCheckMark() {
        val act = launchMain()
        openNewEditor(act)
        layoutActivity(act)
        val grid = findTag(decor(act), "editor_colors")
        assertNotNull(grid)
        val row0 = findTag(decor(act), "editor_color_row_0") as ViewGroup
        val row1 = findTag(decor(act), "editor_color_row_1") as ViewGroup
        assertEquals(5, row0.childCount)
        assertEquals(5, row1.childCount)

        val names = ArrayList<String>()
        for (i in 0 until AppThemes.LABEL_COUNT) {
            val chip = findTag(decor(act), "color_chip_$i") as TextView
            // 52dp 정원 터치 영역
            assertEquals(act.dp(52f), chip.width)
            assertEquals(act.dp(52f), chip.height)
            names.add(chip.contentDescription.toString())
            assertEquals(if (i == 0) "✓" else "", chip.text.toString())
        }
        // 10색 이름은 모두 서로 다르고 비어 있지 않다
        assertEquals(AppThemes.LABEL_COUNT, names.distinct().size)
        assertTrue(names.none { it.isBlank() })
        assertTrue(names.containsAll(listOf("파랑", "노랑", "초록", "빨강", "보라", "분홍", "주황", "민트", "회색", "갈색")))

        // 마지막 색(9)을 고르면 ✓ 가 그 칸으로 옮긴다
        clickTag(decor(act), "color_chip_9")
        assertEquals(9, act.editorDraft!!.color)
        assertEquals("✓", (findTag(decor(act), "color_chip_9") as TextView).text.toString())
        assertEquals("", (findTag(decor(act), "color_chip_0") as TextView).text.toString())
        val selBg = (findTag(decor(act), "color_chip_9")!!.background as android.graphics.drawable.GradientDrawable)
        assertNotNull(selBg)
    }

    @Test
    fun allTenColors_saveReopenAndShowOnCards_stripeAndLabel() {
        val act = launchMain()
        val palette = act.palette()
        for (c in 0 until AppThemes.LABEL_COUNT) {
            clickTag(decor(act), "tab_new")
            (findTag(decor(act), "editor_title_input") as EditText).setText("색상 메모 $c")
            (findTag(decor(act), "editor_body_input") as EditText).setText("본문 $c")
            layoutActivity(act)
            clickTag(decor(act), "color_chip_$c")
            assertEquals(c, act.editorDraft!!.color)
            val savedId = act.activeMemoId!!
            assertEquals(c, MemoStore(appContext()).get(savedId)!!.color)
            // ✓ 표시는 고른 색 한 곳에만
            for (i in 0 until AppThemes.LABEL_COUNT) {
                val t = (findTag(decor(act), "color_chip_$i") as TextView).text.toString()
                assertEquals("chip $i when color $c", if (i == c) "✓" else "", t)
            }

            // 목록 카드 — 띠 색·라벨 이름이 그 색과 일치
            clickTag(decor(act), "tab_notes")
            layoutActivity(act)
            val stripe = findTag(decor(act), "memo_stripe_$savedId")!!
            assertEquals(palette.labelColors[c], (stripe.background as ColorDrawable).color)
            val label = text(act, "memo_card_color_$savedId").text.toString()
            assertTrue("$label", label.contains(appContext().getString(AppThemes.labelNameRes(c))))

            // 카드를 다시 열어도 그 색이 그대로 선택되어 있다
            clickTag(decor(act), "memo_card_$savedId")
            layoutActivity(act)
            assertEquals(c, act.editorDraft!!.color)
            assertEquals("✓", (findTag(decor(act), "color_chip_$c") as TextView).text.toString())
        }
        assertEquals(AppThemes.LABEL_COUNT, MemoStore(appContext()).all().size)
    }

    @Test
    fun allTenColors_surviveAppRelaunch() {
        val first = launchMain()
        clickTag(decor(first), "tab_new")
        (findTag(decor(first), "editor_title_input") as EditText).setText("다시 열어도")
        (findTag(decor(first), "editor_body_input") as EditText).setText("갈색 메모")
        layoutActivity(first)
        clickTag(decor(first), "color_chip_9")
        assertEquals(9, MemoStore(appContext()).get(1L)!!.color)
        first.finish()
        idle()

        // 앱을 새로 연 것처럼 다시 실행 — 저장된 9번 색이 그대로 남아 있다
        val second = launchMain()
        layoutActivity(second)
        assertEquals(9, MemoStore(appContext()).get(1L)!!.color)
        assertEquals(
            second.palette().labelColors[9],
            ((findTag(decor(second), "memo_stripe_1")!!.background) as ColorDrawable).color,
        )
        clickTag(decor(second), "memo_card_1")
        layoutActivity(second)
        assertEquals(9, second.editorDraft!!.color)
        assertEquals("✓", (findTag(decor(second), "color_chip_9") as TextView).text.toString())
    }

    // ───────────── 편집기: 음성 받아쓰기 ─────────────

    @Test
    fun editor_dictation_startsRecognizerIntent_andAppendsSpokenText() {
        val act = launchMain()
        openNewEditor(act)
        (findTag(decor(act), "editor_body_input") as EditText).setText("오늘 일정")
        advanceAutosave()

        clickTag(decor(act), "btn_dictate")
        val req = shadowOf(act).nextStartedActivityForResult
        assertNotNull(req)
        val intent = req.intent
        assertEquals(RecognizerIntent.ACTION_RECOGNIZE_SPEECH, intent.action)
        assertEquals(
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL),
        )
        assertEquals(Locale.KOREAN.toLanguageTag(), intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
        assertEquals("말씀하세요", intent.getStringExtra(RecognizerIntent.EXTRA_PROMPT))
        assertEquals(MainActivity.REQ_SPEECH, req.requestCode)

        val result = Intent().putStringArrayListExtra(
            RecognizerIntent.EXTRA_RESULTS, arrayListOf("오후 세 시에 치과")
        )
        shadowOf(act).receiveResult(intent, Activity.RESULT_OK, result)
        idle()
        advanceAutosave()
        assertEquals("오늘 일정 오후 세 시에 치과", act.editorDraft!!.body)
        assertEquals("오늘 일정 오후 세 시에 치과", (findTag(decor(act), "editor_body_input") as EditText).text.toString())
        assertEquals("오늘 일정 오후 세 시에 치과", MemoStore(appContext()).get(1L)!!.body)

        // 취소(RESULT_CANCELED)는 아무것도 바꾸지 않는다
        clickTag(decor(act), "btn_dictate")
        val req2 = shadowOf(act).nextStartedActivityForResult
        shadowOf(act).receiveResult(req2.intent, Activity.RESULT_CANCELED, null)
        idle()
        assertEquals("오늘 일정 오후 세 시에 치과", act.editorDraft!!.body)
    }

    // ───────────── 편집기: 소리 내어 읽기 (TTS) ─────────────

    @Test
    fun editor_readAloud_speaksTitleAndPlainBody_andEmptyMemoShowsToast() {
        val act = launchMain()
        openNewEditor(act)
        // 빈 메모는 안내만
        clickTag(decor(act), "btn_read")
        assertEquals("읽을 메모 내용이 없어요", ShadowToast.getTextOfLatestToast())

        (findTag(decor(act), "editor_title_input") as EditText).setText("제목")
        (findTag(decor(act), "editor_body_input") as EditText).setText("[ ] 우유 사기\n[x] 빵 사기")
        advanceAutosave()

        var spoken: String? = null
        var locale: Locale? = null
        act.ttsDelegate = { s, l ->
            spoken = s
            locale = l
        }
        clickTag(decor(act), "btn_read")
        assertEquals("제목. 우유 사기\n빵 사기", spoken)
        assertEquals(Locale.KOREAN, locale)

        // 영어 앱 언어에서는 영어 로케일로 읽는다
        SettingsStore(appContext()).save(MemoSettings(language = "en"))
        val en = launchMain()
        clickTag(decor(en), "memo_card_1")
        en.ttsDelegate = { s, l ->
            spoken = s
            locale = l
        }
        clickTag(decor(en), "btn_read")
        assertEquals("제목. 우유 사기\n빵 사기", spoken)
        assertEquals(Locale.US, locale)
    }

    // ───────────── 편집기: 복사 · 공유 · 삭제 ─────────────

    @Test
    fun editor_copyShareDelete_andDeleteReturnsToList() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        clickTag(decor(act), "memo_card_4")

        clickTag(decor(act), "btn_editor_copy")
        val cm = act.getSystemService(ClipboardManager::class.java)
        assertEquals("오늘의 한 줄\n천천히 가도 괜찮아요.", cm.primaryClip?.getItemAt(0)?.text.toString())
        assertEquals("복사했어요", ShadowToast.getTextOfLatestToast())

        clickTag(decor(act), "btn_editor_share")
        val chooser = shadowOf(act).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals("오늘의 한 줄\n천천히 가도 괜찮아요.", send.getStringExtra(Intent.EXTRA_TEXT))

        clickTag(decor(act), "btn_editor_delete")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
        assertNull(MemoStore(appContext()).get(4L))
        assertEquals(MainActivity.TAB_NOTES, act.tab)
        assertNotNull(findTag(decor(act), "notes_screen"))
        assertEquals(listOf(1L, 3L, 2L), cardIds(act))
        assertEquals("메모를 삭제했어요", ShadowToast.getTextOfLatestToast())
    }

    // ───────────── 탭 · 새 메모 · 뒤로 가기 ─────────────

    @Test
    fun bottomTabs_switchBetweenNotesEditorSettings_andNewTabStartsFreshNote() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        assertNotNull(findTag(decor(act), "notes_screen"))

        clickTag(decor(act), "memo_card_2")
        assertEquals(MainActivity.TAB_EDITOR, act.tab)
        // 편집 중에 아래 ‘새 메모’ 탭을 누르면 먼저 저장하고 빈 새 메모를 연다
        (findTag(decor(act), "editor_body_input") as EditText).setText("12월 30일 오전 10시\n정형외과 3층\n보험증 지참")
        clickTag(decor(act), "tab_new")
        assertEquals(MainActivity.TAB_EDITOR, act.tab)
        assertNull(act.activeMemoId)
        assertEquals("새 메모", text(act, "editor_heading").text.toString())
        assertEquals("", (findTag(decor(act), "editor_body_input") as EditText).text.toString())
        assertTrue(MemoStore(appContext()).get(2L)!!.body.contains("보험증 지참"))

        clickTag(decor(act), "tab_settings")
        assertEquals(MainActivity.TAB_SETTINGS, act.tab)
        assertNotNull(findTag(decor(act), "settings_screen"))
        assertEquals("v1.0.2", text(act, "app_version").text.toString())

        clickTag(decor(act), "tab_notes")
        assertEquals(MainActivity.TAB_NOTES, act.tab)
        assertNotNull(findTag(decor(act), "notes_screen"))
    }

    @Test
    fun backPress_editorThenSettingsThenFinish() {
        val act = launchMain()
        openNewEditor(act)
        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertEquals(MainActivity.TAB_NOTES, act.tab)
        assertFalse(act.isFinishing)

        clickTag(decor(act), "tab_settings")
        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertEquals(MainActivity.TAB_NOTES, act.tab)
        assertFalse(act.isFinishing)

        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertTrue(act.isFinishing)
    }

    // ───────────── 배너 비겹침 3단 구조 ─────────────

    @Test
    fun bannerSlot_layoutDoesNotOverlapBodyOrTabBar_onEveryTab() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        layoutActivity(act)
        val root = act.root
        assertEquals(3, root.childCount)
        assertEquals("page_host", root.getChildAt(0).tag)
        assertEquals("banner_slot", root.getChildAt(1).tag)
        assertEquals("tab_bar", root.getChildAt(2).tag)

        // 배너 로드 전(GONE) — 높이 0, 본문이 탭바 직전까지 차지
        assertEquals(View.GONE, act.bannerSlot.visibility)
        assertEquals(0, act.bannerSlot.height)
        assertTrue(act.pageHost.bottom <= act.tabBar.top)
        assertTrue(act.tabBar.bottom <= 1920)
        val pageHeightWithoutBanner = act.pageHost.height

        // 모의 배너(60dp)가 뜨면 그만큼 본문이 줄고, 아무것도 가리지 않는다
        act.showMockBanner(60)
        layoutActivity(act)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        val bannerHeight = act.bannerSlot.height
        assertTrue("bannerHeight=$bannerHeight", bannerHeight >= act.dp(60f))
        assertEquals(act.pageHost.bottom, act.bannerSlot.top)
        assertTrue(act.bannerSlot.bottom <= act.tabBar.top)
        assertEquals(act.bannerSlot.bottom + act.dp(6f), act.tabBar.top)
        assertEquals(pageHeightWithoutBanner - bannerHeight, act.pageHost.height)

        // 모든 탭에서 본문(헤더)이 배너 위에 있다
        fun checkTab() {
            layoutActivity(act)
            assertEquals(act.pageHost.bottom, act.bannerSlot.top)
            assertTrue(act.bannerSlot.bottom <= act.tabBar.top)
            val anchorTag = when (act.tab) {
                MainActivity.TAB_NOTES -> "header_title"
                MainActivity.TAB_EDITOR -> "editor_heading"
                else -> "settings_title"
            }
            val anchor = findTag(decor(act), anchorTag)!!
            assertTrue("$anchorTag bottom=${anchor.bottom} banner top=${act.bannerSlot.top}", anchor.bottom <= act.bannerSlot.top)
            assertTrue(act.pageHost.top <= anchor.top)
        }
        checkTab()
        clickTag(decor(act), "tab_new")
        checkTab()
        clickTag(decor(act), "tab_settings")
        checkTab()
        clickTag(decor(act), "tab_notes")
        checkTab()
        // 탭바 터치 높이는 52dp 이상 유지
        for (tag in listOf("tab_notes", "tab_new", "tab_settings")) {
            assertEquals(act.dp(52f), findTag(decor(act), tag)!!.height)
        }
    }

    // ───────────── 테마 3종 · 줄 간격 ─────────────

    @Test
    fun themeSelection_appliesToChromeAndScreens_forAllThreeThemes() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        clickTag(decor(act), "tab_settings")

        for (theme in AppThemes.ALL) {
            clickTag(decor(act), "tab_settings")
            val chipTag = when (theme.id) {
                AppThemes.DARK -> "theme_dark"
                AppThemes.HIGH_CONTRAST -> "theme_high_contrast"
                else -> "theme_light"
            }
            clickTag(decor(act), chipTag)
            assertEquals(theme.id, act.settings.themeId)
            assertEquals(theme.id, act.palette().id)
            assertEquals(theme.bg, (act.root.background as ColorDrawable).color)
            assertEquals(theme.bg, (act.pageHost.background as ColorDrawable).color)
            val screen = findTag(decor(act), "settings_screen")!!
            assertEquals(theme.bg, (screen.background as ColorDrawable).color)

            clickTag(decor(act), "tab_notes")
            val card = findTag(decor(act), "memo_card_1")!!
            assertNotNull(card.background)
            assertEquals(theme.text, text(act, "memo_card_title_1").currentTextColor)
            assertEquals(theme.bgAlt, (act.bannerSlot.background as ColorDrawable).color)
            assertTrue(theme.text != theme.bg)
        }
        // 마지막 선택(고대비 노랑)이 저장되어 새 실행에서도 유지된다
        assertEquals(AppThemes.HIGH_CONTRAST, SettingsStore(appContext()).load().themeId)

        // 고대비 노랑 — 검정 바탕에 노랑 글씨
        assertEquals(Color.BLACK, (act.root.background as ColorDrawable).color)
        assertEquals(0xFFFFE600.toInt(), act.palette().text)
    }

    @Test
    fun lineSpacingStep_changesEditorLineSpacingAndPersists() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "line_2")
        assertEquals(2, act.settings.lineSpacingStep)
        assertEquals(2, SettingsStore(appContext()).load().lineSpacingStep)

        openNewEditor(act)
        layoutActivity(act)
        val body = findTag(decor(act), "editor_body_input") as EditText
        assertEquals(SettingsStore.lineSpacingMultiplier(2), body.lineSpacingMultiplier, 0.001f)

        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "line_1")
        clickTag(decor(act), "tab_new")
        layoutActivity(act)
        val body2 = findTag(decor(act), "editor_body_input") as EditText
        assertEquals(SettingsStore.lineSpacingMultiplier(1), body2.lineSpacingMultiplier, 0.001f)
        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "line_0")
        assertEquals(0, SettingsStore(appContext()).load().lineSpacingStep)
    }

    // ───────────── 문의하기 · 앱 정보 ─────────────

    @Test
    fun infoDialog_fromSettings_showsContactDetailsAndActions() {
        val act = launchMain()
        // 가이드 15번 — 헤더 ⓘ 버튼은 없다. 문의하기 · 앱 정보는 설정 탭에서만 연다.
        assertNull("헤더 ⓘ 버튼 없음", findTag(decor(act), "btn_info_header"))
        clickTag(decor(act), "tab_settings")
        assertNotNull(findTag(decor(act), "btn_contact_info"))
        assertNotNull(findTag(decor(act), "btn_privacy_policy"))
        clickTag(decor(act), "btn_contact_info")
        idle()
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        val dRoot = dialog.window!!.decorView
        assertEquals("psdus", (findTag(dRoot, "info_operator") as TextView).text.toString())
        assertEquals("psdus0331@gmail.com", (findTag(dRoot, "info_email") as TextView).text.toString())
        assertNotNull(findTag(dRoot, "btn_info_contact_page"))
        assertNotNull(findTag(dRoot, "btn_info_privacy"))
        assertNotNull(findTag(dRoot, "btn_info_email"))
        assertNotNull(findTag(dRoot, "btn_info_copy"))
        assertTrue((findTag(dRoot, "info_app_line") as TextView).text.toString().contains("초간단 큰글씨메모장"))

        // 이메일 복사
        clickTag(dRoot, "btn_info_copy")
        val cm = act.getSystemService(ClipboardManager::class.java)
        assertEquals("psdus0331@gmail.com", cm.primaryClip?.getItemAt(0)?.text.toString())
        assertEquals("이메일 주소를 복사했어요", ShadowToast.getTextOfLatestToast())

        // 메일 보내기 → mailto 인텐트
        clickTag(dRoot, "btn_info_email")
        val started = shadowOf(act).nextStartedActivity
        assertNotNull(started)
        assertEquals(Intent.ACTION_SENDTO, started.action)
        assertEquals("mailto:psdus0331@gmail.com", started.data.toString())
        dialog.dismiss()

        // 개인정보처리방침 → URL 열기 인텐트
        clickTag(decor(act), "btn_privacy_policy")
        val urlIntent = shadowOf(act).nextStartedActivity
        assertNotNull(urlIntent)
    }

    // ───────────── 접근성: 모든 버튼 52dp 이상 ─────────────

    @Test
    fun buttons_meetMinimum52dpTouchHeight_onEveryTab() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        layoutActivity(act)
        val min = act.dp(52f)
        fun assertMin(tags: List<String>) {
            for (tag in tags) {
                val v = findTag(decor(act), tag) ?: error("missing $tag")
                assertTrue("$tag height=${v.height}", v.height >= min)
                assertTrue("$tag width=${v.width}", v.width >= min)
            }
        }
        assertMin(
            listOf(
                "search_input", "filter_all", "filter_pinned",
                "filter_c0", "filter_c1", "filter_c2", "filter_c3", "filter_c4",
                "filter_c5", "filter_c6", "filter_c7", "filter_c8", "filter_c9",
                "card_copy_1", "card_share_1", "card_delete_1",
                "tab_notes", "tab_new", "tab_settings",
            )
        )

        // 빈 목록의 ‘새 메모 쓰기’ 버튼
        clearPrefs()
        val empty = launchMain()
        layoutActivity(empty)
        val write = findTag(decor(empty), "btn_empty_new")!!
        assertTrue(write.height >= empty.dp(52f))
        assertTrue(write.width >= empty.dp(52f))

        clickTag(decor(act), "tab_new")
        layoutActivity(act)
        assertMin(
            listOf(
                "btn_font_minus", "btn_font_plus", "btn_dictate", "btn_read", "btn_checklist", "btn_pin",
                "color_chip_0", "color_chip_1", "color_chip_2", "color_chip_3", "color_chip_4",
                "color_chip_5", "color_chip_6", "color_chip_7", "color_chip_8", "color_chip_9",
                "btn_editor_copy", "btn_editor_share", "btn_editor_delete",
                "tab_notes", "tab_new", "tab_settings",
            )
        )

        clickTag(decor(act), "tab_settings")
        layoutActivity(act)
        assertMin(
            listOf(
                "btn_share_app", "btn_dev_apps",
                "font_size_minus", "font_size_plus", "theme_light", "theme_dark", "theme_high_contrast",
                "line_0", "line_1", "line_2", "btn_language", "btn_contact_info", "btn_privacy_policy",
            )
        )
    }

    @Test
    fun languageDialog_listsSystemAndTenLanguages() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "btn_language")
        idle()
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        val list = dialog.listView
        assertNotNull(list)
        assertEquals(11, list.adapter.count)
        assertEquals("시스템 기본", list.adapter.getItem(0))
        assertEquals("한국어", list.adapter.getItem(1))
        assertEquals("English", list.adapter.getItem(2))
        assertEquals("Tiếng Việt", list.adapter.getItem(10))
        dialog.dismiss()
    }
}
