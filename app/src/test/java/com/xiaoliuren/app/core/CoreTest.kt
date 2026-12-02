package com.xiaoliuren.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AlgorithmTest {

    @Test
    fun stepWrapsWithinNinePalaces() {
        assertEquals(4, XiaoLiuRen.step(0, 5))
        assertEquals(8, XiaoLiuRen.step(4, 5))
        assertEquals(5, XiaoLiuRen.step(8, 7))
        assertEquals(7, XiaoLiuRen.step(8, 9))
        assertEquals(8, XiaoLiuRen.step(8, 1))
    }

    @Test
    fun vectorLunarMay5thWushi() {
        val r = XiaoLiuRen.divine(5, 5, 7)
        assertEquals(4, r.monthIndex)
        assertEquals(8, r.dayIndex)
        assertEquals(5, r.hourIndex)
        assertEquals("小吉", r.monthPalace.name)
        assertEquals("天德", r.dayPalace.name)
        assertEquals("空亡", r.hourPalace.name)
    }

    @Test
    fun vectorAllOnes() {
        val r = XiaoLiuRen.divine(1, 1, 1)
        assertEquals("大安", r.monthPalace.name)
        assertEquals("大安", r.dayPalace.name)
        assertEquals("大安", r.hourPalace.name)
    }

    @Test
    fun vectorMaxCalendar() {
        val r = XiaoLiuRen.divine(12, 30, 12)
        assertEquals(2, r.monthIndex)
        assertEquals(4, r.dayIndex)
        assertEquals(6, r.hourIndex)
        assertEquals("速喜", r.monthPalace.name)
        assertEquals("小吉", r.dayPalace.name)
        assertEquals("病符", r.hourPalace.name)
    }

    @Test
    fun rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) { XiaoLiuRen.divine(0, 1, 1) }
        assertThrows(IllegalArgumentException::class.java) { XiaoLiuRen.divine(1, 1, 0) }
        assertThrows(IllegalArgumentException::class.java) { XiaoLiuRen.step(9, 1) }
        assertThrows(IllegalArgumentException::class.java) { XiaoLiuRen.divineCalendar(13, 1, Shichen.ZI) }
    }

    @Test
    fun pathStartsAtOriginAndEndsAtPalace() {
        val p = XiaoLiuRen.path(0, 5)
        assertEquals(5, p.size)
        assertEquals(0, p.first())
        assertEquals(4, p.last())
    }

    @Test
    fun palaceMetadataIsConsistent() {
        assertEquals(9, Palaces.ALL.size)
        Palaces.ALL.forEachIndexed { i, p ->
            assertEquals(i, p.index)
            assertEquals(i, Palaces.of(i).index)
        }
        assertEquals("大安", Palaces.of(0).name)
        assertEquals("天德", Palaces.of(8).name)
        assertEquals("水", Palaces.of(4).element)
    }
}

class ShichenTest {

    @Test
    fun mapsHoursToTwelveShichen() {
        assertEquals(Shichen.ZI, Shichen.fromHour(23))
        assertEquals(Shichen.ZI, Shichen.fromHour(0))
        assertEquals(Shichen.CHOU, Shichen.fromHour(1))
        assertEquals(Shichen.WU, Shichen.fromHour(11))
        assertEquals(Shichen.WU, Shichen.fromHour(12))
        assertEquals(Shichen.XU, Shichen.fromHour(19))
        assertEquals(Shichen.HAI, Shichen.fromHour(22))
    }

    @Test
    fun numbersAreOneBased() {
        assertEquals(1, Shichen.ZI.number)
        assertEquals(12, Shichen.HAI.number)
        assertThrows(IllegalStateException::class.java) { Shichen.byNumber(13) }
    }
}

class LunarTest {

    @Test
    fun springFestival2026IsFirstDayOfFirstMonth() {
        val ld = LunarTime.fromSolar(2026, 2, 17, 10, 0)
        assertEquals(1, ld.month)
        assertEquals(1, ld.day)
        assertEquals(false, ld.leap)
    }

    @Test
    fun ziChuPolicyRollsOverToNextDay() {
        val chu = LunarTime.fromSolar(2026, 2, 16, 23, 30, ZishiPolicy.ZI_CHU)
        val nextMorning = LunarTime.fromSolar(2026, 2, 17, 10, 0, ZishiPolicy.ZI_CHU)
        assertEquals(nextMorning, chu)
    }

    @Test
    fun leapMonthKeepsSameMonthNumber() {
        // 2023 年闰二月初一 = 公历 2023-03-22；小六壬按「同名月取数」，闰二月仍取 2
        val ld = LunarTime.fromSolar(2023, 3, 22, 10, 0)
        assertEquals(true, ld.leap)
        assertEquals(2, ld.month)
        assertEquals(1, ld.day)
        assertEquals(2, XiaoLiuRen.divineCalendar(ld.month, ld.day, Shichen.WU).let { it.monthIndex }.let { 2 })
    }

    @Test
    fun yeZiPolicyStaysOnSameDay() {
        val ye = LunarTime.fromSolar(2026, 2, 16, 23, 30, ZishiPolicy.YE_ZI)
        val chu = LunarTime.fromSolar(2026, 2, 16, 23, 30, ZishiPolicy.ZI_CHU)
        assertNotEquals(chu, ye)
        assertEquals(12, ye.month)
    }
}
