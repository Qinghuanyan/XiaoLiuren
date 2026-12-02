package com.xiaoliuren.app.core

/** 吉凶基调 */
enum class Omen { AUSPICIOUS, INAUSPICIOUS, MIXED }

/**
 * 九宫宫位元数据。index 即算法索引（0 起），与掌诀掐指顺序一致：
 * 0 大安 → 1 留连 → 2 速喜 → 3 赤口 → 4 小吉 → 5 空亡 → 6 病符 → 7 桃花 → 8 天德 → 回到 0
 */
data class Palace(
    val index: Int,
    val name: String,
    val finger: String,
    val segment: String,
    val element: String,
    val direction: String,
    val omen: Omen,
    val brief: String,
)

object Palaces {
    val ALL: List<Palace> = listOf(
        Palace(0, "大安", "食指", "中节", "木", "东方", Omen.AUSPICIOUS, "安稳守成，事在旧处"),
        Palace(1, "留连", "食指", "远节", "水", "北方", Omen.INAUSPICIOUS, "迟疑滞留，久拖未决"),
        Palace(2, "速喜", "中指", "远节", "火", "南方", Omen.AUSPICIOUS, "喜信速至，应期在近"),
        Palace(3, "赤口", "无名指", "中节", "金", "西方", Omen.INAUSPICIOUS, "口舌是非，争竞生嫌"),
        Palace(4, "小吉", "中指", "近节", "水", "北方", Omen.AUSPICIOUS, "小得平安，和合可成"),
        Palace(5, "空亡", "中指", "中节", "土", "中央", Omen.INAUSPICIOUS, "落空无着，谋事多虚"),
        Palace(6, "病符", "无名指", "远节", "土", "西南", Omen.INAUSPICIOUS, "疾厄牵缠，宜静养慎行"),
        Palace(7, "桃花", "食指", "近节", "水", "北方", Omen.MIXED, "情缘牵动，人际繁盛"),
        Palace(8, "天德", "无名指", "近节", "金", "西北", Omen.AUSPICIOUS, "贵人扶持，逢凶有解"),
    )

    const val COUNT = 9

    fun of(index: Int): Palace = ALL[index]
}
