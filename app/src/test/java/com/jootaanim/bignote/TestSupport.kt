package com.jootaanim.bignote

import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

/** 테스트 공용 도우미 — 태그로 뷰 찾기, 화면의 모든 글자 모으기, 액티비티 실행. */

fun findTag(root: View, tag: String): View? {
    if (root.tag == tag) return root
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            findTag(root.getChildAt(i), tag)?.let { return it }
        }
    }
    return null
}

fun findAllTags(root: View, prefix: String, out: MutableList<View> = ArrayList()): List<View> {
    val t = root.tag
    if (t is String && t.startsWith(prefix)) out.add(root)
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) findAllTags(root.getChildAt(i), prefix, out)
    }
    return out
}

fun collectTexts(v: View, out: MutableList<String>) {
    if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
    if (v is ViewGroup) {
        for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }
}

fun appContext(): Context = ApplicationProvider.getApplicationContext()

fun clearPrefs() {
    appContext().getSharedPreferences(SettingsStore.PREFS_NAME, Context.MODE_PRIVATE)
        .edit().clear().commit()
    appContext().getSharedPreferences(MemoStore.PREFS_NAME, Context.MODE_PRIVATE)
        .edit().clear().commit()
    appContext().getSharedPreferences("billing_prefs", Context.MODE_PRIVATE)
        .edit().clear().commit()
}

fun idle(rounds: Int = 3) {
    repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
}

fun launchMain(): MainActivity {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    idle()
    return controller.get()
}

fun clickTag(root: View, tag: String) {
    val v = findTag(root, tag) ?: error("view not found: $tag")
    v.performClick()
    idle()
}

fun layoutActivity(act: MainActivity, width: Int = 1080, height: Int = 1920) {
    val decor = act.window.decorView
    decor.measure(
        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
    )
    decor.layout(0, 0, width, height)
    idle()
}

/** 목록 화면 검증용 — 예시 메모 몇 건을 저장소에 넣는다. */
fun seedSampleMemos(now: Long = 1_800_000_000_000L): List<Memo> {
    val store = MemoStore(appContext())
    store.clear()
    val m1 = store.save(
        Memo(
            title = "장보기 목록",
            body = "우유 2개\n계란 한 판\n바나나",
            color = 1, pinned = true, checklist = false,
            createdAt = now - 3_600_000, updatedAt = now - 3_600_000,
        )
    )
    val m2 = store.save(
        Memo(
            title = "병원 예약",
            body = "12월 30일 오전 10시\n정형외과 3층",
            color = 3, pinned = false, checklist = false,
            createdAt = now - 10_800_000, updatedAt = now - 10_800_000,
        )
    )
    val m3 = store.save(
        Memo(
            title = "아이들 준비물",
            body = "[x] 체육복\n[ ] 색연필",
            color = 2, pinned = false, checklist = true,
            createdAt = now - 7_200_000, updatedAt = now - 7_200_000,
        )
    )
    val m4 = store.save(
        Memo(
            title = "오늘의 한 줄",
            body = "천천히 가도 괜찮아요.",
            color = 4, pinned = false, checklist = false,
            createdAt = now - 1_000, updatedAt = now - 1_000,
        )
    )
    return listOf(m1, m2, m3, m4)
}
