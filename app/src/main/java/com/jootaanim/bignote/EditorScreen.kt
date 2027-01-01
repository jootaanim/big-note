package com.jootaanim.bignote

import android.graphics.Paint
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.jootaanim.bignote.MainActivity.Companion.MATCH
import com.jootaanim.bignote.MainActivity.Companion.WRAP

/**
 * ‘새 메모’ 탭 = 편집기.
 * 위에서부터: 헤더(제목·자동 저장 표시·ⓘ) → 가-/가+ 크기 조절·받아쓰기·읽기·체크리스트·고정 →
 * 컬러 라벨 10종(2줄×5개) → 복사·공유·삭제 → 큰 글씨 제목·본문(또는 체크리스트).
 */
internal fun MainActivity.buildEditorScreen(): View {
    val p = palette()
    val draft = currentDraft() ?: newDraft().also { editorDraft = it }
    val sp = settings.fontSizeSp.toFloat()
    val isNew = activeMemoId == null
    val lineMult = SettingsStore.lineSpacingMultiplier(settings.lineSpacingStep)

    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(p.bg)
        setPadding(dp(16f), dp(2f), dp(16f), dp(4f))
        tag = "editor_screen"
    }

    // ── 헤더: 편집 제목 + 자동 저장 표시 + ⓘ ──
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(52f)
        setPadding(dp(4f), dp(2f), dp(2f), dp(2f))
        tag = "header"
    }
    editorHeadingView = styledText(
        getString(if (isNew) R.string.editor_new_title else R.string.editor_edit_title),
        21f, p.text, bold = true,
    ).apply { tag = "editor_heading" }
    head.addView(editorHeadingView, LinearLayout.LayoutParams(WRAP, WRAP))
    editorSavedView = styledText(
        if (activeMemoId != null) getString(R.string.saved_status) else "",
        12f, p.accent, bold = true,
    ).apply {
        tag = "editor_saved"
        setPadding(dp(8f), 0, 0, 0)
        visibility = if (activeMemoId != null) View.VISIBLE else View.GONE
    }
    head.addView(editorSavedView, LinearLayout.LayoutParams(0, WRAP, 1f))
    head.addView(infoButton(), LinearLayout.LayoutParams(dp(52f), dp(52f)))
    col.addView(head, matchWrap())

    // ── 1행 도구: 가- / 크기 / 가+ / 받아쓰기 / 읽기 / 체크리스트 / 고정 ──
    val toolbar = FlowLayout(this, 6f, 6f).apply { tag = "editor_toolbar" }
    val minus = pillButton(
        text = getString(R.string.btn_font_minus), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_font_minus", heightDp = 52f, radiusDp = 14f, sizeSp = 17f, hPadDp = 10f, rippleColor = p.ripple,
    )
    minus.setOnClickListener { changeFontSize(-SettingsStore.FONT_STEP) }
    toolbar.addView(minus)

    editorFontValue = styledText(
        getString(R.string.font_size_value, settings.fontSizeSp), 15f, p.accent, bold = true,
    ).apply {
        gravity = Gravity.CENTER
        tag = "editor_font_value"
        minimumWidth = dp(56f)
        minimumHeight = dp(52f)
    }
    toolbar.addView(editorFontValue)

    val plus = pillButton(
        text = getString(R.string.btn_font_plus), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_font_plus", heightDp = 52f, radiusDp = 14f, sizeSp = 17f, hPadDp = 10f, rippleColor = p.ripple,
    )
    plus.setOnClickListener { changeFontSize(SettingsStore.FONT_STEP) }
    toolbar.addView(plus)

    val dictate = pillButton(
        text = getString(R.string.btn_dictate), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_dictate", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 12f, rippleColor = p.ripple,
    )
    dictate.setOnClickListener { startDictation() }
    toolbar.addView(dictate)

    val read = pillButton(
        text = getString(R.string.btn_read), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_read", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 12f, rippleColor = p.ripple,
    )
    read.setOnClickListener { speakMemo() }
    toolbar.addView(read)

    val checklistBtn = pillButton(
        text = getString(R.string.btn_checklist),
        textColor = if (draft.checklist) p.onAccent else p.text,
        bg = if (draft.checklist) p.accent else p.bgAlt,
        strokeColor = if (draft.checklist) 0 else p.divider,
        tag = "btn_checklist", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 12f, rippleColor = p.ripple,
    )
    checklistBtn.setOnClickListener { toggleChecklist() }
    toolbar.addView(checklistBtn)

    val pinBtn = pillButton(
        text = (if (draft.pinned) "★ " else "") + getString(R.string.btn_pin),
        textColor = if (draft.pinned) p.onAccent else p.text,
        bg = if (draft.pinned) p.accent else p.bgAlt,
        strokeColor = if (draft.pinned) 0 else p.divider,
        tag = "btn_pin", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 12f, rippleColor = p.ripple,
    )
    pinBtn.setOnClickListener { togglePin() }
    toolbar.addView(pinBtn)
    col.addView(toolbar, matchWrap().apply { topMargin = dp(2f) })

    // ── 컬러 라벨 10종 — 2줄 × 5개 균등 그리드, 선택한 색에 ✓ 표시 ──
    val colors = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "editor_colors"
    }
    val perRow = 5
    for (rowIdx in 0 until (AppThemes.LABEL_COUNT + perRow - 1) / perRow) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            tag = "editor_color_row_$rowIdx"
        }
        for (colIdx in 0 until perRow) {
            val i = rowIdx * perRow + colIdx
            if (i >= AppThemes.LABEL_COUNT) break
            val selected = draft.color == i
            val chip = TextView(this).apply {
                text = if (selected) "✓" else ""
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setTextColor(p.labelCheck[i])
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                contentDescription = getString(AppThemes.labelNameRes(i))
                tag = "color_chip_$i"
                background = circleDrawable(
                    p.labelColors[i],
                    if (selected) 3.5f else 0f,
                    if (selected) p.text else 0,
                )
                minimumWidth = dp(52f)
                minimumHeight = dp(52f)
                setOnClickListener { pickColor(i) }
            }
            // 칸은 5등분해 균등 배치하고, 색 동그라미는 52dp 정원으로 가운데 둔다.
            val cell = FrameLayout(this)
            cell.addView(chip, FrameLayout.LayoutParams(dp(52f), dp(52f), Gravity.CENTER))
            row.addView(cell, LinearLayout.LayoutParams(0, dp(52f), 1f))
        }
        colors.addView(row, matchWrap().apply { if (rowIdx > 0) topMargin = dp(2f) })
    }
    col.addView(colors, matchWrap().apply { topMargin = dp(2f) })

    // ── 복사 · 공유 · 삭제 ──
    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val copyBtn = pillButton(
        text = getString(R.string.card_copy), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_editor_copy", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 8f, rippleColor = p.ripple,
    )
    copyBtn.setOnClickListener { currentDraft()?.let { copyMemo(it) } }
    val shareBtn = pillButton(
        text = getString(R.string.card_share), textColor = p.text, bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_editor_share", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 8f, rippleColor = p.ripple,
    )
    shareBtn.setOnClickListener { currentDraft()?.let { shareMemo(it) } }
    val deleteBtn = pillButton(
        text = getString(R.string.card_delete), textColor = 0xFFD93A3E.toInt(), bg = p.bgAlt, strokeColor = p.divider,
        tag = "btn_editor_delete", heightDp = 52f, radiusDp = 14f, sizeSp = 14.5f, hPadDp = 8f, rippleColor = p.ripple,
    )
    deleteBtn.setOnClickListener { deleteFromEditor() }
    actions.addView(copyBtn, LinearLayout.LayoutParams(0, WRAP, 1f))
    actions.addView(shareBtn, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(6f) })
    actions.addView(deleteBtn, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(6f) })
    col.addView(actions, matchWrap().apply { topMargin = dp(2f) })

    // ── 종이 카드: 제목 + 본문(또는 체크리스트) ──
    val paper = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(p.card, 20f, 1.5f, p.divider)
        setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
        tag = "editor_paper"
    }

    val titleView = EditText(this).apply {
        hint = getString(R.string.title_hint)
        setHintTextColor(p.textMuted)
        setTextColor(p.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        typeface = boldTypeface()
        background = null
        setPadding(0, 0, 0, 0)
        includeFontPadding = false
        isSingleLine = true
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        tag = "editor_title_input"
        setText(draft.title)
        setSelection(text.length)
        addTextChangedListener(simpleWatcher { onEditorTextChanged() })
    }
    editorTitleView = titleView
    paper.addView(titleView, matchWrap())

    paper.addView(View(this).apply { setBackgroundColor(p.divider) }, LinearLayout.LayoutParams(MATCH, dp(1f)).apply {
        topMargin = dp(8f)
        bottomMargin = dp(8f)
    })

    val bodyView = EditText(this).apply {
        hint = getString(R.string.content_hint)
        setHintTextColor(p.textMuted)
        setTextColor(p.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        typeface = regularTypeface()
        background = null
        setPadding(0, 0, 0, 0)
        gravity = Gravity.TOP or Gravity.START
        setLineSpacing(0f, lineMult)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        tag = "editor_body_input"
        setText(draft.body)
        setSelection(text.length)
        addTextChangedListener(simpleWatcher { onEditorTextChanged() })
    }
    editorBodyView = bodyView
    paper.addView(
        bodyView,
        LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f },
    )

    // 체크리스트 패널
    val checklistWrap = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "checklist_panel"
        visibility = if (draft.checklist) View.VISIBLE else View.GONE
    }

    val clScroll = ScrollView(this).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        tag = "checklist_scroll"
    }
    val clHost = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "checklist_host"
    }
    checklistHost = clHost
    clScroll.addView(clHost, android.widget.FrameLayout.LayoutParams(MATCH, WRAP))
    checklistWrap.addView(clScroll, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

    val addRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(4f), 0, 0)
    }
    val addInput = EditText(this).apply {
        hint = getString(R.string.checklist_add_hint)
        setHintTextColor(p.textMuted)
        setTextColor(p.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        background = rounded(p.bgAlt, 14f, 1.5f, p.divider)
        setPadding(dp(12f), 0, dp(12f), 0)
        minimumHeight = dp(52f)
        isSingleLine = true
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        tag = "checklist_add_input"
    }
    checklistAddView = addInput
    addRow.addView(addInput, LinearLayout.LayoutParams(0, WRAP, 1f))
    val addBtn = pillButton(
        text = getString(R.string.btn_add), textColor = p.onAccent, bg = p.accent,
        tag = "btn_checklist_add", heightDp = 52f, radiusDp = 14f, sizeSp = 15f, hPadDp = 14f, rippleColor = p.ripple,
    )
    addBtn.setOnClickListener { addChecklistItem() }
    addRow.addView(addBtn, LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(6f) })
    checklistWrap.addView(addRow, matchWrap())
    checklistPanel = checklistWrap

    if (draft.checklist) {
        bodyView.visibility = View.GONE
        paper.addView(checklistWrap, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })
    } else {
        checklistWrap.visibility = View.GONE
        paper.addView(checklistWrap, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })
    }

    col.addView(paper, LinearLayout.LayoutParams(MATCH, 0).apply {
        weight = 1f
        topMargin = dp(4f)
    })

    if (draft.checklist) rebuildChecklist(clHost)
    return col
}

