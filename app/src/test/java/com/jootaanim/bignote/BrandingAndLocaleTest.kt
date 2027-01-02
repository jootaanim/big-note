package com.jootaanim.bignote

import android.content.Context
import android.content.res.Configuration
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.Locale

/**
 * 10개 언어 리소스·금지 브랜드 표기 0건·locales_config·언어별 화면 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("토스", "toss", "피클", "pickle")

    private val expectedNames = mapOf(
        "en" to "Simple Big Note",
        "ko" to "초간단 큰글씨메모장",
        "ja" to "シンプル大文字メモ帳",
        "zh-TW" to "簡易大字記事本",
        "es" to "Bloc de Notas Grande Simple",
        "pt-BR" to "Bloco de Notas Grande",
        "de" to "Einfacher Großtext-Notizblock",
        "fr" to "Grand Bloc-Notes Simple",
        "id" to "Catatan Huruf Besar Sederhana",
        "vi" to "Ghi Chú Chữ Lớn Đơn Giản",
    )

    @Before
    fun setUp() {
        AppClock.overrideNow = java.time.LocalDateTime.of(2026, 12, 29, 10, 8, 42)
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun containsBanned(text: String): Boolean = banned.any { text.contains(it, ignoreCase = true) }

    private fun localized(tag: String): Context {
        val base = appContext()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory } ?: error("res dir not found")
    }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    private fun stringResourceIds(): List<Int> =
        R.string::class.java.declaredFields.filter { it.type == Int::class.javaPrimitiveType }
            .map { it.getInt(null) as Int }

    // ───────────── 금지 브랜드명 0건 ─────────────

    @Test
    fun noBannedBranding_inAnyLocaleStringResource() {
        val ids = stringResourceIds()
        assertTrue("문자열 리소스가 충분히 많다 (${ids.size})", ids.size >= 76)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in ids) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noBannedBranding_inResXmlSourceDocsReadmeAndStoreTexts() {
        val hits = ArrayList<String>()
        val root = projectRoot()
        resDir().walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val mainJava = File(root, "app/src/main/java")
        if (mainJava.isDirectory) {
            mainJava.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
            }
        }
        val extras = listOf(
            File(root, "docs/index.html"), File(root, "docs/contact.html"),
            File(root, "docs/privacy-policy.html"), File(root, "README.md"),
            File("/workspace/downloads/big-note-store-v1.0.0/playstore_listings_10lang.json"),
            File("/workspace/downloads/big-note-store-v1.0.0/playstore_listings_10lang.md"),
            File("/workspace/downloads/big-note-store-v1.0.0/NOTES.md"),
        )
        for (f in extras) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 리소스 ─────────────

    @Test
    fun allTenLocales_haveExpectedAppNamesAndTranslatedCoreStrings() {
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in listOf(
                R.string.tab_notes, R.string.tab_new, R.string.tab_settings, R.string.search_hint,
                R.string.filter_all, R.string.filter_pinned, R.string.empty_title, R.string.empty_body,
                R.string.btn_write_new, R.string.card_copy, R.string.card_share, R.string.card_delete,
                R.string.delete_confirm_title, R.string.editor_new_title, R.string.editor_edit_title,
                R.string.title_hint, R.string.content_hint, R.string.btn_font_minus, R.string.btn_font_plus,
                R.string.btn_dictate, R.string.btn_read, R.string.btn_checklist, R.string.btn_pin,
                R.string.saved_status, R.string.dictation_prompt, R.string.dictation_unavailable,
                R.string.tts_unavailable, R.string.checklist_add_hint, R.string.btn_add,
                R.string.settings_subtitle, R.string.font_size_title, R.string.font_preview,
                R.string.theme_section, R.string.theme_light, R.string.theme_dark, R.string.theme_high_contrast,
                R.string.line_spacing_title, R.string.line_spacing_narrow, R.string.line_spacing_normal,
                R.string.line_spacing_wide, R.string.section_language, R.string.language_label,
                R.string.language_system, R.string.btn_change, R.string.dialog_language_title,
                R.string.section_info, R.string.contact_info_title, R.string.privacy_policy,
                R.string.app_version, R.string.local_only_notice, R.string.admob_notice,
                R.string.contact_intro, R.string.contact_operator_label, R.string.contact_email_label,
                R.string.contact_open_email, R.string.contact_copy_email, R.string.contact_page,
                R.string.btn_close, R.string.share_chooser_title,
                R.string.color_0, R.string.color_1, R.string.color_2, R.string.color_3, R.string.color_4,
                R.string.color_5, R.string.color_6, R.string.color_7, R.string.color_8, R.string.color_9,
                R.string.section_share_more, R.string.btn_share_app, R.string.btn_dev_apps,
                R.string.share_app_tagline, R.string.share_app_message, R.string.share_app_chooser_title,
                R.string.toast_share_app_failed,
            )) {
                assertTrue("non-blank $tag ${c.getString(id)}", c.getString(id).isNotBlank())
            }
            // 컬러 라벨 10색 이름은 로케일마다 서로 다른 10개다
            val colorNames = (0 until AppThemes.LABEL_COUNT).map { c.getString(AppThemes.labelNameRes(it)) }
            assertEquals("10 distinct colors $tag: $colorNames", AppThemes.LABEL_COUNT, colorNames.distinct().size)
            assertTrue("no blank color $tag", colorNames.none { it.isBlank() })
            // 기존 5색 이름은 그대로 유지(하위 호환)
            if (tag == "ko") {
                assertEquals(listOf("파랑", "노랑", "초록", "빨강", "보라"), colorNames.take(5))
                assertEquals(listOf("분홍", "주황", "민트", "회색", "갈색"), colorNames.drop(5))
            }
            assertEquals("v1.0.2", c.getString(R.string.app_version_label))
            assertEquals("psdus", c.getString(R.string.operator_name))
            assertEquals("psdus0331@gmail.com", c.getString(R.string.contact_email))
            assertEquals("com.jootaanim.bignote", c.getString(R.string.app_package))
            // 가이드 14번 — 링크는 번역하지 않고 모든 언어에서 같은 값이다
            assertEquals(
                "play store url $tag",
                "https://play.google.com/store/apps/details?id=com.jootaanim.bignote",
                c.getString(R.string.play_store_url),
            )
            assertEquals("dev page url $tag", "https://jootaanim.github.io/", c.getString(R.string.dev_page_url))
            assertTrue(
                "privacy url $tag",
                c.getString(R.string.privacy_policy_url) == "https://jootaanim.github.io/big-note/privacy-policy.html"
            )
            assertTrue(
                "contact url $tag",
                c.getString(R.string.contact_page_url) == "https://jootaanim.github.io/big-note/contact.html"
            )
            if (tag != "en") {
                // 프랑스어 ‘Notes’ 는 영어와 철자가 같다
                if (tag != "fr") {
                    assertFalse("tab_notes translated $tag", c.getString(R.string.tab_notes) == "Notes")
                }
                assertFalse("tab_settings translated $tag", c.getString(R.string.tab_settings) == "Settings")
            }
        }
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        // 기본 파일에만 있는 non-translatable 키
        val untranslated = setOf(
            "privacy_policy_url", "contact_page_url", "admob_banner_unit_id", "app_version_label",
            "operator_name", "contact_email", "app_package", "play_store_url", "dev_page_url",
        )
        val rawDefault = stringKeys(File(res, "values/strings.xml"))
        assertTrue("default keys >= 80 (${rawDefault.size})", rawDefault.size >= 80)
        val defaultStrings = rawDefault - untranslated
        assertTrue("untranslated keys present", rawDefault.containsAll(untranslated))
        assertEquals(defaultStrings, stringKeys(File(res, "values-ko/strings.xml")))
        for (d in listOf(
            "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            assertEquals("$d has same keys", defaultStrings, stringKeys(f))
        }
        // 디버그 전용 테스트 배너 ID
        assertTrue(File(projectRoot(), "app/src/debug/res/values/strings.xml").isFile)
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val parser = appContext().resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        // locales_config 에는 인도네시아어 코드가 ‘in’ 으로 적혀 있고 테스트 목록은 ‘id’ 를 쓴다
        val norm = tags.map { if (it == "in") "id" else it }
        assertTrue("tags=$tags", norm.containsAll(locales))
    }

    // ───────────── 언어별 화면 ─────────────

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS-w360dp-h640dp-xxhdpi")
    fun systemDefaultLocale_englishDeviceShowsEnglish() {
        clearPrefs()
        val act = launchMain()
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Notes"))
        assertTrue(texts.contains("New Note"))
        assertTrue(texts.contains("Settings"))
        val search = findTag(act.window.decorView, "search_input") as android.widget.EditText
        assertEquals("Search notes", search.hint.toString())
        assertTrue(texts.contains("No notes yet"))
        assertTrue(texts.contains("Write a new note"))
    }

    @Test
    fun everyLocale_showsLocalizedAppNameAndTabs() {
        for (tag in locales) {
            SettingsStore(appContext()).save(MemoSettings(language = tag))
            val act = launchMain()
            val texts = ArrayList<String>()
            collectTexts(act.window.decorView, texts)
            val c = localized(tag)
            assertTrue("tab notes $tag (${texts.firstOrNull()})", texts.contains(c.getString(R.string.tab_notes)))
            assertTrue("tab new $tag", texts.contains(c.getString(R.string.tab_new)))
            assertTrue("tab settings $tag", texts.contains(c.getString(R.string.tab_settings)))
            val search = findTag(act.window.decorView, "search_input") as android.widget.EditText
            assertEquals("search hint $tag", c.getString(R.string.search_hint), search.hint.toString())
            assertTrue("empty title $tag", texts.contains(c.getString(R.string.empty_title)))

            // 편집 탭
            clickTag(act.window.decorView, "tab_new")
            val texts2 = ArrayList<String>()
            collectTexts(act.window.decorView, texts2)
            assertTrue("editor new $tag", texts2.contains(c.getString(R.string.editor_new_title)))
            assertTrue("dictate $tag", texts2.contains(c.getString(R.string.btn_dictate)))
            assertTrue("checklist $tag", texts2.contains(c.getString(R.string.btn_checklist)))
            assertTrue("font label $tag", texts2.contains("24sp"))

            // 설정 탭
            clickTag(act.window.decorView, "tab_settings")
            val texts3 = ArrayList<String>()
            collectTexts(act.window.decorView, texts3)
            assertTrue("theme high contrast $tag", texts3.contains(c.getString(R.string.theme_high_contrast)))
            assertTrue("line wide $tag", texts3.contains(c.getString(R.string.line_spacing_wide)))
            assertTrue("contact $tag", texts3.contains(c.getString(R.string.contact_info_title)))
            assertTrue("share app $tag", texts3.contains(c.getString(R.string.btn_share_app)))
            assertTrue("dev apps $tag", texts3.contains(c.getString(R.string.btn_dev_apps)))
            assertTrue("$tag no blank", texts3.none { it.isBlank() })
            runCatching { act.finish() }
        }
    }

    @Test
    fun appNameResource_matchesExpectedTenNames() {
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals(expected, c.getString(R.string.app_name))
        }
    }

    @Test
    fun localizedEditorScreen_forJapaneseAndVietnamese() {
        SettingsStore(appContext()).save(MemoSettings(language = "ja"))
        val ja = launchMain()
        clickTag(ja.window.decorView, "tab_new")
        val jaTexts = ArrayList<String>()
        collectTexts(ja.window.decorView, jaTexts)
        assertTrue(jaTexts.contains("新しいメモ"))
        assertTrue(jaTexts.contains("音声入力"))
        assertTrue(jaTexts.contains("読み上げ"))
        assertTrue(jaTexts.contains("チェックリスト"))
        clickTag(ja.window.decorView, "tab_settings")
        val jaSettings = ArrayList<String>()
        collectTexts(ja.window.decorView, jaSettings)
        assertTrue(jaSettings.contains("高コントラスト黄"))
        assertTrue(jaSettings.contains("行間"))

        SettingsStore(appContext()).save(MemoSettings(language = "vi"))
        val vi = launchMain()
        clickTag(vi.window.decorView, "tab_new")
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("Ghi chú mới"))
        assertTrue(viTexts.contains("Đọc chính tả"))
        assertTrue(viTexts.contains("Đọc to"))
    }

    @Test
    fun wordingsDoNotUseTitleStyleNamesOrBrand() {
        // 설정 테마 이름에 금지 브랜드명이 없는지 (문자열 리소스 전수 검사 보강)
        for (tag in locales) {
            val c = localized(tag)
            for (id in listOf(
                R.string.theme_light, R.string.theme_dark, R.string.theme_high_contrast,
                R.string.font_preview, R.string.settings_subtitle, R.string.empty_body,
            )) {
                val v = c.getString(id)
                assertFalse("$tag banned: $v", containsBanned(v))
            }
        }
    }

    // ───────────── 인앱 결제·광고 제거 0건 · 개인 정보 0건 ─────────────

    @Test
    fun noInAppBillingOrPersonalInfo_inAppSourceGradleDocs() {
        val forbidden = listOf(
            "billing", "remove_ads", "in-app purchase", "inapp", "인앱 결제",
            "주환진", "박나연", "hjdandy3", "010-2532",
        )
        fun scan(file: File, hits: MutableList<String>) {
            if (!file.isFile) return
            val text = file.readText(Charsets.UTF_8).lowercase()
            for (token in forbidden) {
                if (text.contains(token.lowercase())) hits.add("${file.path}: $token")
            }
        }
        val hits = ArrayList<String>()
        val root = projectRoot()
        val main = File(root, "app/src/main")
        main.walkTopDown().filter { it.isFile && it.extension in setOf("kt", "java", "xml") }.forEach { scan(it, hits) }
        for (f in listOf(
            File(root, "app/build.gradle.kts"), File(root, "build.gradle.kts"),
            File(root, "settings.gradle.kts"), File(root, "README.md"),
            File(root, "docs/index.html"), File(root, "docs/contact.html"),
            File(root, "docs/privacy-policy.html"),
        )) scan(f, hits)
        assertTrue("금지된 인앱 결제·개인 정보 흔적: $hits", hits.isEmpty())

        // 앱 모듈에는 인앱 결제 라이브러리 의존성이 없다 (무료 + AdMob 광고 전용)
        val gradle = File(root, "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue("AdMob 포함", gradle.contains("play-services-ads"))
        assertFalse("billing 의존성 없음", gradle.lowercase().contains("billing"))
    }
}
