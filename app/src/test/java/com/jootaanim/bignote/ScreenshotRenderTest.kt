package com.jootaanim.bignote

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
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
 * 저장 위치: downloads/big-note-store-v1.0.1/screenshots/
 *  01_notes_light.png · 02_editor_light.png · 03_checklist_dark.png · 04_settings_light.png (광고 없음)
 * 그리고 downloads/big-note-store-v1.0.1/ 에 인앱 결제 스크린샷:
 *  remove_ads.png (구매 전 — 광고 제거 · ₩2,900 + 구매 복원) · ad_removed.png (구매 완료 — 광고 제거 완료 ✓ 배지)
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
                File("/workspace/downloads/big-note-store-v1.0.1/screenshots")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    private val outDirV101: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/big-note-store-v1.0.1")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots-v1.0.1"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots-v1.0.1").apply { mkdirs() }
        }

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

    private fun save(bmp: Bitmap, name: String): File = saveIn(outDir, bmp, name)

    private fun saveIn(dir: File, bmp: Bitmap, name: String): File {
        val file = File(dir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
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

    @Test
    fun renderStoreScreens() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()
        idle()

        // 01 — 라이트 테마 메모 목록 (핀 고정 카드 + 컬러 라벨 4장)
        save(captureBitmap(act), "01_notes_light.png")

        // 02 — 라이트 테마 편집기 (큰 글씨 본문 + 가-/가+ 도구)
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

        // 04 — 다시 라이트 테마로 되돌리고 설정 화면
        clickTag(act, "tab_settings")
        clickTag(act, "theme_light")
        save(captureBitmap(act), "04_settings_light.png")
    }

    /** v1.0.1 인앱 결제 스크린샷 2장 — 구매 전 '광고 제거' 카드와 구매 완료 '광고 제거 완료 ✓' 배지. */
    @Test
    fun renderRemoveAdsScreens() {
        clearPrefs()
        val act = launchMain()
        clickTag(act, "tab_settings")
        layoutFull(act)
        // Play 연결 + 실시간 가격(₩2,900) 상태
        BillingManager.latestForTest?.simulateConnectedForTest("₩2,900")
        idle()
        saveIn(outDirV101, captureBitmap(act), "remove_ads.png")

        // 구매 완료 — '광고 제거 완료 ✓' 배지 + 가격 버튼 숨김
        val json = "{\"orderId\":\"GPA.0000-0000-0000-00000\",\"packageName\":\"com.jootaanim.bignote\"," +
            "\"productId\":\"remove_ads\",\"purchaseTime\":1767000000000,\"purchaseState\":0," +
            "\"purchaseToken\":\"tok-screenshot\",\"acknowledged\":false,\"quantity\":1}"
        val purchase = Purchase(json, "test-signature")
        val result = BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()
        BillingManager.latestForTest?.simulatePurchasesUpdatedForTest(result, listOf(purchase))
        idle()
        saveIn(outDirV101, captureBitmap(act), "ad_removed.png")
        act.finish()
    }
}
