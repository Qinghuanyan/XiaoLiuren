package com.xiaoliuren.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WuxingTest {

    @Test
    fun shengCycle() {
        assertEquals(Relation.SHENG_OUT, relation(Wuxing.MU, Wuxing.HUO))
        assertEquals(Relation.SHENG_OUT, relation(Wuxing.SHUI, Wuxing.MU))
        assertEquals(Relation.SHENG_IN, relation(Wuxing.HUO, Wuxing.MU))
    }

    @Test
    fun keCycle() {
        assertEquals(Relation.KE_OUT, relation(Wuxing.MU, Wuxing.TU))
        assertEquals(Relation.KE_OUT, relation(Wuxing.TU, Wuxing.SHUI))
        assertEquals(Relation.KE_IN, relation(Wuxing.SHUI, Wuxing.TU))
    }

    @Test
    fun sameElement() {
        assertEquals(Relation.SAME, relation(Wuxing.JIN, Wuxing.JIN))
    }
}

class ReadingTest {

    @Test
    fun allAuspiciousIsShunSui() {
        val r = Reader.read(XiaoLiuRen.divine(1, 1, 1)) // 大安 / 大安 / 大安
        assertEquals("顺遂", r.summary)
        assertTrue(r.advice.contains("可进"))
    }

    @Test
    fun goodStartBadEndIsShouJuShouZhi() {
        // 5/5/7 → 小吉(水,吉) / 天德(金,吉) / 空亡(土,凶)：土克水 → 收局受制
        val r = Reader.read(XiaoLiuRen.divine(5, 5, 7))
        assertEquals("收局受制", r.summary)
        assertTrue(r.flow.contains("克"))
        assertTrue(r.timing.isNotEmpty())
    }

    @Test
    fun allBadIsDuoZu() {
        // 3/5/7 → 速喜(吉) / 病符(凶) / 赤口(凶)
        val r = Reader.read(XiaoLiuRen.divine(3, 5, 7))
        assertEquals("多阻", r.summary)
    }

    @Test
    fun readingAlwaysHasAllFields() {
        for (a in 1..12 step 3) {
            for (b in 1..30 step 7) {
                for (c in 1..12 step 5) {
                    val r = Reader.read(XiaoLiuRen.divine(a, b, c))
                    assertTrue(r.summary.isNotEmpty())
                    assertTrue(r.monthLine.isNotEmpty())
                    assertTrue(r.flow.isNotEmpty())
                    assertTrue(r.timing.isNotEmpty())
                    assertTrue(r.advice.isNotEmpty())
                }
            }
        }
    }
}
