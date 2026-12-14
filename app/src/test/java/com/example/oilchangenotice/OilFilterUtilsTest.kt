package com.example.oilchangenotice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class OilFilterUtilsTest {

    private val baseDate = LocalDate.of(2026, 11, 18)

    @Test
    fun testIsOilChangeDay_OnBaseDate_ReturnsTrue() {
        // (18/11/2026 - 18/11/2026) % 2 == 0 -> Oil Change Day
        val today = LocalDate.of(2026, 11, 18)
        assertTrue(OilFilterUtils.isOilChangeDay(targetDate = today, baseDate = baseDate))
        assertFalse(OilFilterUtils.isOilFilterDay(targetDate = today, baseDate = baseDate))
        assertEquals(DayScheduleType.OIL_CHANGE_DAY, OilFilterUtils.getDayScheduleType(today, baseDate))
    }

    @Test
    fun testIsOilFilterDay_OneDayAfterBaseDate_ReturnsTrue_IsFilterDayNotChangeDay() {
        // (19/11/2026 - 18/11/2026) % 2 != 0 -> Oil Filter Day (just filter oil)
        val targetDate = LocalDate.of(2026, 11, 19)
        assertFalse(OilFilterUtils.isOilChangeDay(targetDate = targetDate, baseDate = baseDate))
        assertTrue(OilFilterUtils.isOilFilterDay(targetDate = targetDate, baseDate = baseDate))
        assertEquals(DayScheduleType.OIL_FILTER_DAY, OilFilterUtils.getDayScheduleType(targetDate, baseDate))
    }

    @Test
    fun testIsOilChangeDay_TwoDaysAfterBaseDate_ReturnsTrue() {
        // (20/11/2026 - 18/11/2026) % 2 == 0 -> Oil Change Day
        val targetDate = LocalDate.of(2026, 11, 20)
        assertTrue(OilFilterUtils.isOilChangeDay(targetDate = targetDate, baseDate = baseDate))
        assertFalse(OilFilterUtils.isOilFilterDay(targetDate = targetDate, baseDate = baseDate))
        assertEquals(DayScheduleType.OIL_CHANGE_DAY, OilFilterUtils.getDayScheduleType(targetDate, baseDate))
    }

    @Test
    fun testIsOilFilterDay_ThreeDaysAfterBaseDate_ReturnsTrue() {
        // (21/11/2026 - 18/11/2026) % 2 != 0 -> Oil Filter Day
        val targetDate = LocalDate.of(2026, 11, 21)
        assertFalse(OilFilterUtils.isOilChangeDay(targetDate = targetDate, baseDate = baseDate))
        assertTrue(OilFilterUtils.isOilFilterDay(targetDate = targetDate, baseDate = baseDate))
        assertEquals(DayScheduleType.OIL_FILTER_DAY, OilFilterUtils.getDayScheduleType(targetDate, baseDate))
    }

    @Test
    fun testIsOilChangeDay_FourDaysAfterBaseDate_ReturnsTrue() {
        val targetDate = LocalDate.of(2026, 11, 22)
        assertTrue(OilFilterUtils.isOilChangeDay(targetDate = targetDate, baseDate = baseDate))
    }

    @Test
    fun testDatesBeforeBaseDate_ReturnsCorrectSchedule() {
        // Nov 16, 2026 is 2 days before Nov 18, 2026 -> abs(-2) % 2 == 0 -> Oil Change Day
        val targetDate1 = LocalDate.of(2026, 11, 16)
        assertTrue(OilFilterUtils.isOilChangeDay(targetDate = targetDate1, baseDate = baseDate))
        assertFalse(OilFilterUtils.isOilFilterDay(targetDate = targetDate1, baseDate = baseDate))

        // Nov 17, 2026 is 1 day before Nov 18, 2026 -> abs(-1) % 2 == 1 -> Oil Filter Day (filter oil only)
        val targetDate2 = LocalDate.of(2026, 11, 17)
        assertFalse(OilFilterUtils.isOilChangeDay(targetDate = targetDate2, baseDate = baseDate))
        assertTrue(OilFilterUtils.isOilFilterDay(targetDate = targetDate2, baseDate = baseDate))
    }

    @Test
    fun testGetNextOilChangeDate_WhenTodayIsOilChangeDay_ReturnsToday() {
        val today = LocalDate.of(2026, 11, 18)
        val nextDate = OilFilterUtils.getNextOilChangeDate(targetDate = today, baseDate = baseDate)
        assertEquals(today, nextDate)
    }

    @Test
    fun testGetNextOilChangeDate_WhenTodayIsFilterDay_ReturnsTomorrow() {
        val today = LocalDate.of(2026, 11, 19)
        val expected = LocalDate.of(2026, 11, 20)
        val nextDate = OilFilterUtils.getNextOilChangeDate(targetDate = today, baseDate = baseDate)
        assertEquals(expected, nextDate)
    }

    @Test
    fun testGetNextOilFilterDate_WhenTodayIsFilterDay_ReturnsToday() {
        val today = LocalDate.of(2026, 11, 19)
        val nextDate = OilFilterUtils.getNextOilFilterDate(targetDate = today, baseDate = baseDate)
        assertEquals(today, nextDate)
    }

    @Test
    fun testGetNextOilFilterDate_WhenTodayIsOilChangeDay_ReturnsTomorrow() {
        val today = LocalDate.of(2026, 11, 18)
        val expected = LocalDate.of(2026, 11, 19)
        val nextDate = OilFilterUtils.getNextOilFilterDate(targetDate = today, baseDate = baseDate)
        assertEquals(expected, nextDate)
    }
}