internal fun MainActivity.simpleWatcher(onChange: () -> Unit): TextWatcher =
    object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = onChange()
        override fun afterTextChanged(s: Editable?) {}
    }

/** 체크리스트 항목 줄(큰 체크박스 + 큰 글씨)을 본문에서 다시 만든다. */
internal fun MainActivity.rebuildChecklist(host: LinearLayout) {
    val p = palette()
    host.removeAllViews()
    val draft = editorDraft ?: return
    val items = MemoLogic.checklistItems(draft.body)
    if (items.isEmpty()) {
        host.addView(
            styledText(getString(R.string.checklist_empty), 15f, p.textMuted).apply {
                setPadding(0, dp(8f), 0, dp(8f))
                tag = "checklist_empty"
            },
            matchWrap(),
        )
        return
    }
    val sp = settings.fontSizeSp.toFloat()
    items.forEachIndexed { i, (text, checked) ->
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52f)
            tag = "checklist_item_$i"
        }
        val cb = CheckBox(this).apply {
            isChecked = checked
            minimumWidth = dp(52f)
            minimumHeight = dp(52f)
            contentDescription = text
            tag = "checklist_check_$i"
        }
        cb.setOnCheckedChangeListener { _, isChecked -> toggleChecklistItem(i, isChecked) }
        val tv = styledText(text, sp, p.text).apply {
            tag = "checklist_text_$i"
            if (checked) {
                paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                setTextColor(p.textMuted)
            }
            setPadding(dp(4f), 0, 0, 0)
        }
        row.addView(cb, LinearLayout.LayoutParams(dp(52f), dp(52f)))
        row.addView(tv, LinearLayout.LayoutParams(0, WRAP, 1f))
        row.setOnClickListener { cb.toggle() }
        host.addView(row, matchWrap())
    }
}
