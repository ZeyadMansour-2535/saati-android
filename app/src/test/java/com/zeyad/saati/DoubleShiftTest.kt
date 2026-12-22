package com.zeyad.saati

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «ضبل» بيتكتب على اليوم اللي ساعاته تعدّي أقصى يوم عادي (10 ساعات) زي تعريف الشيت. */
class DoubleShiftTest {

    @Test
    fun normalDaysAreNotDouble() {
        assertFalse(isDoubleShift("8.67"))
        assertFalse(isDoubleShift("9.25"))
        assertFalse(isDoubleShift("10.00"))
        assertFalse(isDoubleShift("2.67"))
        assertFalse(isDoubleShift(""))
        assertFalse(isDoubleShift(null))
    }

    @Test
    fun aDoubleShiftIsFifteenHours() {
        assertTrue(isDoubleShift("15.00"))
        assertTrue(isDoubleShift("14.5"))
        assertTrue(isDoubleShift("10.5"))
    }

    @Test
    fun arabicDigitsAndCommasReadTheSame() {
        assertEquals(15.0, parseNum("١٥٫٠٠")!!, 0.001)
        assertEquals(8.67, parseNum("8,67")!!, 0.001)
        assertEquals(8.67, parseNum(" 8.67 ")!!, 0.001)
        assertNull(parseNum(""))
        assertNull(parseNum("اجازه"))
    }

    @Test
    fun dayLogCarriesTheTag() {
        val double = DayLog("2026-12-22", "12/22", "10:30ص", "1:00ص", "14.50", false)
        val normal = DayLog("2026-12-21", "12/21", "4:40م", "1:10ص", "8.50", false)
        assertTrue(double.double)
        assertFalse(normal.double)
    }

    @Test
    fun overnightHoursAreComputedForTheOpenShift() {
        val a = parseT("10:30ص")!!
        val b = parseT("1:00ص")!!
        val am = minutesOf(to24(a.h, a.m, a.p))!!
        val bm = minutesOf(to24(b.h, b.m, b.p))!!
        var d = bm - am
        if (d <= 0) d += 24 * 60
        assertEquals(14.5, d / 60.0, 0.001)
        assertTrue(isDoubleShift(String.format(java.util.Locale.US, "%.2f", d / 60.0)))
    }
}
