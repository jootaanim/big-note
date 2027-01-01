package com.jootaanim.bignote

import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.util.Linkify
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.jootaanim.bignote.MainActivity.Companion.MATCH
import com.jootaanim.bignote.MainActivity.Companion.WRAP

/** ‘메모’ 탭 — 검색 · 필터(전체/고정/컬러 라벨 10종) · 큰 카드 목록. */
internal fun MainActivity.buildNotesScreen(): View {
    val p = palette()
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(p.bg)
        setPadding(dp(16f), dp(4f), dp(16f), 0)
        tag = "notes_screen"
    }
    col.addView(buildHeader(getString(R.string.tab_notes)), matchWrap())

    val search = EditText(this).apply {
        hint = getString(R.string.search_hint)
        setHintTextColor(p.textMuted)
        setTextColor(p.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f)
        typeface = regularTypeface()
        background = rounded(p.bgAlt, 16f, 1.5f, p.divider)
        setPadding(dp(16f), 0, dp(16f), 0)
        minimumHeight = dp(52f)
        isSingleLine = true
        inputType = InputType.TYPE_CLASS_TEXT
        tag = "search_input"
        setText(searchQuery)
        setSelection(text.length)
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString() ?: ""
                refreshMemoList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
    searchInput = search
    col.addView(search, matchWrap().apply { topMargin = dp(4f) })

    // 필터 칸 — 1행: 전체 · 고정 / 2행: 컬러 라벨 10종(가로 스크롤)
    val chipRow = FlowLayout(this, 6f, 6f).apply {
        tag = "filter_row"
    }
    filterChipViews.clear()
    fun addFilterChip(host: android.view.ViewGroup, key: String, label: String, tag: String, lp: LinearLayout.LayoutParams? = null) {
        val chip = pillButton(
            text = label,
            textColor = p.textSecondary,
            bg = p.bgAlt,
            strokeColor = p.divider,
            tag = tag,
            heightDp = 52f,
            radiusDp = 16f,
            sizeSp = 14.5f,
            hPadDp = 14f,
            rippleColor = p.ripple,
        )
        chip.setOnClickListener {
            listFilter = key
            updateFilterChips()
            refreshMemoList()
        }
        filterChipViews[key] = chip
        if (lp != null) host.addView(chip, lp) else host.addView(chip)
    }
    addFilterChip(chipRow, MemoLogic.FILTER_ALL, getString(R.string.filter_all), "filter_${MemoLogic.FILTER_ALL}")
    addFilterChip(chipRow, MemoLogic.FILTER_PINNED, getString(R.string.filter_pinned), "filter_${MemoLogic.FILTER_PINNED}")
    col.addView(chipRow, matchWrap().apply { topMargin = dp(8f) })

    val colorScroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
        isFillViewport = true
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        tag = "filter_color_scroll"
    }
    val colorRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "filter_color_row"
    }
    for (i in 0 until AppThemes.LABEL_COUNT) {
        val key = "${MemoLogic.FILTER_COLOR_PREFIX}$i"
        val lp = LinearLayout.LayoutParams(WRAP, WRAP).apply { if (i > 0) leftMargin = dp(6f) }
        addFilterChip(colorRow, key, getString(AppThemes.labelNameRes(i)), "filter_c$i", lp)
    }
    colorScroll.addView(colorRow, android.widget.FrameLayout.LayoutParams(WRAP, WRAP))
    col.addView(colorScroll, matchWrap().apply { topMargin = dp(6f) })

    val listScroll = ScrollView(this).apply {
        isFillViewport = true
        clipToPadding = false
        isVerticalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        tag = "memo_scroll"
    }
    memoListContainer = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "memo_list"
    }
    listScroll.addView(memoListContainer, android.widget.FrameLayout.LayoutParams(MATCH, WRAP))
    col.addView(listScroll, LinearLayout.LayoutParams(MATCH, 0).apply {
        weight = 1f
        topMargin = dp(8f)
    })

    updateFilterChips()
    refreshMemoList()
    return col
}

internal fun MainActivity.updateFilterChips() {
    val p = palette()
    for ((key, chip) in filterChipViews) {
        val selected = key == listFilter
        chip.setTextColor(if (selected) p.onAccent else p.textSecondary)
        chip.background = rippleBg(
            if (selected) p.accent else p.bgAlt, 16f, p.ripple,
            if (selected) 0f else 1.5f, if (selected) 0 else p.divider,
        )
        chip.typeface = if (selected) boldTypeface() else mediumTypeface()
    }
}

/** 검색어·필터가 바뀔 때 목록만 다시 그린다(검색창 포커스 유지). */
internal fun MainActivity.refreshMemoList() {
    val host = memoListContainer ?: return
    val p = palette()
    host.removeAllViews()
    val all = memoStore.all()
    if (all.isEmpty()) {
        host.addView(buildEmptyState(), matchWrap())
        return
    }
    val memos = MemoLogic.filterAndSort(all, searchQuery, listFilter)
    if (memos.isEmpty()) {
        host.addView(
            styledText(getString(R.string.search_empty), 16f, p.textSecondary).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(48f), 0, dp(24f))
                tag = "search_empty"
            },
            matchWrap(),
        )
        return
    }
    for (m in memos) {
        host.addView(buildMemoCard(m), matchWrap().apply { bottomMargin = dp(10f) })
    }
    host.addView(View(this).apply { minimumHeight = dp(8f) }, matchWrap())
}

