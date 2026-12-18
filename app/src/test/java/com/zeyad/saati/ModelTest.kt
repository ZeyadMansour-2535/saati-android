package com.zeyad.saati

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الـ JSON ده نفس شكل اللي buildPayload_/getDashboard بيرجّعه من Apps Script،
 * عشان نتأكد إن أسماء الحقول والقراءة مطابقة للسيرفر.
 */
private val SAMPLE = """
{
  "ok": true,
  "error": "",
  "updated": "23:58",
  "data": {
    "month": "12/2026",
    "hours": "123.45",
    "rate": "13.3333",
    "pay": "1,646.00",
    "payNet": "1,681.00",
    "left300": "176.55",
    "left208": "84.55",
    "pay300": "4,000.00",
    "pay208": "2,773.33",
    "pct": 41,
    "offDays": 3,
    "offMarked": 1,
    "offDates": "2026-12-02,2026-12-05,2026-12-08",
    "shift": {
      "today": "2026-12-18",
      "yesterday": "2026-12-17",
      "now": "23:58",
      "in": "5:05م",
      "out": "",
      "yIn": "10:00ص",
      "yOut": "1:00ص",
      "openYesterday": false,
      "vacation": false,
      "nudgeIn": false,
      "nudgeOut": false
    },
    "missing": [{"date": "2026-12-03", "label": "12/3"}],
    "days": [{"date": "2026-12-17", "label": "12/17", "in": "5:05", "out": "1:00", "hours": "7.9", "vac": false}],
    "vacations": [{"date": "2026-12-05", "label": "12/5"}]
  },
  "plan": {
    "target": "4,300",
    "hoursLeft": "198.5",
    "daysLeft": "13",
    "line": "محتاج 15.3 ساعة في اليوم|من غير أيام ضبل",
    "sub": "يعني 198.5 ساعة كمان",
    "mode": "normal"
  },
  "lang": "ar",
  "tasks": [
    {"row": 2, "date": "2026-12-18", "time": "20:00", "task": "كويز", "done": false, "doneDate": "", "today": true},
    {"row": 3, "date": "2026-12-12", "time": "", "task": "مكالمة", "done": true, "doneDate": "2026-12-12", "today": false}
  ],
  "archive": {"month": "11/2026", "until": "2026-12-05"}
}
"""

class ModelTest {

    private fun payload(): Payload = parsePayload(JSONObject(SAMPLE.trimIndent()))

    @Test
    fun readsEveryDashboardField() {
        val p = payload()
        assertTrue(p.ok)
        assertEquals("23:58", p.updated)
        assertEquals("12/2026", p.data.month)
        assertEquals("123.45", p.data.hours)
        assertEquals("13.3333", p.data.rate)
        assertEquals("1,646.00", p.data.pay)
        assertEquals("1,681.00", p.data.payNet)
        assertEquals("176.55", p.data.left300)
        assertEquals("84.55", p.data.left208)
        assertEquals("4,000.00", p.data.pay300)
        assertEquals("2,773.33", p.data.pay208)
        assertEquals(41, p.data.pct)
        assertEquals(3, p.data.offDays ?: -1)
        assertEquals(1, p.data.offMarked ?: -1)
    }

    @Test
    fun readsShiftAndDays() {
        val p = payload()
        assertEquals("2026-12-18", p.data.shift.today)
        assertEquals("5:05م", p.data.shift.inT)
        assertEquals("", p.data.shift.out)
        assertEquals("10:00ص", p.data.shift.yIn)
        assertFalse(p.data.shift.openYesterday)
        assertFalse(p.data.shift.vacation)
        assertEquals(1, p.data.missing.size)
        assertEquals("12/3", p.data.missing[0].label)
        assertEquals("2026-12-03", p.data.missing[0].date)
        assertEquals(1, p.data.days.size)
        assertEquals("7.9", p.data.days[0].hours)
        assertEquals("5:05", p.data.days[0].inT)
        assertFalse(p.data.days[0].vac)
        assertEquals(1, p.data.vacations.size)
        assertEquals("12/5", p.data.vacations[0].label)
    }

