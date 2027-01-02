package com.jootaanim.bignote

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Robolectric API 35 · 1080×1920(360×640dp xxhdpi) 환경에서 스토어용 스크린샷을 실제로 렌더해 PNG 로 저장한다.
 * 저장 위치: downloads/big-note-store-v1.0.2/screenshots/ (SCREENSHOT_OUT_DIR 환경 변수로 덮어쓸 수 있다)
 *  01_notes_light.png · 02_editor_light.png · 03_checklist_dark.png · 04_settings_light.png (광고 없음)
 * v1.0.2 검수용(가이드 13~16번 — 헤더 ⓘ 제거·설정 맨 위 공유 카드·깔끔한 설정):
 *  05_editor_colors_10.png (10색 선택기 2줄×5개) · 06_notes_10colors.png (10색 필터·카드 목록)
 *  07_notes_all10cards.png (10색 카드 전체를 한 장에 이어 붙인 긴 이미지)
 *  08_settings_top_v102.png (설정 탭 맨 위 — 앱 공유 · 더 보기 첫 카드)
 *  09_notes_header_no_info.png (헤더 ⓘ 버튼 제거된 메모 목록 상단)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/big-note-store-v1.0.2/screenshots")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    private val colorNames = listOf("파랑", "노랑", "초록", "빨강", "보라", "분홍", "주황", "민트", "회색", "갈색")

    @Before
    fun setUp() {
        clearPrefs()
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 10, 8, 42)
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle()
    }

    private fun captureBitmap(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        decor.draw(canvas)
        return bmp
    }

    private fun save(bmp: Bitmap, name: String): File {
        val file = File(outDir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    private fun saveAny(bmp: Bitmap, name: String): File {
        val file = File(outDir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    private fun clickTag(act: MainActivity, tag: String) {
        val v = findTag(act.window.decorView, tag) ?: error("view not found: $tag")
        v.performClick()
        idle()
    }

    /** 컬러 라벨 10색을 하나씩 쓴 메모 10건. */
    private fun seedTenColorMemos(now: Long) {
        val store = MemoStore(appContext())
        store.clear()
        for (c in 0 until AppThemes.LABEL_COUNT) {
            val name = colorNames[c]
            val t = now - (AppThemes.LABEL_COUNT - c) * 60_000L
            store.save(
                Memo(
                    title = "${name} 메모",
                    body = "${name} 색으로 표시한 큰 글씨 메모",
                    color = c,
                    createdAt = t,
                    updatedAt = t,
                )
            )
        }
    }

    @Test
    fun renderStoreScreens() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        idle()

        // 01 — 라이트 테마 메모 목록 (핀 고정 카드 + 컬러 라벨 4장)
        save(captureBitmap(act), "01_notes_light.png")

        // 02 — 라이트 테마 편집기 (큰 글씨 본문 + 가-/가+ 도구 + 컬러 라벨 10종 선택기)
        clickTag(act, "memo_card_1")
        save(captureBitmap(act), "02_editor_light.png")

        // 03 — 다크 테마 체크리스트 편집
        clickTag(act, "tab_settings")
        clickTag(act, "theme_dark")
        clickTag(act, "tab_notes")
        clickTag(act, "memo_card_3")
        val dark = captureBitmap(act)
        save(dark, "03_checklist_dark.png")
        // 다크 화면은 실제로 어두운 배경이어야 한다
        assertTrue(dark.getPixel(30, 900) == Color.rgb(0x0F, 0x11, 0x14) || dark.getPixel(1050, 900) == Color.rgb(0x0F, 0x11, 0x14))

        // 04 — 다시 라이트 테마로 되돌리고 설정 화면 (맨 위 앱 공유 · 더 보기 카드)
        clickTag(act, "tab_settings")
        clickTag(act, "theme_light")
        save(captureBitmap(act), "04_settings_light.png")
    }

    /** v1.0.2 검수용 — 설정 탭 맨 위(앱 공유 카드)와 헤더 ⓘ 가 사라진 메모 목록 첫 화면. */
    @Test
    fun renderV102Rule13To16Screens() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        idle()

        // 09 — 메모 목록: 헤더 오른쪽 ⓘ 버튼이 사라지고 제목만 남은 첫 화면
        save(captureBitmap(act), "09_notes_header_no_info.png")

        // 08 — 설정 탭 맨 위: 헤더 바로 아래 첫 카드에 ‘앱 공유하기’·‘개발자의 다른 앱 보기’
        clickTag(act, "tab_settings")
        save(captureBitmap(act), "08_settings_top_v102.png")
    }

    @Test
    fun renderTenColorLabelScreens() {
        seedTenColorMemos(AppClock.nowMillis())
        val act = launchMain()
        idle()

        // 06 — 10색 필터 칩과 다양한 색상의 메모 카드가 보이는 목록 화면
        val list = captureBitmap(act)
        save(list, "06_notes_10colors.png")

        // 07 — 10색 카드 전체를 한 장에 (스크롤 안 목록 컨테이너 전체를 그림)
        val listContainer = findTag(act.window.decorView, "memo_list")!!
        assertTrue("list container height=${listContainer.height}", listContainer.height > 1920)
        val full = Bitmap.createBitmap(listContainer.width, listContainer.height, Bitmap.Config.ARGB_8888)
        val fullCanvas = Canvas(full)
        fullCanvas.drawColor(Color.WHITE)
        listContainer.draw(fullCanvas)
        saveAny(full, "07_notes_all10cards.png")

        // 05 — 10색 선택기(2줄 × 5개)가 모두 보이는 편집 화면
        clickTag(act, "tab_new")
        layoutFull(act)
        // 두 번째 줄의 한 색(분홍, 5번)을 골라 ✓ 표시가 옮겨진 모습
        clickTag(act, "color_chip_5")
        save(captureBitmap(act), "05_editor_colors_10.png")
    }
}
