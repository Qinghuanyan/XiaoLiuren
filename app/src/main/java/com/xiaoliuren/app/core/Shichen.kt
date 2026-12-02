package com.xiaoliuren.app.core

/** 十二时辰，number 即该步的输入数字（子 = 1） */
enum class Shichen(val number: Int, val label: String, val range: String) {
    ZI(1, "子时", "23:00–00:59"),
    CHOU(2, "丑时", "01:00–02:59"),
    YIN(3, "寅时", "03:00–04:59"),
    MAO(4, "卯时", "05:00–06:59"),
    CHEN(5, "辰时", "07:00–08:59"),
    SI(6, "巳时", "09:00–10:59"),
    WU(7, "午时", "11:00–12:59"),
    WEI(8, "未时", "13:00–14:59"),
    SHEN(9, "申时", "15:00–16:59"),
    YOU(10, "酉时", "17:00–18:59"),
    XU(11, "戌时", "19:00–20:59"),
    HAI(12, "亥时", "21:00–22:59");

    companion object {
        fun byNumber(n: Int): Shichen =
            entries.firstOrNull { it.number == n } ?: error("时辰序号必须在 1..12，收到: $n")

        /** 由 24 小时制小时数判定时辰（23 点与 0 点均属子时） */
        fun fromHour(hour: Int): Shichen {
            require(hour in 0..23) { "小时必须在 0..23，收到: $hour" }
            return byNumber(((hour + 1) % 24) / 2 + 1)
        }
    }
}
