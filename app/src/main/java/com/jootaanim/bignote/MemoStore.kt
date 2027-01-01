package com.jootaanim.bignote

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 메모 한 건. color 는 0..9 컬러 라벨, checklist 는 체크리스트 모드 여부. */
data class Memo(
    val id: Long = 0L,
    val title: String = "",
    val body: String = "",
    val color: Int = 0,
    val pinned: Boolean = false,
    val checklist: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

/**
 * 메모 저장소 — 전부 기기 안 SharedPreferences(JSON)에만 저장한다.
 * 서버·계정·분석 도구가 없다.
 */
class MemoStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun all(): List<Memo> {
        val raw = prefs.getString(KEY_MEMOS, null) ?: return emptyList()
        return runCatching { parse(raw) }.getOrDefault(emptyList())
    }

    fun get(id: Long): Memo? = all().firstOrNull { it.id == id }

    /** 새 메모면 id 를 새로 매기고, 있으면 교체한다. 저장된 메모를 돌려준다. */
    fun save(memo: Memo): Memo {
        val list = all().toMutableList()
        val idx = list.indexOfFirst { it.id == memo.id && memo.id != 0L }
        val saved = if (memo.id == 0L) {
            memo.copy(id = nextId(list))
        } else {
            memo
        }
        if (idx >= 0) list[idx] = saved else list.add(saved)
        persist(list)
        return saved
    }

    fun delete(id: Long) {
        val list = all().filter { it.id != id }
        persist(list)
    }

    fun clear() {
        prefs.edit().remove(KEY_MEMOS).commit()
    }

    private fun nextId(list: List<Memo>): Long = (list.maxOfOrNull { it.id } ?: 0L) + 1L

    private fun persist(list: List<Memo>) {
        prefs.edit().putString(KEY_MEMOS, serialize(list)).commit()
    }

    private fun serialize(list: List<Memo>): String {
        val arr = JSONArray()
        for (m in list) {
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("title", m.title)
                    .put("body", m.body)
                    .put("color", m.color)
                    .put("pinned", m.pinned)
                    .put("checklist", m.checklist)
                    .put("createdAt", m.createdAt)
                    .put("updatedAt", m.updatedAt)
            )
        }
        return arr.toString()
    }

    private fun parse(raw: String): List<Memo> {
        val arr = JSONArray(raw)
        val out = ArrayList<Memo>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                Memo(
                    id = o.optLong("id", 0L),
                    title = o.optString("title", ""),
                    body = o.optString("body", ""),
                    color = AppThemes.clampLabel(o.optInt("color", 0)),
                    pinned = o.optBoolean("pinned", false),
                    checklist = o.optBoolean("checklist", false),
                    createdAt = o.optLong("createdAt", 0L),
                    updatedAt = o.optLong("updatedAt", 0L),
                )
            )
        }
        return out
    }

    companion object {
        const val PREFS_NAME = "big_note_memos"
        const val KEY_MEMOS = "memos_json"
    }
}
