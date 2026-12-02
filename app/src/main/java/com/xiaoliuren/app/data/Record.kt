package com.xiaoliuren.app.data

/** 一次起课的历史记录 */
data class Record(
    val id: Long,
    val timestamp: Long,
    val mode: String,
    val note: String,
    val monthIndex: Int,
    val dayIndex: Int,
    val hourIndex: Int,
    val topic: String = "综合",
)
