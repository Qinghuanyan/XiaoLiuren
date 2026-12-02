package com.xiaoliuren.app.core

/** 五行 */
enum class Wuxing(val label: String) {
    MU("木"), HUO("火"), TU("土"), JIN("金"), SHUI("水");

    companion object {
        fun of(label: String): Wuxing = entries.first { it.label == label }
    }
}

/** 两宫五行关系（from 对 to） */
enum class Relation {
    SHENG_OUT, // from 生 to：前推后
    SHENG_IN,  // to 生 from：后助前
    KE_OUT,    // from 克 to：前压后
    KE_IN,     // to 克 from：后制前
    SAME,      // 比和
}

private val SHENG = mapOf(
    Wuxing.MU to Wuxing.HUO,
    Wuxing.HUO to Wuxing.TU,
    Wuxing.TU to Wuxing.JIN,
    Wuxing.JIN to Wuxing.SHUI,
    Wuxing.SHUI to Wuxing.MU,
)

private val KE = mapOf(
    Wuxing.MU to Wuxing.TU,
    Wuxing.TU to Wuxing.SHUI,
    Wuxing.SHUI to Wuxing.HUO,
    Wuxing.HUO to Wuxing.JIN,
    Wuxing.JIN to Wuxing.MU,
)

fun relation(from: Wuxing, to: Wuxing): Relation = when {
    from == to -> Relation.SAME
    SHENG[from] == to -> Relation.SHENG_OUT
    SHENG[to] == from -> Relation.SHENG_IN
    KE[from] == to -> Relation.KE_OUT
    else -> Relation.KE_IN
}

/**
 * 断语（自撰现代口径，非古籍原文）。
 * 分层：①三宫定位 ②五行生克 ③总评 ④应期 ⑤建议。
 */
data class Reading(
    val summary: String,
    val summaryNote: String,
    val monthLine: String,
    val dayLine: String,
    val hourLine: String,
    val flow: String,
    val timing: String,
    val advice: String,
    val topicLabel: String = "综合",
    val topicLine: String = "",
)

object Reader {

    private fun score(p: Palace): Int = when (p.omen) {
        Omen.AUSPICIOUS -> 1
        Omen.MIXED -> 0
        Omen.INAUSPICIOUS -> -1
    }

    private fun wuxing(p: Palace) = Wuxing.of(p.element)

    fun read(div: Divination, topic: Topic = Topic.GENERAL): Reading {
        val m = div.monthPalace
        val d = div.dayPalace
        val h = div.hourPalace
        val score = score(m) + score(d) + score(h)

        val md = relation(wuxing(m), wuxing(d))
        val dh = relation(wuxing(d), wuxing(h))
        val hm = relation(wuxing(h), wuxing(m))

        val summary = when {
            hm == Relation.KE_OUT -> "收局受制"
            hm == Relation.SHENG_OUT -> "有始有终"
            score >= 2 -> "顺遂"
            score == 1 -> "小成"
            score == 0 -> "平中带变"
            score >= -1 && score(h) > 0 -> "先难后成"
            else -> "多阻"
        }

        val summaryNote = when (summary) {
            "收局受制" -> "开局能起，收尾被压，成事要看怎么退。"
            "有始有终" -> "结果反过来托住起因，做到底比半途停划算。"
            "顺遂" -> "三宫皆吉，少阻少耗。"
            "小成" -> "有吉有平，得小利，别加码。"
            "平中带变" -> "不吉不凶，变数在自己怎么走。"
            "先难后成" -> "起手卡，后面有转。"
            else -> "阻多于助，硬推易折。"
        }

        val monthLine = "月宫 ${m.name}（${m.element}）：事起于${m.brief}。"
        val dayLine = "日宫 ${d.name}（${d.element}）：眼下${d.brief}。"
        val hourLine = "时宫 ${h.name}（${h.element}）：落于${h.brief}。"

        val flow = buildString {
            append("月→日：${wuxing(m).label}${relWord(md)}${wuxing(d).label}，${relNote(md)}")
            append("；日→时：${wuxing(d).label}${relWord(dh)}${wuxing(h).label}，${relNote(dh)}")
            append("；时→月：${wuxing(h).label}${relWord(hm)}${wuxing(m).label}，${closingNote(hm)}")
        }

        val timing = timingOf(div.hourIndex)
        val advice = adviceOf(summary)

        val topicLine = topicLine(topic, h)

        return Reading(summary, summaryNote, monthLine, dayLine, hourLine, flow, timing, advice, topic.label, topicLine)
    }

