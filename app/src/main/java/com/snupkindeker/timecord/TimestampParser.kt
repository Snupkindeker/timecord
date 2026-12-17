package com.snupkindeker.timecord

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

enum class ParseError { EMPTY, UNRECOGNIZED }

data class ParseResult(
    val zonedDateTime: ZonedDateTime? = null,
    val error: ParseError? = null,
    val errorArg: String? = null
) {
    val success: Boolean get() = zonedDateTime != null
}

object TimestampParser {

    private val timezoneAliases = mapOf(
        "МСК" to "Europe/Moscow",
        "MSK" to "Europe/Moscow",
        "UTC" to "UTC",
        "GMT" to "GMT",
        "EST" to "America/New_York",
        "PST" to "America/Los_Angeles",
        "CET" to "Europe/Berlin",
        "CEST" to "Europe/Berlin",
        "BST" to "Europe/London",
        "JST" to "Asia/Tokyo",
        "KST" to "Asia/Seoul",
        "IST" to "Asia/Kolkata",
        "AEST" to "Australia/Sydney",
        "BRT" to "America/Sao_Paulo"
    )

    private val dateTimeFormats = listOf(
        "dd.MM.yyyy HH:mm",
        "dd.MM.yyyy HH:mm:ss",
        "dd.MM.yy HH:mm",
        "dd.MM.yy HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy/MM/dd HH:mm",
        "yyyy/MM/dd HH:mm:ss",
        "dd/MM/yyyy HH:mm",
        "dd/MM/yyyy HH:mm:ss",
        "dd/MM/yy HH:mm",
        "dd/MM/yy HH:mm:ss",
        "MM/dd/yyyy HH:mm",
        "MM/dd/yyyy HH:mm:ss",
        "MM/dd/yy HH:mm",
        "MM/dd/yy HH:mm:ss",
        "dd-MM-yyyy HH:mm",
        "dd-MM-yyyy HH:mm:ss"
    )

    private val dateFormats = listOf(
        "dd.MM.yyyy", "dd.MM.yy",
        "yyyy-MM-dd", "yyyy/MM/dd",
        "dd/MM/yyyy", "dd/MM/yy",
        "MM/dd/yyyy", "MM/dd/yy",
        "dd-MM-yyyy"
    )

    private val timeFormats = listOf("HH:mm", "HH:mm:ss")

    fun parse(input: String, defaultZone: ZoneId = ZoneId.systemDefault()): ParseResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return ParseResult(error = ParseError.EMPTY)
        }

        var working = trimmed
        var zone = defaultZone
        val tzRegex = Regex("""^(.+?)\s+([A-Za-zА-Яа-яЁё]{2,5})$""")
        val tzMatch = tzRegex.find(trimmed)
        if (tzMatch != null) {
            val alias = tzMatch.groupValues[2].uppercase()
            val mapped = timezoneAliases[alias]
            if (mapped != null) {
                zone = ZoneId.of(mapped)
                working = tzMatch.groupValues[1].trim()
            }
        }

        for (fmt in dateTimeFormats) {
            try {
                val dt = LocalDateTime.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(zonedDateTime = dt.atZone(zone))
            } catch (_: DateTimeParseException) {}
        }

        for (fmt in dateFormats) {
            try {
                val d = LocalDate.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(zonedDateTime = d.atStartOfDay(zone))
            } catch (_: DateTimeParseException) {}
        }

        for (fmt in timeFormats) {
            try {
                val t = LocalTime.parse(working, DateTimeFormatter.ofPattern(fmt))
                return ParseResult(
                    zonedDateTime = LocalDateTime.of(LocalDate.now(), t).atZone(zone)
                )
            } catch (_: DateTimeParseException) {}
        }

        return ParseResult(error = ParseError.UNRECOGNIZED, errorArg = input)
    }
}