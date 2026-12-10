package com.ixeken.drafto.ui.utils

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Utilidad estática y thread-safe para formateo de fechas y horas en Drafto.
 *
 * Cumple con los estándares de /jetpack-compose-performance para evitar recolección de basura
 * (Zero GC Churn a 120 FPS) al no instanciar formateadores pesados dentro del ciclo de composición.
 */
object DraftoDateFormatter {

    private val formatters = ConcurrentHashMap<String, ThreadLocal<SimpleDateFormat>>()
    private val dateTimeFormatters = ConcurrentHashMap<String, DateTimeFormatter>()

    private fun getFormatter(pattern: String, locale: Locale = Locale.getDefault()): SimpleDateFormat {
        val key = "$pattern-${locale.toLanguageTag()}"
        val threadLocal = formatters.computeIfAbsent(key) {
            ThreadLocal.withInitial { SimpleDateFormat(pattern, locale) }
        }
        return threadLocal.get() ?: SimpleDateFormat(pattern, locale)
    }

    private fun getDateTimeFormatter(pattern: String, locale: Locale = Locale.getDefault()): DateTimeFormatter {
        val key = "$pattern-${locale.toLanguageTag()}"
        return dateTimeFormatters.computeIfAbsent(key) {
            DateTimeFormatter.ofPattern(pattern, locale)
        }
    }

    /**
     * Formatea una marca de tiempo en formato de fecha estándar corto (ej. "22/03/26").
     */
    fun formatShortDate(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        if (timestamp <= 0L) return ""
        return getFormatter("dd/MM/yy", locale).format(Date(timestamp))
    }

    /**
     * Formatea una marca de tiempo en formato editorial medio (ej. "22 Mar 2026").
     */
    fun formatMediumDate(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        if (timestamp <= 0L) return ""
        return getFormatter("dd MMM yyyy", locale).format(Date(timestamp))
    }

    /**
     * Formatea una marca de tiempo en formato de fecha y hora (ej. "22 Mar 2026, 14:30").
     */
    fun formatDateTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        if (timestamp <= 0L) return ""
        return getFormatter("dd MMM yyyy, HH:mm", locale).format(Date(timestamp))
    }

    /**
     * Formatea una fecha de vencimiento para tarjetas y formularios de tareas (To-Dos) con resolución relativa localizada.
     * Interpreta el timestamp en UTC para mantener paridad exacta con los milisegundos emitidos por DatePicker.
     */
    fun formatTodoDueDate(
        timestamp: Long,
        todayText: String = "Today",
        tomorrowText: String = "Tomorrow",
        yesterdayText: String = "Yesterday",
        locale: Locale = Locale.getDefault(),
        today: LocalDate = LocalDate.now()
    ): String {
        if (timestamp <= 0L) return ""
        val targetDate = Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.UTC).toLocalDate()

        return when {
            targetDate.isEqual(today) -> todayText
            targetDate.isEqual(today.plusDays(1)) -> tomorrowText
            targetDate.isEqual(today.minusDays(1)) -> yesterdayText
            targetDate.year == today.year -> targetDate.format(getDateTimeFormatter("d MMM", locale))
            else -> targetDate.format(getDateTimeFormatter("d MMM yyyy", locale))
        }
    }
}
