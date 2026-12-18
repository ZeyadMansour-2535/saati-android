package com.zeyad.saati

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** المواعيد اللي طلبها بالظبط: حضور 5/6/7 بالليل، وانصراف 1:10 و 1:30 بعد منتصف يوم الشيفت. */
class NudgeTest {

    @Test
    fun checkinNudgesAreFiveSixSevenPm() {
        assertEquals(listOf(17, 18, 19), CHECKIN_NUDGE_HOURS.toList())
    }

    @Test
    fun checkoutNudgesAreOneTenAndOneThirty() {
        assertEquals(listOf(10, 30), CHECKOUT_NUDGE_MINUTES.toList())
        assertEquals(1, CHECKOUT_NUDGE_HOUR)
        for (m in CHECKOUT_NUDGE_MINUTES) assertTrue("minute $m out of range", m in 0..59)
    }

    @Test
    fun theDayRollsAtTwoNotMidnight() {
        assertTrue(useYesterdayShift(0))
        assertTrue(useYesterdayShift(1))
        assertFalse(useYesterdayShift(2))
        assertFalse(useYesterdayShift(12))
        assertFalse(useYesterdayShift(23))
    }

    @Test
    fun archiveMonthsOrderNewestFirst() {
        val months = listOf("1/2026", "12/2026", "11/2026")
        val sorted = months.sortedByDescending { monthKey(it) }
        assertEquals(listOf("12/2026", "11/2026", "1/2026"), sorted)
        assertEquals(202612, monthKey("12/2026"))
        assertEquals(0, monthKey("مش شهر"))
    }
}
