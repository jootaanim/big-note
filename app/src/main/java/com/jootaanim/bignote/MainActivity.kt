package com.jootaanim.bignote

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class MainActivity : AppCompatActivity() {

    internal lateinit var store: SettingsStore
    internal var settings: MemoSettings = MemoSettings()
    internal lateinit var memoStore: MemoStore
    internal var tab: Int = TAB_NOTES
    internal var bannerLoaded: Boolean = false

    // 목록 화면 상태
    internal var searchQuery: String = ""
    internal var listFilter: String = MemoLogic.FILTER_ALL

    // 편집 화면 상태
    internal var activeMemoId: Long? = null
    internal var editorDraft: Memo? = null
    internal var pendingDeleteId: Long? = null

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var bannerTopLine: View
    internal lateinit var tabBar: LinearLayout
    internal var bannerAdView: AdView? = null
    internal val tabViews = ArrayList<TextView>()

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구 · v1.0.1)
    internal lateinit var billing: BillingManager
    internal var adsRemoved = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null

    // 목록 화면 뷰
    internal var memoListContainer: LinearLayout? = null
    internal var searchInput: EditText? = null
    internal val filterChipViews = HashMap<String, TextView>()

    // 편집 화면 뷰
    internal var editorTitleView: EditText? = null
    internal var editorBodyView: EditText? = null
    internal var editorFontValue: TextView? = null
    internal var editorSavedView: TextView? = null
    internal var editorHeadingView: TextView? = null
    internal var checklistHost: LinearLayout? = null
    internal var checklistAddView: EditText? = null
    internal var checklistPanel: View? = null

    // 설정 화면 뷰
    internal var settingsFontValue: TextView? = null
    internal var settingsFontPreview: TextView? = null

    // 음성 안내 — 테스트에서 delegate 로 대체한다.
    internal var ttsDelegate: ((String, Locale) -> Unit)? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    private var insetTop = 0
    private var insetBottom = 0

    internal val handler = Handler(Looper.getMainLooper())

    private val autosaveRunnable = Runnable { autosaveNow() }

    /** 앱 언어 설정을 attachBaseContext 단계에서 바로 적용한다. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapConfig(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLocale.attach(resources)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = SettingsStore(this)
        settings = store.load()
        memoStore = MemoStore(this)
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })

        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_NOTES).coerceIn(0, TAB_SETTINGS)
            activeMemoId = if (st.getLong("activeMemoId", 0L) > 0L) st.getLong("activeMemoId", 0L) else null
            if (tab == TAB_EDITOR) {
                editorDraft = activeMemoId?.let { memoStore.get(it) } ?: newDraft()
            }
        }

        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            insetTop = bars.top
            insetBottom = bars.bottom
            applyInsetsPadding()
            insets
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (tab) {
                    TAB_EDITOR -> {
                        flushAutosave()
                        tab = TAB_NOTES
                        render()
                    }
                    TAB_SETTINGS -> {
                        tab = TAB_NOTES
                        render()
                    }
                    else -> finish()
                }
            }
        })

        applyWindowAppearance()
        render()
        setupBanner()
        if (billingEnabled()) billing.start()
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
        outState.putLong("activeMemoId", activeMemoId ?: 0L)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (!adsRemoved && bannerLoaded) bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
    }

    override fun onPause() {
        flushAutosave()
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacks(autosaveRunnable)
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        bannerAdView?.destroy()
        bannerAdView = null
        if (::billing.isInitialized) billing.destroy()
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()?.trim().orEmpty()
            if (text.isNotEmpty()) appendDictatedText(text)
        }
    }

    // ───────────────────────── 설정 · 테마 ─────────────────────────

    internal fun palette(): ThemePalette = AppThemes.byId(settings.themeId)

    internal fun updateSettings(next: MemoSettings) {
        val prev = settings
        if (next == prev) return
        settings = next
        store.save(settings)
        applyChrome()
        if (prev.themeId != next.themeId || prev.lineSpacingStep != next.lineSpacingStep) {
            render()
            return
        }
        applyFontSizeLive()
    }

    internal fun changeFontSize(delta: Int) {
        val next = MemoLogic.clampFontSize(settings.fontSizeSp + delta)
        if (next == settings.fontSizeSp) return
        settings = settings.copy(fontSizeSp = next)
        store.save(settings)
        applyFontSizeLive()
    }

    /** 글자 크기를 지금 화면에 바로 반영한다(보던 메모·편집 중인 메모가 즉시 커지거나 작아진다). */
    internal fun applyFontSizeLive() {
        val sp = settings.fontSizeSp
        val label = getString(R.string.font_size_value, sp)
        editorFontValue?.text = label
        settingsFontValue?.text = label
        editorTitleView?.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp.toFloat())
        editorBodyView?.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp.toFloat())
        settingsFontPreview?.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp.toFloat())
        if (editorDraft?.checklist == true) checklistHost?.let { rebuildChecklist(it) }
        if (tab == TAB_NOTES) refreshMemoList()
    }

    internal fun applyLanguage(tag: String) {
        if (tag == settings.language) return
        flushAutosave()
        settings = settings.copy(language = tag)
        store.save(settings)
        recreateSafely()
    }

    private fun recreateSafely() {
        try {
            recreate()
        } catch (_: Throwable) {
            render()
        }
    }

    internal fun applyWindowAppearance() {
        val p = palette()
        try {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !p.isDark
            controller.isAppearanceLightNavigationBars = !p.isDark
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 탭 · 렌더 ─────────────────────────

    internal fun selectTab(index: Int) {
        val next = index.coerceIn(0, TAB_SETTINGS)
        if (next == TAB_EDITOR) {
            openNewMemo()
            return
        }
        if (tab == next) return
        flushAutosave()
        tab = next
        render()
    }

    internal fun newDraft(): Memo {
        val now = AppClock.nowMillis()
        return Memo(createdAt = now, updatedAt = now)
    }

    internal fun isBlankDraft(m: Memo?): Boolean =
        m == null || (m.title.isBlank() && m.body.isBlank())

    /** 아래 ‘새 메모’ 탭 — 지금 편집 중인 메모를 자동 저장하고 빈 새 메모를 연다. */
    internal fun openNewMemo() {
        if (tab == TAB_EDITOR && activeMemoId == null && isBlankDraft(editorDraft)) return
        flushAutosave()
        activeMemoId = null
        editorDraft = newDraft()
        // 새 초안을 그리기 전에 예전 편집칸 참조를 비워야 render() 가 옛 글자를 덮어쓰지 않는다.
        editorTitleView = null
        editorBodyView = null
        tab = TAB_EDITOR
        render()
    }

    /** 목록의 메모 카드를 눌렀을 때 — 그 메모를 편집기로 연다. */
    internal fun openMemo(id: Long) {
        val memo = memoStore.get(id) ?: return
        flushAutosave()
        activeMemoId = memo.id
        editorDraft = memo
        editorTitleView = null
        editorBodyView = null
        tab = TAB_EDITOR
        render()
    }

    internal fun render() {
        if (!::pageHost.isInitialized) return
        if (tab == TAB_EDITOR) syncDraftFromViews()
        applyChrome()
        pageHost.removeAllViews()
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
        memoListContainer = null
        searchInput = null
        filterChipViews.clear()
        editorTitleView = null
        editorBodyView = null
        editorFontValue = null
        editorSavedView = null
        editorHeadingView = null
        checklistHost = null
        checklistAddView = null
        checklistPanel = null
        settingsFontValue = null
        settingsFontPreview = null

        val content: View = when (tab) {
            TAB_NOTES -> buildNotesScreen()
            TAB_EDITOR -> buildEditorScreen()
            else -> wrapScroll(buildSettingsScreen())
        }
        pageHost.addView(content, FrameLayout.LayoutParams(MATCH, MATCH))
        updateTabBar()
    }

    internal fun wrapScroll(content: View): View {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            tag = "page_scroll"
        }
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        return scroll
    }

    private fun updateTabBar() {
        val p = palette()
        for ((i, v) in tabViews.withIndex()) {
            val selected = i == tab
            v.setTextColor(if (selected) p.accent else p.textSecondary)
            v.typeface = if (selected) boldTypeface() else mediumTypeface()
            v.background = if (selected) rounded(p.accentSoft, 18f) else rounded(0x00000000, 18f)
        }
    }

    internal fun applyChrome() {
        val p = palette()
        root.setBackgroundColor(p.bg)
        pageHost.setBackgroundColor(p.bg)
        bannerSlot.setBackgroundColor(p.bgAlt)
        bannerTopLine.setBackgroundColor(p.divider)
        tabBar.background = rounded(p.bgAlt, 22f, 1f, p.divider)
        applyWindowAppearance()
        updateTabBar()
    }

    private fun applyInsetsPadding() {
        if (!::root.isInitialized) return
        root.setPadding(0, insetTop, 0, insetBottom)
    }

    // ───────────────────────── 자동 저장 ─────────────────────────

    internal fun syncDraftFromViews() {
        val d = editorDraft ?: return
        val title = editorTitleView?.text?.toString() ?: d.title
        val body = editorBodyView?.text?.toString() ?: d.body
        if (title != d.title || body != d.body) {
            editorDraft = d.copy(title = title, body = body)
        }
    }

    internal fun currentDraft(): Memo? {
        syncDraftFromViews()
        return editorDraft
    }

    internal fun onEditorTextChanged() {
        scheduleAutosave()
    }

    internal fun scheduleAutosave() {
        handler.removeCallbacks(autosaveRunnable)
        handler.postDelayed(autosaveRunnable, AUTOSAVE_DELAY_MS)
    }

    internal fun flushAutosave() {
        if (tab == TAB_EDITOR && editorDraft != null) autosaveNow()
    }

    internal fun autosaveNow() {
        handler.removeCallbacks(autosaveRunnable)
        if (tab != TAB_EDITOR) return
        syncDraftFromViews()
        val d = editorDraft ?: return
        if (d.id == 0L && d.title.isBlank() && d.body.isBlank()) return
        val now = AppClock.nowMillis()
        val toSave = d.copy(
            createdAt = if (d.createdAt == 0L) now else d.createdAt,
            updatedAt = now,
        )
        val saved = memoStore.save(toSave)
        editorDraft = saved
        activeMemoId = saved.id
        editorSavedView?.let {
            it.text = getString(R.string.saved_status)
            it.visibility = View.VISIBLE
        }
        editorHeadingView?.let {
            it.text = getString(R.string.editor_edit_title)
        }
    }

    // ───────────────────────── 메모 동작 ─────────────────────────

    internal fun copyMemo(memo: Memo) {
        val text = MemoLogic.shareText(memo.title, memo.body)
        try {
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText("memo", text))
            toast(getString(R.string.toast_copied))
        } catch (_: Throwable) {
            toast(getString(R.string.contact_copy_failed))
        }
    }

    internal fun shareMemo(memo: Memo) {
        val text = MemoLogic.shareText(memo.title, memo.body)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, MemoLogic.displayTitle(memo))
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser_title)))
        } catch (_: Throwable) {
            toast(getString(R.string.toast_cant_open_browser))
        }
    }

    internal fun askDelete(id: Long) {
        pendingDeleteId = id
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_msg)
            .setPositiveButton(R.string.card_delete) { _, _ -> confirmDelete(id) }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun confirmDelete(id: Long) {
        memoStore.delete(id)
        pendingDeleteId = null
        if (activeMemoId == id) {
            activeMemoId = null
            editorDraft = null
        }
        toast(getString(R.string.toast_deleted))
        if (tab == TAB_EDITOR) {
            tab = TAB_NOTES
        }
        render()
    }

    /** 편집기에서 삭제 — 먼저 자동 저장해 메모에 번호를 붙인 뒤 확인 창을 띄운다. */
    internal fun deleteFromEditor() {
        autosaveNow()
        val id = activeMemoId
        if (id == null) {
            tab = TAB_NOTES
            render()
            return
        }
        askDelete(id)
    }

    // ───────────────────────── 편집기 동작 ─────────────────────────

    internal fun togglePin() {
        val d = currentDraft() ?: return
        editorDraft = d.copy(pinned = !d.pinned)
        autosaveNow()
        render()
    }

    internal fun pickColor(color: Int) {
        val d = currentDraft() ?: return
        editorDraft = d.copy(color = color.coerceIn(0, 4))
        autosaveNow()
        render()
    }

    internal fun toggleChecklist() {
        val d = currentDraft() ?: return
        val nextBody = if (d.checklist) MemoLogic.fromChecklist(d.body) else MemoLogic.toChecklist(d.body)
        editorDraft = d.copy(checklist = !d.checklist, body = nextBody)
        editorBodyView?.setText(nextBody)
        render()
    }

    internal fun toggleChecklistItem(index: Int, checked: Boolean) {
        val d = currentDraft() ?: return
        val next = MemoLogic.toggleChecklistItem(d.body, index, checked)
        editorDraft = d.copy(body = next)
        editorBodyView?.setText(next)
        autosaveNow()
    }

    internal fun addChecklistItem() {
        val input = checklistAddView ?: return
        val text = input.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return
        val d = currentDraft() ?: return
        val next = MemoLogic.appendChecklistItem(d.body, text)
        editorDraft = d.copy(body = next)
        editorBodyView?.setText(next)
        input.setText("")
        autosaveNow()
        checklistHost?.let { rebuildChecklist(it) }
    }

    /** 음성 받아쓰기 결과를 본문 끝(또는 체크리스트 끝)에 붙인다. */
    internal fun appendDictatedText(text: String) {
        val d = currentDraft() ?: return
        if (d.id == 0L && d.title.isBlank() && d.body.isBlank()) {
            // 빈 새 메모의 첫 입력
        }
        if (d.checklist) {
            val next = MemoLogic.appendChecklistItem(d.body, text)
            editorDraft = d.copy(body = next)
            editorBodyView?.setText(next)
            checklistHost?.let { rebuildChecklist(it) }
            autosaveNow()
            return
        }
        val ev = editorBodyView
        if (ev != null) {
            val cur = ev.text?.toString().orEmpty()
            val sep = if (cur.isEmpty() || cur.endsWith(" ") || cur.endsWith("\n")) "" else " "
            ev.text.append(sep + text)
            onEditorTextChanged()
        } else {
            val cur = d.body
            val sep = if (cur.isEmpty() || cur.endsWith(" ") || cur.endsWith("\n")) "" else " "
            editorDraft = d.copy(body = cur + sep + text)
        }
        autosaveNow()
    }

    internal fun startDictation() {
        val locale = AppLocale.locale()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.dictation_prompt))
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, REQ_SPEECH)
        } catch (_: Throwable) {
            toast(getString(R.string.dictation_unavailable))
        }
    }

    // ───────────────────────── 소리 내어 읽기 (TTS) ─────────────────────────

    internal fun speakMemo() {
        val d = currentDraft() ?: return
        val text = MemoLogic.speakText(d.title, d.body)
        if (text.isBlank()) {
            toast(getString(R.string.empty_memo_toast))
            return
        }
        val locale = AppLocale.locale()
        ttsDelegate?.let {
            it(text, locale)
            return
        }
        try {
            if (tts == null) {
                tts = TextToSpeech(this) { status ->
                    ttsReady = status == TextToSpeech.SUCCESS
                    if (ttsReady) {
                        try {
                            tts?.language = AppLocale.locale()
                        } catch (_: Throwable) {
                        }
                        pendingSpeech?.let { pending ->
                            try {
                                tts?.speak(pending, TextToSpeech.QUEUE_FLUSH, null, "big_note_read")
                            } catch (_: Throwable) {
                            }
                        }
                        pendingSpeech = null
                    } else {
                        toast(getString(R.string.tts_unavailable))
                    }
                }
            }
            if (ttsReady) {
                try {
                    tts?.language = locale
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "big_note_read")
                } catch (_: Throwable) {
                    toast(getString(R.string.tts_unavailable))
                }
            } else {
                pendingSpeech = text
            }
        } catch (_: Throwable) {
            toast(getString(R.string.tts_unavailable))
        }
    }

    // ───────────────────────── 문의 · 정보 ─────────────────────────

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Throwable) {
                toast(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun openContactPage() = openUrl(getString(R.string.contact_page_url))

    internal fun openEmailClient() {
        val email = getString(R.string.contact_email)
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
        try {
            startActivity(intent)
        } catch (_: Throwable) {
            toast(getString(R.string.toast_cant_open_browser))
        }
    }

    internal fun copyEmailToClipboard() {
        try {
            val email = getString(R.string.contact_email)
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText("email", email))
            toast(getString(R.string.contact_copy_done))
        } catch (_: Throwable) {
            toast(getString(R.string.contact_copy_failed))
        }
    }

    internal fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    internal fun hideKeyboard() {
        try {
            val imm = getSystemService(InputMethodManager::class.java)
            imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        handleBannerLoaded()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        bannerLoaded = false
                        if (!adsRemoved) bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(WRAP, WRAP).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK를 초기화하지 않는다. */
    private fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    /** 테스트용 — 실제 AdView 없이 배너 슬롯을 모의 높이로 펼쳐 비겹침 레이아웃을 검증한다. */
    internal fun showMockBanner(heightDp: Int) {
        // 광고 제거 상태에서는 배너를 다시 로드·표시하지 않는다(재로드 차단).
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            bannerSlot.visibility = View.GONE
            return
        }
        bannerLoaded = true
        bannerAdContainer.removeAllViews()
        val mock = View(this).apply {
            tag = "mock_banner"
            layoutParams = FrameLayout.LayoutParams(MATCH, dp(heightDp.toFloat()))
        }
        bannerAdContainer.addView(mock)
        bannerSlot.visibility = View.VISIBLE
    }

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 배너 로드 완료 처리 — 로드가 끝나는 사이에 광고 제거를 구매했을 수 있으므로 표시 전에 막는다. */
    internal fun handleBannerLoaded() {
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            bannerSlot.visibility = View.GONE
            return
        }
        bannerLoaded = true
        bannerSlot.visibility = View.VISIBLE
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 설정 화면의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            toast(getString(R.string.remove_ads_status_purchased))
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerLoaded = false
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 설정 카드의 '광고 제거 · 가격' 버튼 — Play 결제 화면을 연다. */
    internal fun onRemoveAdsBuyClick() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 설정 카드의 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun onRemoveAdsRestoreClick() {
        if (::billing.isInitialized) billing.restore()
    }

    /** 설정 화면의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val p = palette()
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(if (st.status == BillingManager.Status.PURCHASED ||
                st.status == BillingManager.Status.RESTORED ||
                st.status == BillingManager.Status.CONNECTED) p.accent else p.textSecondary)
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
    }

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        val p = palette()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(p.bg)
            tag = "root_column"
        }

        pageHost = FrameLayout(this).apply {
            tag = "page_host"
            setBackgroundColor(p.bg)
        }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(p.bgAlt)
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        bannerTopLine = View(this).apply {
            setBackgroundColor(p.divider)
            tag = "banner_top_line"
        }
        bannerSlot.addView(bannerTopLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(p.bgAlt, 22f, 1f, p.divider)
            elevation = dp(8f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(60f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            R.string.tab_notes to "tab_notes",
            R.string.tab_new to "tab_new",
            R.string.tab_settings to "tab_settings",
        )
        for ((i, entry) in entries.withIndex()) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f)
                typeface = mediumTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                tag = entry.second
                contentDescription = getString(entry.first)
                layoutParams = LinearLayout.LayoutParams(0, dp(52f), 1f).apply {
                    topMargin = dp(4f)
                    bottomMargin = dp(4f)
                }
                setOnClickListener { selectTab(i) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    /** 상단 헤더 — 왼쪽 제목, 오른쪽 ⓘ(앱 정보·문의) 버튼. */
    internal fun buildHeader(title: String, titleTag: String = "header_title", withInfo: Boolean = true): LinearLayout {
        val p = palette()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52f)
            setPadding(dp(4f), dp(2f), dp(2f), dp(2f))
            tag = "header"
        }
        row.addView(
            styledText(title, 21f, p.text, bold = true).apply { this.tag = titleTag },
            LinearLayout.LayoutParams(0, WRAP, 1f),
        )
        if (withInfo) {
            row.addView(infoButton(), LinearLayout.LayoutParams(dp(52f), dp(52f)))
        }
        return row
    }

    /** 헤더 오른쪽 ⓘ 버튼 — 문의하기 · 앱 정보 다이얼로그. */
    internal fun infoButton(): TextView {
        val p = palette()
        return TextView(this).apply {
            text = "i"
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(p.accent)
            typeface = boldTypeface()
            includeFontPadding = false
            isClickable = true
            isFocusable = true
            contentDescription = getString(R.string.contact_info_title)
            tag = "btn_info_header"
            background = rippleBg(p.accentSoft, 26f, p.ripple)
            minimumWidth = dp(52f)
            minimumHeight = dp(52f)
            setOnClickListener { showInfoDialog() }
        }
    }

    companion object {
        const val TAB_NOTES = 0
        const val TAB_EDITOR = 1
        const val TAB_SETTINGS = 2

        const val AUTOSAVE_DELAY_MS = 500L
        const val REQ_SPEECH = 1001

        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

        /** 언어 선택지 — "" 은 시스템 기본. */
        val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

        /** 저장된 앱 언어 설정을 리소스 컨텍스트에 적용한다. */
        fun wrapConfig(base: Context): Context {
            val tag = SettingsStore.readLanguage(base)
            val config = Configuration(base.resources.configuration)
            if (tag.isNotEmpty()) {
                val locale = Locale.forLanguageTag(tag)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
            }
            return base.createConfigurationContext(config)
        }
    }
}
