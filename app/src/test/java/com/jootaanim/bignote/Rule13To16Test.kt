package com.jootaanim.bignote

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.ads.RequestConfiguration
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
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.time.LocalDateTime
import java.util.Locale

/**
 * v1.0.2 — 가이드 13번 · 14번 · 15번 · 16번 일괄 적용 검증.
 *  · 13번: `MobileAds.initialize(...)` 직전에 `MobileAds.setRequestConfiguration(adRequestConfiguration())` —
 *          `MAX_AD_CONTENT_RATING_G` (18세 이상 성인 광고 제외)
 *  · 14번: 설정 탭 제일 위(헤더 바로 아래 첫 카드)에 ‘앱 공유하기’(ACTION_SEND) · ‘개발자의 다른 앱 보기’(ACTION_VIEW)
 *  · 15번: 모든 화면 헤더의 ⓘ(i) · 문의 버튼 제거 — 문의하기는 설정 탭의 ‘문의하기 · 앱 정보’ 행에서만 연다
 *  · 16번: 설정 헤더 부제 · 개인정보처리방침 URL 부제 등 불필요한 회색 부제 제거, 꼭 필요한 설명만 유지
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class Rule13To16Test {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val storeUrl = "https://play.google.com/store/apps/details?id=com.jootaanim.bignote"
    private val devPageUrl = "https://jootaanim.github.io/"

    @Before
    fun setUp() {
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 10, 8, 42)
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun decor(act: MainActivity): View = act.window.decorView

    private fun requireTag(act: MainActivity, tag: String): View =
        findTag(decor(act), tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(decor(act), out)
        return out
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    // ───────────── 가이드 13번: 18세 이상 성인 광고 제외 (G 등급 상한) ─────────────

    @Test
    fun rule13_adRequestConfiguration_isGOnly_andAppliedRightBeforeInitialize() {
        val act = launchMain()
        val config = act.adRequestConfiguration()
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, config.maxAdContentRating)
        assertEquals("G", config.maxAdContentRating)

        // MainActivity 소스 — setRequestConfiguration 이 MobileAds.initialize 보다 먼저(바로 직전) 호출된다.
        val src = File(projectRoot(), "app/src/main/java/com/jootaanim/bignote/MainActivity.kt")
            .readText(Charsets.UTF_8)
        val setIdx = src.indexOf("MobileAds.setRequestConfiguration(")
        val initIdx = src.indexOf("MobileAds.initialize(this)")
        assertTrue("setRequestConfiguration 호출이 있다", setIdx >= 0)
        assertTrue("MobileAds.initialize 호출이 있다", initIdx >= 0)
        assertTrue("setRequestConfiguration 이 initialize 직전에 호출된다", setIdx < initIdx)
        val between = src.substring(setIdx, initIdx)
        assertEquals(
            "setRequestConfiguration 인자는 곧바로 adRequestConfiguration() 이어야 한다",
            "adRequestConfiguration())",
            between.removePrefix("MobileAds.setRequestConfiguration(").trim(),
        )
        // adRequestConfiguration() 안에 G 등급 상한이 있다
        val fnStart = src.indexOf("internal fun adRequestConfiguration()")
        assertTrue(fnStart >= 0)
        val fnEnd = src.indexOf("private fun setupBanner()", fnStart)
        assertTrue(fnEnd > fnStart)
        val fnBody = src.substring(fnStart, fnEnd)
        assertTrue(fnBody.contains("MAX_AD_CONTENT_RATING_G"))
        assertTrue(fnBody.contains("setMaxAdContentRating"))
        assertFalse("PG 등 완화 등급 없음", fnBody.contains("MAX_AD_CONTENT_RATING_PG"))
    }

    // ───────────── 가이드 14번: 설정 제일 위 ‘앱 공유하기’ · ‘개발자의 다른 앱 보기’ ─────────────

    @Test
    fun rule14_shareAndMoreCard_isFirstCardRightUnderSettingsHeader() {
        val act = launchMain()
        clickTag(act, "tab_settings")

        val col = requireTag(act, "settings_screen") as ViewGroup
        // 맨 위: 설정 제목(헤더) → 바로 아래 첫 카드가 공유 · 더 보기 카드
        assertEquals("settings_title", col.getChildAt(0).tag)
        assertEquals("settings_share_more_card", col.getChildAt(1).tag)
        val cardTags = (0 until col.childCount)
            .mapNotNull { col.getChildAt(it).tag as? String }
            .filter { it.endsWith("_card") }
        assertEquals("맨 위 카드", "settings_share_more_card", cardTags.first())
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("settings_font_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("settings_theme_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("settings_language_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("settings_info_card"))

        // 카드 제목 바로 다음(인덱스 1)에 공유 행 — 회색 부제가 끼어들지 않는다
        val card = requireTag(act, "settings_share_more_card") as ViewGroup
        assertEquals("앱 공유 · 더 보기", (card.getChildAt(0) as TextView).text.toString())
        assertEquals("btn_share_app", card.getChildAt(1).tag)

        val share = requireTag(act, "btn_share_app") as ViewGroup
        val more = requireTag(act, "btn_dev_apps") as ViewGroup
        assertEquals("앱 공유하기", (share.getChildAt(0) as TextView).text.toString())
        assertEquals("개발자의 다른 앱 보기", (more.getChildAt(0) as TextView).text.toString())
        assertTrue(share.isClickable)
        assertTrue(more.isClickable)

        layoutActivity(act)
        assertTrue("공유 행 높이=${share.height}", share.height in act.dp(52f)..act.dp(60f))
        assertTrue("다른 앱 행 높이=${more.height}", more.height in act.dp(52f)..act.dp(60f))
    }

    @Test
    fun rule14_shareAppButton_opensSystemShareSheetWithNameTaglineAndStoreUrl() {
        val act = launchMain()
        clickTag(act, "tab_settings")
        assertNull("아직 아무 것도 열지 않았다", shadowOf(act).nextStartedActivity)

        clickTag(act, "btn_share_app")
        val chooser = shadowOf(act).nextStartedActivity
        assertNotNull("공유 시트가 열려야 한다", chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals("앱 공유하기", chooser.getStringExtra(Intent.EXTRA_TITLE))

        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull("공유 시트 안에 ACTION_SEND 가 들어 있다", send)
        assertEquals(Intent.ACTION_SEND, send!!.action)
        assertEquals("text/plain", send.type)
        assertEquals("초간단 큰글씨메모장", send.getStringExtra(Intent.EXTRA_SUBJECT))
        val tagline = appContext().getString(R.string.share_app_tagline)
        val text = send.getStringExtra(Intent.EXTRA_TEXT)
        assertEquals("초간단 큰글씨메모장\n$tagline\n$storeUrl", text)
        assertTrue(text!!.contains(storeUrl))
    }

    @Test
    fun rule14_devAppsButton_opensDeveloperPageWithActionView() {
        val act = launchMain()
        clickTag(act, "tab_settings")
        clickTag(act, "btn_dev_apps")

        val view = shadowOf(act).nextStartedActivity
        assertNotNull("개발자 페이지가 열려야 한다", view)
        assertEquals(Intent.ACTION_VIEW, view.action)
        assertEquals(devPageUrl, view.dataString)
    }

    @Test
    fun rule14_activityNotFound_isCaughtAndShownAsToast() {
        val act = launchMain()
        clickTag(act, "tab_settings")
        // 공유 시트/브라우저를 받을 앱이 하나도 없게 만든다 → startActivity 가 ActivityNotFoundException
        shadowOf(act.application).checkActivities(true)

        clickTag(act, "btn_share_app")
        assertEquals("공유할 앱을 찾을 수 없어요", ShadowToast.getTextOfLatestToast())

        clickTag(act, "btn_dev_apps")
        assertEquals("브라우저를 열 수 없어요", ShadowToast.getTextOfLatestToast())
        assertEquals("화면은 그대로 살아 있다", MainActivity.TAB_SETTINGS, act.tab)
    }

    @Test
    fun rule14_strings_allTenLocales_translatedAndFormatted() {
        val ko = localized("ko")
        assertEquals("앱 공유하기", ko.getString(R.string.btn_share_app))
        assertEquals("개발자의 다른 앱 보기", ko.getString(R.string.btn_dev_apps))
        assertEquals("앱 공유 · 더 보기", ko.getString(R.string.section_share_more))

        for (tag in locales) {
            val c = localized(tag)
            for (id in listOf(
                R.string.section_share_more, R.string.btn_share_app, R.string.btn_dev_apps,
                R.string.share_app_tagline, R.string.share_app_message, R.string.share_app_chooser_title,
                R.string.toast_share_app_failed,
            )) {
                assertTrue("non-blank $tag", c.getString(id).isNotBlank())
            }
            // 링크는 번역하지 않는다 — 모든 언어에서 같은 값
            assertEquals("play_store_url $tag", storeUrl, c.getString(R.string.play_store_url))
            assertEquals("dev_page_url $tag", devPageUrl, c.getString(R.string.dev_page_url))
            // 앱 이름·간단 소개·Play 스토어 링크 세 가지가 그대로 들어간 공유 문구
            val name = c.getString(R.string.app_name)
            val msg = c.getString(R.string.share_app_message, name, c.getString(R.string.share_app_tagline), storeUrl)
            assertEquals("$name\n${c.getString(R.string.share_app_tagline)}\n$storeUrl", msg)
            assertTrue("store url in message $tag", msg.contains(storeUrl))
            if (tag != "ko") {
                assertFalse("btn_share_app translated $tag", c.getString(R.string.btn_share_app) == "앱 공유하기")
                assertFalse("btn_dev_apps translated $tag", c.getString(R.string.btn_dev_apps) == "개발자의 다른 앱 보기")
            }
            if (tag != "en") {
                assertFalse("btn_share_app not English $tag", c.getString(R.string.btn_share_app) == "Share app")
            }
        }
        val en = localized("en")
        assertEquals("Share app", en.getString(R.string.btn_share_app))
        assertEquals("See developer's other apps", en.getString(R.string.btn_dev_apps))
    }

    // ───────────── 가이드 15번: 헤더 ⓘ(i) · 문의 버튼 없음 ─────────────

    @Test
    fun rule15_noHeaderInfoOrContactButton_onAnyTab() {
        seedSampleMemos(AppClock.nowMillis())
        val act = launchMain()

        // ① 메모 탭 헤더 — 제목 하나만 (i 버튼 없음)
        val notesHeader = requireTag(act, "header") as ViewGroup
        assertEquals("메모 헤더 자식은 제목 하나", 1, notesHeader.childCount)
        assertEquals("header_title", notesHeader.getChildAt(0).tag)
        assertEquals("메모", (notesHeader.getChildAt(0) as TextView).text.toString())
        assertFalse("헤더 제목은 버튼이 아니다", notesHeader.getChildAt(0).isClickable)
        assertNull(findTag(decor(act), "btn_info_header"))
        assertTrue("메모 화면에 i·문의 버튼 없음", allTexts(act).none { it == "i" || it == "ⓘ" || it == "문의" || it == "문의하기" })

        // ② 편집 탭 헤더 — 제목 + 자동 저장 표시만 (i 버튼 없음)
        clickTag(act, "memo_card_1")
        val editorHeader = requireTag(act, "header") as ViewGroup
        assertEquals("편집 헤더는 제목·저장 표시 2개", 2, editorHeader.childCount)
        assertEquals("editor_heading", editorHeader.getChildAt(0).tag)
        assertEquals("editor_saved", editorHeader.getChildAt(1).tag)
        assertNull(findTag(decor(act), "btn_info_header"))
        val editorHeaderTexts = ArrayList<String>()
        collectTexts(editorHeader, editorHeaderTexts)
        assertTrue("편집 헤더에 i·문의 없음: $editorHeaderTexts", editorHeaderTexts.none { it == "i" || it == "ⓘ" || it.contains("문의") })

        // ③ 설정 탭 — 제목만 있고 i·문의 버튼 없음
        clickTag(act, "tab_settings")
        val col = requireTag(act, "settings_screen") as ViewGroup
        assertEquals("settings_title", col.getChildAt(0).tag)
        assertNull(findTag(decor(act), "btn_info_header"))
        val settingsTexts = ArrayList<String>()
        collectTexts(requireTag(act, "settings_screen"), settingsTexts)
        assertFalse("설정에 i 버튼 없음", settingsTexts.contains("i"))
        assertFalse("설정에 ⓘ 없음", settingsTexts.contains("ⓘ"))
        assertFalse("설정에 별도 문의 버튼 없음", settingsTexts.any { it == "문의" || it == "문의하기" })
        // 문의하기 · 앱 정보 다이얼로그는 설정 카드 안의 행으로만 연다
        assertTrue("문의하기 · 앱 정보 행 유지", settingsTexts.contains("문의하기 · 앱 정보"))

        // 어느 탭에도 btn_info_header 가 없다 (소스에도 infoButton 이 남아 있지 않다)
        val src = File(projectRoot(), "app/src/main/java/com/jootaanim/bignote/MainActivity.kt").readText(Charsets.UTF_8)
        assertFalse("infoButton 함수 제거", src.contains("fun infoButton("))
        assertFalse("btn_info_header 제거", src.contains("btn_info_header"))
    }

    // ───────────── 가이드 16번: 설정의 불필요한 회색 부제 제거 ─────────────

    @Test
    fun rule16_settingsTab_hidesRedundantSubtitles_andKeepsEssentialDescriptions() {
        val act = launchMain()
        clickTag(act, "tab_settings")
        val texts = allTexts(act)

        // ① 설정 헤더 부제(settings_subtitle)는 화면에 보이지 않는다
        assertFalse("설정 헤더 부제 숨김", texts.contains(act.getString(R.string.settings_subtitle)))

        // ② 개인정보처리방침 링크 행 — 제목 한 줄뿐, URL 회색 부제 없음
        val privacyRow = requireTag(act, "btn_privacy_policy") as ViewGroup
        val privacyTexts = ArrayList<String>()
        collectTexts(privacyRow, privacyTexts)
        assertEquals(listOf("개인정보처리방침", "›"), privacyTexts)
        assertFalse("URL 부제 없음", texts.contains(act.getString(R.string.privacy_policy_url)))

        // ③ 공유 · 더 보기 카드의 두 행 — 제목 한 줄뿐, 회색 부제 없음
        val shareRow = requireTag(act, "btn_share_app") as ViewGroup
        val shareTexts = ArrayList<String>()
        collectTexts(shareRow, shareTexts)
        assertEquals(listOf("앱 공유하기", "›"), shareTexts)
        val moreRow = requireTag(act, "btn_dev_apps") as ViewGroup
        val moreTexts = ArrayList<String>()
        collectTexts(moreRow, moreTexts)
        assertEquals(listOf("개발자의 다른 앱 보기", "›"), moreTexts)

        // ④ 꼭 필요한 설명은 남긴다 — 글자 크기 미리보기 · 문의(운영자·이메일) · 버전 아래 안내 2문단
        for (id in listOf(
            R.string.font_size_title, R.string.font_preview, R.string.contact_info_title,
            R.string.app_version, R.string.app_version_label,
            R.string.local_only_notice, R.string.admob_notice,
        )) {
            assertTrue("유지 설명: ${act.getString(id)}", texts.contains(act.getString(id)))
        }
        assertTrue(
            "문의 행의 운영자·이메일 부제 유지",
            texts.any { it.contains("psdus") && it.contains("psdus0331@gmail.com") },
        )
        assertTrue("버전 유지", texts.contains("v1.0.2"))
    }

    @Test
    fun rule16_removedSubtitleKey_staysInResources_forTenLocaleKeyParity() {
        for (tag in locales) {
            val c = localized(tag)
            assertTrue("$tag settings_subtitle", c.getString(R.string.settings_subtitle).isNotBlank())
        }
        val names = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.name }
        assertTrue("settings_subtitle 리소스 키 유지", names.contains("settings_subtitle"))
    }

    // ───────────── 버전 · 광고 전용 · 브랜드 위생 ─────────────

    @Test
    fun version_is1_0_2_code3_andNoBillingRemains() {
        assertEquals("1.0.2", BuildConfig.VERSION_NAME)
        assertEquals(3, BuildConfig.VERSION_CODE)
        assertEquals("v1.0.2", appContext().getString(R.string.app_version_label))

        // 무료 + AdMob 광고 전용 — 인앱 결제·광고 제거 흔적 0건
        val root = projectRoot()
        val forbidden = listOf("billing", "remove_ads", "in-app purchase", "인앱 결제")
        val hits = ArrayList<String>()
        File(root, "app/src/main").walkTopDown()
            .filter { it.isFile && it.extension in setOf("kt", "java", "xml") }
            .forEach { f ->
                val t = f.readText(Charsets.UTF_8).lowercase()
                forbidden.forEach { if (t.contains(it)) hits.add("${f.name}: $it") }
            }
        assertTrue("인앱 결제 흔적: $hits", hits.isEmpty())

        // 금지 브랜드명 0건 (이번에 추가한 리소스 포함)
        val banned = listOf("토스", "toss", "피클", "pickle")
        for (tag in locales) {
            val c = localized(tag)
            for (name in listOf(
                "section_share_more", "btn_share_app", "btn_dev_apps", "share_app_tagline",
                "share_app_chooser_title", "toast_share_app_failed",
            )) {
                val id = c.resources.getIdentifier(name, "string", c.packageName)
                assertTrue("$tag $name id", id != 0)
                val v = c.getString(id)
                assertTrue("$tag $name 금지어: $v", banned.none { v.contains(it, ignoreCase = true) })
            }
        }
    }
}
