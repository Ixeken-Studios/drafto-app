package com.ixeken.drafto.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

class DraftoDateFormatterTest {

    private fun utcMidnightMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    @Test
    fun formatTodoDueDate_usesLocalizedRelativeLabels_inEnglish() {
        val today = LocalDate.of(2026, 12, 10)

        assertEquals(
            "Today",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(today),
                todayText = "Today",
                tomorrowText = "Tomorrow",
                yesterdayText = "Yesterday",
                locale = Locale.US,
                today = today
            )
        )
        assertEquals(
            "Tomorrow",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(today.plusDays(1)),
                todayText = "Today",
                tomorrowText = "Tomorrow",
                yesterdayText = "Yesterday",
                locale = Locale.US,
                today = today
            )
        )
        assertEquals(
            "Yesterday",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(today.minusDays(1)),
                todayText = "Today",
                tomorrowText = "Tomorrow",
                yesterdayText = "Yesterday",
                locale = Locale.US,
                today = today
            )
        )
    }

    @Test
    fun formatTodoDueDate_usesLocalizedRelativeLabels_inSpanish_includingYearBoundary() {
        val dec31 = LocalDate.of(2026, 12, 31)
        val jan1 = LocalDate.of(2027, 1, 1)

        assertEquals(
            "Hoy",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(dec31),
                todayText = "Hoy",
                tomorrowText = "Mañana",
                yesterdayText = "Ayer",
                locale = Locale.forLanguageTag("es-MX"),
                today = dec31
            )
        )
        assertEquals(
            "Mañana",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(jan1),
                todayText = "Hoy",
                tomorrowText = "Mañana",
                yesterdayText = "Ayer",
                locale = Locale.forLanguageTag("es-MX"),
                today = dec31
            )
        )
    }

    @Test
    fun formatTodoDueDate_formatsNonRelativeDatesWithoutTimezoneShift() {
        val today = LocalDate.of(2026, 12, 10)
        val sameYearDate = LocalDate.of(2026, 12, 15)
        val nextYearDate = LocalDate.of(2027, 1, 5)

        assertEquals(
            "15 Dec",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(sameYearDate),
                todayText = "Today",
                tomorrowText = "Tomorrow",
                yesterdayText = "Yesterday",
                locale = Locale.US,
                today = today
            )
        )
        assertEquals(
            "5 Jan 2027",
            DraftoDateFormatter.formatTodoDueDate(
                timestamp = utcMidnightMillis(nextYearDate),
                todayText = "Today",
                tomorrowText = "Tomorrow",
                yesterdayText = "Yesterday",
                locale = Locale.US,
                today = today
            )
        )
    }
}
