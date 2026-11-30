package com.quotebrowser.app.tests

import com.quotebrowser.app.data.YearStats
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/** v1.92: Year in Quotes aggregation (data/YearStats.kt), all in UTC. */
class YearStatsTest {

    private val utc: ZoneId = ZoneId.of("UTC")

    private fun ts(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(utc).toInstant().toEpochMilli()

    @Test fun emptyInput() {
        val s = YearStats.summarize(emptyList(), utc)
        assertEquals(0, s.totalViews)
        assertEquals(0, s.activeDays)
        assertEquals(0, s.longestStreak)
        assertEquals(0, s.busiestMonth)
        assertEquals(List(12) { 0 }, s.monthCounts)
    }

    @Test fun singleView() {
        val s = YearStats.summarize(listOf(ts(LocalDate.of(2026, 3, 5))), utc)
        assertEquals(1, s.totalViews)
        assertEquals(1, s.activeDays)
        assertEquals(1, s.longestStreak)
        assertEquals(3, s.busiestMonth)
        assertEquals(1, s.monthCounts[2])
    }

    @Test fun monthBucketing() {
        val s = YearStats.summarize(
            listOf(
                ts(LocalDate.of(2026, 1, 15)),
                ts(LocalDate.of(2026, 1, 20)),
                ts(LocalDate.of(2026, 12, 25))
            ),
            utc
        )
        assertEquals(2, s.monthCounts[0])
        assertEquals(1, s.monthCounts[11])
        assertEquals(1, s.busiestMonth)
        assertEquals(3, s.totalViews)
    }

    @Test fun sameDayViewsCountOnceForDays() {
        val day = LocalDate.of(2026, 5, 5)
        val s = YearStats.summarize(
            listOf(ts(day, 1), ts(day, 9), ts(day, 23)),
            utc
        )
        assertEquals(3, s.totalViews)
        assertEquals(1, s.activeDays)
        assertEquals(1, s.longestStreak)
    }

    @Test fun streakAcrossConsecutiveDays() {
        val base = LocalDate.of(2026, 2, 10)
        val s = YearStats.summarize(
            listOf(
                ts(base), ts(base.plusDays(1)), ts(base.plusDays(2)),
                // gap, then a shorter run
                ts(base.plusDays(5)), ts(base.plusDays(6))
            ),
            utc
        )
        assertEquals(5, s.activeDays)
        assertEquals(3, s.longestStreak)
    }

    @Test fun streakAcrossMonthBoundary() {
        val s = YearStats.summarize(
            listOf(
                ts(LocalDate.of(2026, 1, 31)),
                ts(LocalDate.of(2026, 2, 1))
            ),
            utc
        )
        assertEquals(2, s.longestStreak)
    }

    @Test fun unsortedInputHandled() {
        val base = LocalDate.of(2026, 7, 4)
        val s = YearStats.summarize(
            listOf(ts(base.plusDays(2)), ts(base), ts(base.plusDays(1))),
            utc
        )
        assertEquals(3, s.longestStreak)
        assertEquals(3, s.activeDays)
    }

    @Test fun busiestMonthPicksMax() {
        val s = YearStats.summarize(
            listOf(
                ts(LocalDate.of(2026, 4, 1)),
                ts(LocalDate.of(2026, 9, 1)),
                ts(LocalDate.of(2026, 9, 2)),
                ts(LocalDate.of(2026, 9, 3))
            ),
            utc
        )
        assertEquals(9, s.busiestMonth)
    }
}
