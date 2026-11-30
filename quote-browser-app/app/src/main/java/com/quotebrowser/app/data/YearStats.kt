package com.quotebrowser.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * v1.92: pure aggregation behind the Year in Quotes screen. Takes the
 * raw view timestamps of a year (epoch millis, any order) and computes
 * the recap numbers; kept free of Android/Room so it is unit-testable.
 */
object YearStats {

    data class Summary(
        val totalViews: Int,
        val activeDays: Int,
        val longestStreak: Int,
        /** 1-12; 0 when there is no data. */
        val busiestMonth: Int,
        /** 12 entries, January first. */
        val monthCounts: List<Int>
    )

    fun summarize(
        timestamps: List<Long>,
        zone: ZoneId = ZoneId.systemDefault()
    ): Summary {
        if (timestamps.isEmpty()) {
            return Summary(0, 0, 0, 0, List(12) { 0 })
        }
        val dates = timestamps.map {
            Instant.ofEpochMilli(it).atZone(zone).toLocalDate()
        }
        val months = IntArray(12)
        dates.forEach { months[it.monthValue - 1]++ }
        val days = dates.toSortedSet()
        var longest = 1
        var run = 1
        var prev: LocalDate? = null
        for (day in days) {
            val p = prev
            if (p != null) {
                run = if (day == p.plusDays(1)) run + 1 else 1
                if (run > longest) longest = run
            }
            prev = day
        }
        val busiest = months.indices.maxByOrNull { months[it] }?.plus(1) ?: 0
        return Summary(
            totalViews = timestamps.size,
            activeDays = days.size,
            longestStreak = longest,
            busiestMonth = busiest,
            monthCounts = months.toList()
        )
    }
}
