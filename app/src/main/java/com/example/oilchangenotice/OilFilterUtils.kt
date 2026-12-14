package com.example.oilchangenotice

import android.content.Context
import androidx.core.content.edit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * Schedule type distinguishing Oil Change Day from Oil Filter Day.
 *
 * - OIL_CHANGE_DAY: (targetDate - baseDate) % 2 == 0 (Oil change day)
 * - OIL_FILTER_DAY: (targetDate - baseDate) % 2 != 0 (Filter oil only, not oil change day)
 */
enum class DayScheduleType {
    OIL_CHANGE_DAY,
    OIL_FILTER_DAY
}

/**
 * Utility functions, persistence, and data structure for Oil Change & Filter Day calculation.
 */
object OilFilterUtils {

    /**
     * Default base reference date: 18/11/2026.
     */
    val DEFAULT_BASE_DATE: LocalDate = LocalDate.of(2026, 11, 18)

    private const val PREFS_NAME = "oil_filter_prefs"
    private const val KEY_BASE_DATE = "base_oil_filter_date"

    private val DISPLAY_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")
    private val SHORT_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /**
     * Checks if targetDate is an Oil Change Day.
     * Logic: (targetDate - baseDate in days) % 2 == 0
     */
    fun isOilChangeDay(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): Boolean {
        val daysBetween = ChronoUnit.DAYS.between(baseDate, targetDate)
        return (abs(daysBetween) % 2L) == 0L
    }

    /**
     * Checks if targetDate is an Oil Filter Day (not oil change day, filter oil only).
     * Logic: (targetDate - baseDate in days) % 2 != 0
     */
    fun isOilFilterDay(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): Boolean {
        return !isOilChangeDay(targetDate, baseDate)
    }

    /**
     * Determines whether the given date is an Oil Change Day or an Oil Filter Day.
     */
    fun getDayScheduleType(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): DayScheduleType {
        return if (isOilChangeDay(targetDate, baseDate)) {
            DayScheduleType.OIL_CHANGE_DAY
        } else {
            DayScheduleType.OIL_FILTER_DAY
        }
    }

    /**
     * Returns total days between base date and target date.
     */
    fun getDaysBetween(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): Long {
        return ChronoUnit.DAYS.between(baseDate, targetDate)
    }

    /**
     * Gets the next upcoming Oil Change Date starting from targetDate.
     */
    fun getNextOilChangeDate(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): LocalDate {
        return if (isOilChangeDay(targetDate, baseDate)) {
            targetDate
        } else {
            targetDate.plusDays(1)
        }
    }

    /**
     * Gets the next upcoming Oil Filter Date starting from targetDate.
     */
    fun getNextOilFilterDate(
        targetDate: LocalDate = LocalDate.now(),
        baseDate: LocalDate = DEFAULT_BASE_DATE
    ): LocalDate {
        return if (isOilFilterDay(targetDate, baseDate)) {
            targetDate
        } else {
            targetDate.plusDays(1)
        }
    }

    /**
     * Formats a LocalDate into a friendly display string (e.g. Wednesday, November 18, 2026).
     */
    fun formatDateDisplay(date: LocalDate): String {
        return date.format(DISPLAY_FORMATTER)
    }

    /**
     * Formats a LocalDate into short format (e.g. 18/11/2026).
     */
    fun formatDateShort(date: LocalDate): String {
        return date.format(SHORT_FORMATTER)
    }

    /**
     * Parses short date string (dd/MM/yyyy) to LocalDate.
     */
    fun parseDateShort(dateStr: String): LocalDate? {
        return try {
            LocalDate.parse(dateStr, SHORT_FORMATTER)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Saves the base oil date to SharedPreferences.
     */
    fun saveBaseDate(context: Context, date: LocalDate) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_BASE_DATE, date.toString()) }
    }

    /**
     * Loads the base oil date from SharedPreferences, defaulting to DEFAULT_BASE_DATE (18/11/2026).
     */
    fun loadBaseDate(context: Context): LocalDate {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedStr = prefs.getString(KEY_BASE_DATE, null)
        return if (savedStr != null) {
            try {
                LocalDate.parse(savedStr)
            } catch (_: Exception) {
                DEFAULT_BASE_DATE
            }
        } else {
            DEFAULT_BASE_DATE
        }
    }
}
