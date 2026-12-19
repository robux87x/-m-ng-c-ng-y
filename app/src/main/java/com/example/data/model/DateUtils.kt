package com.example.data.model

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

/**
 * Pure API-24+ safe calendar day calculations without java.time desugaring.
 * Uses proleptic-compatible epoch day computed via UTC midnight Calendar fields
 * to avoid DST +/- 1 hour rounding bugs.
 */
object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val local = Calendar.getInstance()
        return ymdToEpochDay(
            year = local.get(Calendar.YEAR),
            monthZeroBased = local.get(Calendar.MONTH),
            dayOfMonth = local.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun ymdToEpochDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return utc.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    fun utcMillisToEpochDay(utcMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return ymdToEpochDay(
            year = utc.get(Calendar.YEAR),
            monthZeroBased = utc.get(Calendar.MONTH),
            dayOfMonth = utc.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
    }

    fun shiftYear(epochDay: Long, yearsDelta: Int): Long {
        val cal = epochDayToCalendar(epochDay)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val targetYear = cal.get(Calendar.YEAR) + yearsDelta
        cal.clear()
        cal.set(Calendar.YEAR, targetYear)
        cal.set(Calendar.MONTH, month)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, day.coerceAtMost(maxDay))
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    fun nextYearlyOccurrence(baseEpochDay: Long, todayEpochDay: Long): Long {
        if (baseEpochDay >= todayEpochDay) return baseEpochDay
        val baseCal = epochDayToCalendar(baseEpochDay)
        val todayCal = epochDayToCalendar(todayEpochDay)
        val month = baseCal.get(Calendar.MONTH)
        val day = baseCal.get(Calendar.DAY_OF_MONTH)

        fun buildInYear(year: Int): Long {
            val c = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                set(Calendar.DAY_OF_MONTH, day.coerceAtMost(maxDay))
            }
            return c.timeInMillis / MILLIS_PER_DAY
        }

        val currentYearDate = buildInYear(todayCal.get(Calendar.YEAR))
        return if (currentYearDate >= todayEpochDay) {
            currentYearDate
        } else {
            buildInYear(todayCal.get(Calendar.YEAR) + 1)
        }
    }

    fun weekdayVi(epochDay: Long): String {
        return when (epochDayToCalendar(epochDay).get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Chủ Nhật"
            Calendar.MONDAY -> "Thứ Hai"
            Calendar.TUESDAY -> "Thứ Ba"
            Calendar.WEDNESDAY -> "Thứ Tư"
            Calendar.THURSDAY -> "Thứ Năm"
            Calendar.FRIDAY -> "Thứ Sáu"
            Calendar.SATURDAY -> "Thứ Bảy"
            else -> ""
        }
    }

    fun weekdayShortVi(epochDay: Long): String {
        return when (epochDayToCalendar(epochDay).get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "CN"
            Calendar.MONDAY -> "T2"
            Calendar.TUESDAY -> "T3"
            Calendar.WEDNESDAY -> "T4"
            Calendar.THURSDAY -> "T5"
            Calendar.FRIDAY -> "T6"
            Calendar.SATURDAY -> "T7"
            else -> ""
        }
    }

    /** e.g. "Thứ Bảy, 19 tháng 12" */
    fun formatTodayHeader(epochDay: Long = todayEpochDay()): String {
        val cal = epochDayToCalendar(epochDay)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        return "${weekdayVi(epochDay)}, $day tháng $month"
    }

    /** e.g. "31/01/2027" */
    fun formatNumericDate(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val y = cal.get(Calendar.YEAR)
        return "$d/$m/$y"
    }

    /** e.g. "Chủ Nhật, 31/01/2027" */
    fun formatFullDateVi(epochDay: Long): String {
        return "${weekdayVi(epochDay)}, ${formatNumericDate(epochDay)}"
    }

    /** e.g. "CN • 31/01/2027" */
    fun formatCompactDateVi(epochDay: Long): String {
        return "${weekdayShortVi(epochDay)} • ${formatNumericDate(epochDay)}"
    }

    /** Human-readable Vietnamese breakdown e.g. "2 tháng 5 ngày", "3 tuần 2 ngày", "Hôm nay". */
    fun formatBreakdownVi(daysRemaining: Long): String {
        if (daysRemaining == 0L) return "Chính là hôm nay"
        val total = abs(daysRemaining)
        val prefix = if (daysRemaining > 0) "Còn " else "Đã qua "
        return when {
            total >= 365 -> {
                val years = total / 365
                val remMonths = (total % 365) / 30
                if (remMonths > 0) "$prefix$years năm $remMonths tháng" else "$prefix$years năm"
            }
            total >= 60 -> {
                val months = total / 30
                val remDays = total % 30
                if (remDays > 0) "$prefix$months tháng $remDays ngày" else "$prefix$months tháng"
            }
            total >= 14 -> {
                val weeks = total / 7
                val remDays = total % 7
                if (remDays > 0) "$prefix$weeks tuần $remDays ngày" else "$prefix$weeks tuần"
            }
            else -> "$prefix$total ngày"
        }
    }

    fun formatDaysStatusLabel(daysRemaining: Long): String = when {
        daysRemaining == 0L -> "HÔM NAY"
        daysRemaining > 0L -> "NGÀY NỮA"
        else -> "NGÀY TRƯỚC"
    }

    fun formatDaysNumberText(daysRemaining: Long): String = when {
        daysRemaining == 0L -> "0"
        else -> abs(daysRemaining).toString()
    }
}