internal fun MainActivity.buildEmptyState(): View {
    val p = palette()
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(12f), dp(56f), dp(12f), dp(24f))
        tag = "empty_state"
    }
    box.addView(styledText(getString(R.string.empty_title), 21f, p.text, bold = true).apply { tag = "empty_title" })
    box.addView(
        styledText(getString(R.string.empty_body), 15.5f, p.textSecondary).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8f), dp(8f), dp(8f), dp(18f))
            setLineSpacing(0f, 1.3f)
        },
        matchWrap(),
    )
    val btn = pillButton(
        text = getString(R.string.btn_write_new),
        textColor = p.onAccent,
        bg = p.accent,
        tag = "btn_empty_new",
        heightDp = 56f,
        radiusDp = 18f,
        sizeSp = 16.5f,
        hPadDp = 22f,
        rippleColor = p.ripple,
    )
    btn.setOnClickListener { openNewMemo() }
    box.addView(btn)
    return box
}

/** 큰 카드 하나 — 컬러 라벨 띠 · 제목 · 미리보기 · 날짜 · 복사/공유/삭제. */
internal fun MainActivity.buildMemoCard(m: Memo): View {
    val p = palette()
    val labelColor = p.labelColors[AppThemes.clampLabel(m.color)]
    val sp = settings.fontSizeSp.toFloat()

    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = rounded(p.card, 20f, 1.5f, p.divider)
        clipToOutline = true
        isClickable = true
        isFocusable = true
        minimumHeight = dp(88f)
        tag = "memo_card_${m.id}"
        setOnClickListener { openMemo(m.id) }
    }
    val stripe = View(this).apply {
        setBackgroundColor(labelColor)
        tag = "memo_stripe_${m.id}"
    }
    card.addView(stripe, LinearLayout.LayoutParams(dp(8f), MATCH))

    val inner = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14f), dp(12f), dp(12f), dp(6f))
    }
    card.addView(inner, LinearLayout.LayoutParams(0, WRAP, 1f))

    // 제목 줄 + 고정 배지
    val titleRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    titleRow.addView(
        styledText(MemoLogic.displayTitle(m), sp + 1f, p.text, bold = true).apply {
            tag = "memo_card_title_${m.id}"
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        },
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    if (m.pinned) {
        titleRow.addView(
            styledText("★ " + getString(R.string.filter_pinned), 12.5f, p.accent, bold = true).apply {
                tag = "memo_pin_badge_${m.id}"
            },
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(8f) },
        )
    }
    inner.addView(titleRow, matchWrap())

    // 미리보기
    val preview = MemoLogic.previewOf(m)
    if (preview.isNotEmpty()) {
        inner.addView(
            styledText(preview, sp, p.textSecondary).apply {
                tag = "memo_card_body_${m.id}"
                maxLines = 3
                ellipsize = android.text.TextUtils.TruncateAt.END
                setLineSpacing(0f, SettingsStore.lineSpacingMultiplier(settings.lineSpacingStep))
                setPadding(0, dp(4f), 0, 0)
            },
            matchWrap(),
        )
    }

    // 날짜 · 컬러 라벨 이름
    val metaRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(6f), 0, 0)
    }
    metaRow.addView(
        styledText(Formats.shortDateTime(m.updatedAt), 12.5f, p.textMuted).apply {
            tag = "memo_card_date_${m.id}"
        },
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    metaRow.addView(
        styledText("● " + getString(AppThemes.labelNameRes(m.color)), 12.5f, labelColor, bold = true).apply {
            tag = "memo_card_color_${m.id}"
        },
    )
    inner.addView(metaRow, matchWrap())

    // 복사 · 공유 · 삭제
    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(6f), 0, 0)
    }
    val copyBtn = pillButton(
        text = getString(R.string.card_copy), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "card_copy_${m.id}", heightDp = 52f, radiusDp = 14f, sizeSp = 14f, hPadDp = 8f, rippleColor = p.ripple,
    )
    copyBtn.setOnClickListener { copyMemo(m) }
    val shareBtn = pillButton(
        text = getString(R.string.card_share), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "card_share_${m.id}", heightDp = 52f, radiusDp = 14f, sizeSp = 14f, hPadDp = 8f, rippleColor = p.ripple,
    )
    shareBtn.setOnClickListener { shareMemo(m) }
    val deleteBtn = pillButton(
        text = getString(R.string.card_delete), textColor = 0xFFD93A3E.toInt(), bg = p.bgAlt, strokeColor = p.divider,
        tag = "card_delete_${m.id}", heightDp = 52f, radiusDp = 14f, sizeSp = 14f, hPadDp = 8f, rippleColor = p.ripple,
    )
    deleteBtn.setOnClickListener { askDelete(m.id) }
    actions.addView(copyBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
    actions.addView(shareBtn, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(6f) })
    actions.addView(deleteBtn, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(6f) })
    inner.addView(actions, matchWrap())

    return card
}
