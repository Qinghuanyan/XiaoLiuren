package com.xiaoliuren.app.core

import com.nlf.calendar.Solar

/** 子时换日流派 */
enum class ZishiPolicy(val label: String) {
    /** 通说：子初（23:00）即算次日 */
    ZI_CHU("子初换日（23:00 起算次日）"),

    /** 少数派：夜子时（23:00–23:59）仍属当日 */
    YE_ZI("夜子时不换日（23:00–23:59 仍按当日）"),
}

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val leap: Boolean,
) {
    val monthLabel: String get() = (if (leap) "闰" else "") + "${month}月"
    val fullLabel: String get() = "${year}年${monthLabel}${day}日"
}

object LunarTime {

    /**
     * 公历时刻 → 农历（含子时换日处理）。
     * 23 点按 ZI_CHU 流派进位到次日，可能跨日/跨月/跨年/闰月，由 lunar 库统一处理。
     */
    fun fromSolar(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        policy: ZishiPolicy = ZishiPolicy.ZI_CHU,
    ): LunarDate {
        require(hour in 0..23) { "小时必须在 0..23，收到: $hour" }
        require(minute in 0..59) { "分钟必须在 0..59，收到: $minute" }
        var solar = Solar.fromYmd(year, month, day)
        if (hour == 23 && policy == ZishiPolicy.ZI_CHU) {
            solar = solar.next(1)
        }
        val lunar = solar.lunar
        val rawMonth = lunar.month
        return LunarDate(
            year = lunar.year,
            month = if (rawMonth < 0) -rawMonth else rawMonth,
            day = lunar.day,
            leap = rawMonth < 0,
        )
    }
}
