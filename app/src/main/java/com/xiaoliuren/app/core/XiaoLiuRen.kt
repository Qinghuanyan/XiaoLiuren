package com.xiaoliuren.app.core

/** 一次起课的落宫结果（索引 0..8） */
data class Divination(
    val monthIndex: Int,
    val dayIndex: Int,
    val hourIndex: Int,
) {
    val monthPalace: Palace get() = Palaces.of(monthIndex)
    val dayPalace: Palace get() = Palaces.of(dayIndex)
    val hourPalace: Palace get() = Palaces.of(hourIndex)
}

/**
 * 九宫小六壬算法内核（纯 Kotlin，无 Android 依赖）。
 *
 * 规则：
 *  1. 三步：月 → 日 → 时，前一步落宫即后一步起宫；
 *  2. 起宫本身计作第 1 位；
 *  3. 落宫 = (起宫索引 + 次数 - 1) mod 9；
 *  4. 第一次起宫固定为大安（索引 0）。
 */
object XiaoLiuRen {

    /** 单步落宫 */
    fun step(startIndex: Int, count: Int): Int {
        require(startIndex in 0 until Palaces.COUNT) { "起宫索引越界: $startIndex" }
        require(count >= 1) { "计数必须大于等于 1，收到: $count" }
        return (startIndex + count - 1) % Palaces.COUNT
    }

    /** 单步计数路径（首项 = 起宫，末项 = 落宫，长度 = count） */
    fun path(startIndex: Int, count: Int): List<Int> {
        require(startIndex in 0 until Palaces.COUNT) { "起宫索引越界: $startIndex" }
        require(count >= 1) { "计数必须大于等于 1，收到: $count" }
        return (0 until count).map { (startIndex + it) % Palaces.COUNT }
    }

    /**
     * 三数起课（月、日、时；或用户自报三数）。
     * 三数均需 >= 1；建议 UI 层限制在 1..99。
     */
    fun divine(first: Int, second: Int, third: Int): Divination {
        val a = step(0, first)
        val b = step(a, second)
        val c = step(b, third)
        return Divination(a, b, c)
    }

    /** 农历月 + 农历日 + 时辰序号（1..12）起课 */
    fun divineCalendar(lunarMonth: Int, lunarDay: Int, shichen: Shichen): Divination {
        require(lunarMonth in 1..12) { "农历月必须在 1..12，收到: $lunarMonth" }
        require(lunarDay in 1..30) { "农历日必须在 1..30，收到: $lunarDay" }
        return divine(lunarMonth, lunarDay, shichen.number)
    }
}
