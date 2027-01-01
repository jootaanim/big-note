package com.jootaanim.bignote

/**
 * 메모장의 순수 로직 — 글자 크기 단계, 체크리스트 변환, 검색·필터, 제목·미리보기, 읽기 문장.
 * Android 뷰와 분리해 단위 테스트로 바로 검증한다.
 */
object MemoLogic {

    const val CHECK_OPEN = "[ ] "
    const val CHECK_DONE = "[x] "

    /** 글자 크기를 18~44sp, 2sp 단계로 맞춘다. */
    fun clampFontSize(sp: Int): Int {
        val c = sp.coerceIn(SettingsStore.MIN_FONT_SP, SettingsStore.MAX_FONT_SP)
        val even = c / SettingsStore.FONT_STEP * SettingsStore.FONT_STEP
        return even.coerceIn(SettingsStore.MIN_FONT_SP, SettingsStore.MAX_FONT_SP)
    }

    /** 일반 메모 본문 → 체크리스트 본문. 비어 있지 않은 줄마다 "[ ] " 접두사를 붙인다. */
    fun toChecklist(body: String): String {
        if (body.isEmpty()) return ""
        return body.split("\n").joinToString("\n") { line ->
            when {
                line.startsWith(CHECK_OPEN) || line.startsWith(CHECK_DONE) -> line
                line.isBlank() -> line
                else -> CHECK_OPEN + line.trim()
            }
        }
    }

    /** 체크리스트 본문 → 일반 메모 본문. 접두사를 떼어 낸다. */
    fun fromChecklist(body: String): String =
        body.split("\n").joinToString("\n") { line ->
            when {
                line.startsWith(CHECK_OPEN) -> line.removePrefix(CHECK_OPEN)
                line.startsWith(CHECK_DONE) -> line.removePrefix(CHECK_DONE)
                else -> line
            }
        }

    /** 체크리스트 항목 목록 — (글자, 체크 여부). 빈 줄은 건너뛴다. */
    fun checklistItems(body: String): List<Pair<String, Boolean>> {
        if (body.isEmpty()) return emptyList()
        val out = ArrayList<Pair<String, Boolean>>()
        for (raw in body.split("\n")) {
            val line = raw.trimEnd()
            if (line.isBlank()) continue
            when {
                line.startsWith(CHECK_DONE) -> out.add(line.removePrefix(CHECK_DONE).trim() to true)
                line.startsWith(CHECK_OPEN) -> out.add(line.removePrefix(CHECK_OPEN).trim() to false)
                else -> out.add(line.trim() to false)
            }
        }
        return out
    }

    /** idx 번째 체크리스트 항목의 체크 상태를 바꾼다(줄 순서는 유지). */
    fun toggleChecklistItem(body: String, idx: Int, checked: Boolean): String {
        val lines = body.split("\n").toMutableList()
        var itemIndex = 0
        for (i in lines.indices) {
            val line = lines[i]
            if (line.isBlank()) continue
            val isItem = line.startsWith(CHECK_OPEN) || line.startsWith(CHECK_DONE)
            val text = when {
                line.startsWith(CHECK_DONE) -> line.removePrefix(CHECK_DONE)
                line.startsWith(CHECK_OPEN) -> line.removePrefix(CHECK_OPEN)
                else -> line
            }
            if (itemIndex == idx) {
                lines[i] = (if (checked) CHECK_DONE else CHECK_OPEN) + text
                break
            }
            if (isItem || text.isNotBlank()) itemIndex++
        }
        return lines.joinToString("\n")
    }

    /** 체크리스트 끝에 새 항목을 추가한다. */
    fun appendChecklistItem(body: String, text: String): String {
        val t = text.trim()
        if (t.isEmpty()) return body
        val item = CHECK_OPEN + t
        return if (body.isBlank()) item else body.trimEnd('\n') + "\n" + item
    }

    /** 체크리스트 접두사를 뺀 읽기·공유용 평문. */
    fun plainText(body: String): String =
        body.split("\n").joinToString("\n") { line ->
            when {
                line.startsWith(CHECK_DONE) -> line.removePrefix(CHECK_DONE)
                line.startsWith(CHECK_OPEN) -> line.removePrefix(CHECK_OPEN)
                else -> line
            }
        }

    /** 카드에 보여 줄 제목 — 제목이 비면 본문 첫 줄을 쓴다. */
    fun displayTitle(memo: Memo): String {
        val t = memo.title.trim()
        if (t.isNotEmpty()) return t
        val first = plainText(memo.body).split("\n").firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        if (first.isEmpty()) return ""
        return if (first.length > 28) first.take(28) + "…" else first
    }

    /** 카드 미리보기 — 제목이 있으면 본문을, 없으면 첫 줄을 뺀 나머지 줄을 보여 준다. */
    fun previewOf(memo: Memo, maxChars: Int = 140): String {
        val plain = plainText(memo.body)
        val start = if (memo.title.trim().isNotEmpty()) {
            plain
        } else {
            val lines = plain.split("\n")
            val firstIdx = lines.indexOfFirst { it.isNotBlank() }
            if (firstIdx < 0) "" else lines.drop(firstIdx + 1).joinToString("\n")
        }
        val one = start.replace(Regex("\\s*\\n+\\s*"), "  ·  ").trim()
        return if (one.length > maxChars) one.take(maxChars) + "…" else one
    }

    /** 검색어 + 필터(전체/고정/색상 0..9) 적용 후 정렬 — 고정 먼저, 최신 수정 순. */
    fun filterAndSort(memos: List<Memo>, query: String, filter: String): List<Memo> {
        val q = query.trim().lowercase()
        val filtered = memos.filter { m ->
            val filterOk = when {
                filter == FILTER_ALL -> true
                filter == FILTER_PINNED -> m.pinned
                filter.startsWith(FILTER_COLOR_PREFIX) ->
                    m.color == filter.removePrefix(FILTER_COLOR_PREFIX).toIntOrNull()
                else -> true
            }
            if (!filterOk) return@filter false
            if (q.isEmpty()) true
            else (m.title + "\n" + m.body).lowercase().contains(q)
        }
        return filtered.sortedWith(
            compareByDescending<Memo> { it.pinned }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.id }
        )
    }

    /** 편집기에서 소리 내어 읽을 문장. */
    fun speakText(title: String, body: String): String {
        val t = title.trim()
        val b = plainText(body).trim()
        return when {
            t.isNotEmpty() && b.isNotEmpty() -> "$t. $b"
            t.isNotEmpty() -> t
            else -> b
        }
    }

    /** 공유·복사용 문장. */
    fun shareText(title: String, body: String): String {
        val t = title.trim()
        val b = plainText(body)
        return when {
            t.isNotEmpty() && b.isNotBlank() -> "$t\n$b"
            t.isNotEmpty() -> t
            else -> b
        }
    }

    const val FILTER_ALL = "all"
    const val FILTER_PINNED = "pinned"
    const val FILTER_COLOR_PREFIX = "c"
}