    private fun relWord(r: Relation): String = when (r) {
        Relation.SHENG_OUT -> "生"
        Relation.SHENG_IN -> "受生于"
        Relation.KE_OUT -> "克"
        Relation.KE_IN -> "受克于"
        Relation.SAME -> "同于"
    }

    private fun relNote(r: Relation): String = when (r) {
        Relation.SHENG_OUT -> "前推后，顺势"
        Relation.SHENG_IN -> "后助前，得外力"
        Relation.KE_OUT -> "前压后，过程受力"
        Relation.KE_IN -> "后制前，中途受阻"
        Relation.SAME -> "同气，平顺"
    }

    private fun closingNote(r: Relation): String = when (r) {
        Relation.KE_OUT -> "结果压制起因，收尾要留后手"
        Relation.SHENG_OUT -> "结果回护起因，可做到底"
        Relation.SHENG_IN -> "起因反哺结果，越收越稳"
        Relation.KE_IN -> "起因拖着结果，宜先了旧事"
        Relation.SAME -> "首尾同气，平收"
    }

    /** 事类断语：按时宫吉凶给该事类的落点（自撰口径） */
    private fun topicLine(topic: Topic, h: Palace): String {
        val auspicious = h.omen == Omen.AUSPICIOUS
        val mixed = h.omen == Omen.MIXED
        return when (topic) {
            Topic.GENERAL -> "所问未细，以时宫定成败：${h.brief}。"
            Topic.WEALTH -> when {
                auspicious -> "财务：有着落，宜守成，不宜加码。"
                mixed -> "财务：小财可图，大财勿动。"
                else -> "财务：有耗，勿投勿借，先护住本金。"
            }
            Topic.LOVE -> when {
                auspicious -> "感情：和合可成，有人从中牵线。"
                mixed -> "感情：有意但未定，别急着摊牌。"
                else -> "感情：牵而未定，追问易生嫌隙。"
            }
            Topic.CAREER -> when {
                auspicious -> "事业：可进，宜在贵人处落定。"
                mixed -> "事业：可动但需第二手准备。"
                else -> "事业：此路暂塞，先做手上能收尾的事。"
            }
            Topic.HEALTH -> when {
                auspicious -> "健康：无大碍，调养即可。"
                mixed -> "健康：小症反复，忌拖。"
                else -> "健康：宜早查，勿以轻症自解。"
            }
            Topic.TRAVEL -> when {
                auspicious -> "出行：顺，宜早不宜迟。"
                mixed -> "出行：可成，行前再核一遍细节。"
                else -> "出行：阻，改期比硬走省事。"
            }
            Topic.LOST -> when {
                auspicious -> "失物：可寻回，问旧处与近人。"
                mixed -> "失物：线索在，需主动问。"
                else -> "失物：多半落空，别再耗在这件上。"
            }
        }
    }

    private fun timingOf(hourIndex: Int): String = when (hourIndex) {
        2, 4 -> "应期近，数日内见分晓"
        0, 8 -> "应期稍缓，半月上下"
        1, 6 -> "应期迟，一月上下，且易反复"
        3 -> "应期待对方先动，宜避口舌"
        7 -> "应期随人，待有人牵动"
        else -> "暂无应期，此问宜暂缓，另择时再起"
    }

    private fun adviceOf(summary: String): String = when (summary) {
        "顺遂" -> "可进，宜速定，不必再议。"
        "有始有终" -> "可放手做，结果有回护。"
        "收局受制" -> "开局可动，收尾留后手：先谈条件再投入。"
        "小成" -> "可做，但只求小成，别加码。"
        "平中带变" -> "先不动，等一个明确信号再动。"
        "先难后成" -> "开头会卡，扛过去有转机。"
        else -> "暂缓；先清掉眼前的口舌与杂事。"
    }
}