    @Test
    fun readsPlanTasksAndArchive() {
        val p = payload()
        assertEquals("4,300", p.plan.target)
        assertEquals("198.5", p.plan.hoursLeft)
        assertEquals("13", p.plan.daysLeft)
        assertEquals("normal", p.plan.mode)
        assertTrue(p.plan.line.contains("|"))
        assertEquals(2, p.tasks.size)
        assertEquals(2, p.tasks[0].row)
        assertEquals("كويز", p.tasks[0].task)
        assertTrue(p.tasks[0].today)
        assertFalse(p.tasks[0].done)
        assertTrue(p.tasks[1].done)
        assertEquals("2026-12-12", p.tasks[1].doneDate)
        assertEquals("11/2026", p.archive?.month)
        assertEquals("2026-12-05", p.archive?.until)
    }

    @Test
    fun missingArchiveIsNull() {
        val json = SAMPLE.trimIndent().replace("\"archive\": {\"month\": \"11/2026\", \"until\": \"2026-12-05\"}", "\"archive\": null")
        val p = parsePayload(JSONObject(json))
        assertNull(p.archive)
    }

    @Test
    fun failedPayloadIsNotOk() {
        val p = parsePayload(JSONObject("{\"ok\":false,\"error\":\"حصلت مشكلة\"}"))
        assertFalse(p.ok)
        assertEquals("حصلت مشكلة", p.error)
        assertEquals("", p.data.month)
    }

    @Test
    fun parsesTwelveHourTimesWithArabicMarks() {
        val a = parseT("5:05م")
        assertEquals(5, a?.h ?: -1)
        assertEquals(5, a?.m ?: -1)
        assertEquals("م", a?.p)

        val b = parseT("10:00ص")
        assertEquals(10, b?.h ?: -1)
        assertEquals("ص", b?.p)

        val c = parseT("17:05")
        assertEquals(5, c?.h ?: -1)
        assertEquals("", c?.p)

        assertNull(parseT(""))
        assertNull(parseT("اجازه"))
        assertNull(parseT("99:99"))
    }

    @Test
    fun convertsToTwentyFourHourForTheSheet() {
        assertEquals("10:00", to24(10, 0, "ص"))
        assertEquals("01:00", to24(1, 0, "ص"))
        assertEquals("12:30", to24(12, 30, "م"))
        assertEquals("13:00", to24(1, 0, "م"))
        assertEquals("00:05", to24(12, 5, "ص"))
    }

    @Test
    fun comparesAgainstWhatTheSheetAlreadyHas() {
        assertTrue(sameAs("in", "5:05م", 5, 5, "م"))
        assertFalse(sameAs("in", "5:05م", 5, 6, "م"))
        assertFalse(sameAs("in", "5:05م", 5, 5, "ص"))
        // المسجّل القديم من غير ص/م بياخد الافتراضي: حضور = م، انصراف = ص
        assertTrue(sameAs("in", "5:05", 5, 5, "م"))
        assertTrue(sameAs("out", "1:00", 1, 0, "ص"))
        assertFalse(sameAs("out", "1:00", 1, 0, "م"))
        assertFalse(sameAs("in", "", 5, 5, "م"))
    }

    @Test
    fun formatsSmallHelpers() {
        assertEquals("05", pad2(5))
        assertEquals("12", pad2(12))
        assertEquals("17/12", shortDate("2026-12-17"))
        assertEquals("2026-12", monthPrefix(payload()))
        assertEquals("-", orDash(""))
        assertEquals("-", orDash(null))
        assertEquals("12/3", orDash("12/3"))
    }

    @Test
    fun accentDefaultsToTheBlueOfTheWebApp() {
        val pal = palette(false, Accent())
        assertEquals(hsl(217f, 92f, 60f), pal.a1)
        assertEquals(Color_Dark, pal.bg)
        assertTrue(lum(pal.ink) > lum(pal.ink2))
        assertTrue(lum(pal.ink2) > lum(pal.ink3))
    }

    @Test
    fun lightThemeStaysReadable() {
        val pal = palette(true, Accent())
        assertTrue(pal.light)
        assertTrue(lum(pal.ink) < 0.1)
        assertTrue(lum(pal.a1) < 0.2)
    }
}

private val Color_Dark = androidx.compose.ui.graphics.Color(0xFF0A0A0B)
