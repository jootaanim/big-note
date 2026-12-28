package com.jootaanim.bignote

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * 현재 시각 공급자.
 *
 * 메모의 작성·수정 시각이 이 시계만 보고 기록된다. 테스트에서 [overrideNow] 를 바꿔
 * 시각을 주입할 수 있다.
 */
object AppClock {
    @Volatile
    var overrideNow: LocalDateTime? = null

    @Volatile
    var nowProvider: () -> LocalDateTime = { LocalDateTime.now() }

    fun now(): LocalDateTime = overrideNow ?: nowProvider()

    fun nowMillis(): Long = now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun reset() {
        overrideNow = null
        nowProvider = { LocalDateTime.now() }
    }
}

/** epoch millis → LocalDateTime (기기 시간대). */
fun millisToLocalDateTime(millis: Long): LocalDateTime =
    LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault())
