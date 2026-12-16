package com.snupkindeker.timecord

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

data class ParseResult(
    val zonedDateTime: ZonedDateTime? = null,
    val error: String? = null
) {
    val success: Boolean get() = zonedDateTime != null
}

object TimestampParser {

    // Алиасы таймзон (регистр игнорируем)
    private val timezoneAliases = mapOf(
        "МСК" to "Europe/Moscow",
        "MSK" to "Europe/Moscow",
        "UTC" to "UTC",
        "GMT" to "GMT",
        "EST" to "America/New_York",
        "PST" to "America/Los_Angeles"
    )

    // Форматы с датой и временем
    private val dateTimeFormats = listOf(
        "dd.MM.yyyy HH:mm",
        "dd.MM.yyyy HH:mm:ss",
        "dd.MM.yy HH:mm",
        "dd.MM.yy HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd HH:mm:ss",
        "dd/MM/yyyy HH:mm",
        "dd/MM/yyyy HH:mm:ss",
    )

    // Форматы только с датой
    private val dateFormats = listOf(
        "dd.MM.yyyy", "dd.MM.yy", "yyyy-MM-dd", "dd/MM/yyyy"
    )

    // Форматы только со временем
    private val timeFormats = listOf("HH:mm", "HH:mm:ss")

    fun parse(input: String, defaultZone: ZoneId = ZoneId.systemDefault()): ParseResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ParseResult(error = "Пустой ввод")

        // 1. Отделяем возможный алиас таймзоны в конце
        var working = trimmed
        var zone = defaultZone
        val tzRegex = Regex("""^(.+?)\s+([А-ЯЁA-Za-z]{2,5})$""")
        val tzMatch = tzRegex.find(trimmed)
        if (tzMatch != null) {
            val alias = tzMatch.groupValues[2].uppercase()
            val mapped = timezoneAliases[alias]
            if (mapped != null) {
                zone = ZoneId.of(mapped)
                working = tzMatch.groupValues[1].trim()
            }
        }

        // 2. Пробуем дата+время
        for (fmt in dateTimeFormats) {
            try {
                val dt = LocalDateTime.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(zonedDateTime = dt.atZone(zone))
            } catch (_: DateTimeParseException) {}
        }

        // 3. Только дата → начало суток
        for (fmt in dateFormats) {
            try {
                val d = LocalDate.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(zonedDateTime = d.atStartOfDay(zone))
            } catch (_: DateTimeParseException) {}
        }

        // 4. Только время → сегодня
        for (fmt in timeFormats) {
            try {
                val t = LocalTime.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(
                    zonedDateTime = LocalDateTime.of(LocalDate.now(), t).atZone(zone)
                )
            } catch (_: DateTimeParseException) {}
        }

        return ParseResult(error = "Не распознан формат: «$input»")
    }
}