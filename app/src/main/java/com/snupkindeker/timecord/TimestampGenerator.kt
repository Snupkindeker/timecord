package com.snupkindeker.timecord

import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.RelativeDateTimeUnit
import android.icu.util.ULocale
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimestampGenerator {

    fun generate(unixSeconds: Long, style: Char): String =
        "<t:$unixSeconds:$style>"

    val styles: List<Char> = listOf('t', 'T', 'd', 'D', 'f', 'F', 'R')

    fun preview(
        zdt: ZonedDateTime,
        style: Char,
        locale: Locale = Locale.getDefault()
    ): String = when (style) {
        't' -> formatSkeleton(zdt, locale, "jm", "HH:mm")
        'T' -> formatSkeleton(zdt, locale, "jms", "HH:mm:ss")
        'd' -> formatSkeleton(zdt, locale, "yMd", "dd.MM.yyyy")
        'D' -> formatSkeleton(zdt, locale, "yMMMMd", "d MMMM yyyy")
        'f' -> formatSkeleton(zdt, locale, "yMMMMdjm", "d MMMM yyyy HH:mm")
        'F' -> formatSkeleton(zdt, locale, "yMMMMEEEEdjm", "EEEE, d MMMM yyyy HH:mm")
        'R' -> relative(zdt, locale)
        else -> "?"
    }

    private fun formatSkeleton(
        zdt: ZonedDateTime,
        locale: Locale,
        skeleton: String,
        fallbackPattern: String
    ): String {
        val pattern = try {
            android.text.format.DateFormat.getBestDateTimePattern(locale, skeleton)
        } catch (_: Throwable) {
            fallbackPattern
        }
        return try {
            DateTimeFormatter.ofPattern(pattern, locale).format(zdt)
        } catch (_: Throwable) {
            DateTimeFormatter.ofPattern(fallbackPattern, locale).format(zdt)
        }
    }

    private fun relative(zdt: ZonedDateTime, locale: Locale): String {
        val now = ZonedDateTime.now(zdt.zone)
        val seconds = Duration.between(now, zdt).seconds
        val abs = kotlin.math.abs(seconds)

        val unit = when {
            abs < 60 -> RelativeDateTimeUnit.SECOND
            abs < 3600 -> RelativeDateTimeUnit.MINUTE
            abs < 86_400 -> RelativeDateTimeUnit.HOUR
            abs < 86_400L * 30 -> RelativeDateTimeUnit.DAY
            abs < 86_400L * 365 -> RelativeDateTimeUnit.MONTH
            else -> RelativeDateTimeUnit.YEAR
        }

        val offset: Double = when (unit) {
            RelativeDateTimeUnit.SECOND -> seconds.toDouble()
            RelativeDateTimeUnit.MINUTE -> (seconds / 60.0)
            RelativeDateTimeUnit.HOUR -> (seconds / 3600.0)
            RelativeDateTimeUnit.DAY -> (seconds / 86_400.0)
            RelativeDateTimeUnit.MONTH -> (seconds / (86_400.0 * 30))
            RelativeDateTimeUnit.YEAR -> (seconds / (86_400.0 * 365))
            else -> seconds.toDouble()
        }

        return try {
            val fmt = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale))
            if (abs < 1) {
                fmt.formatNumeric(0.0, RelativeDateTimeUnit.SECOND)
            } else {
                fmt.formatNumeric(offset, unit)
            }
        } catch (_: Throwable) {
            fallbackRelative(abs, seconds < 0, locale)
        }
    }

    private fun fallbackRelative(abs: Long, past: Boolean, locale: Locale): String {
        if (locale.language == "ru") {
            if (abs < 1) return "сейчас"
            val (value, forms) = when {
                abs < 60 -> abs to listOf("секунду", "секунды", "секунд")
                abs < 3600 -> (abs / 60) to listOf("минуту", "минуты", "минут")
                abs < 86_400 -> (abs / 3600) to listOf("час", "часа", "часов")
                abs < 86_400L * 30 -> (abs / 86_400) to listOf("день", "дня", "дней")
                abs < 86_400L * 365 -> (abs / (86_400L * 30)) to listOf("месяц", "месяца", "месяцев")
                else -> (abs / (86_400L * 365)) to listOf("год", "года", "лет")
            }
            val word = forms[ruPluralIndex(value.toInt())]
            return if (past) "$value $word назад" else "через $value $word"
        }

        if (abs < 1) return "now"
        val (value, word) = when {
            abs < 60 -> abs to if (abs == 1L) "second" else "seconds"
            abs < 3600 -> (abs / 60) to if (abs / 60 == 1L) "minute" else "minutes"
            abs < 86_400 -> (abs / 3600) to if (abs / 3600 == 1L) "hour" else "hours"
            abs < 86_400L * 30 -> (abs / 86_400) to if (abs / 86_400 == 1L) "day" else "days"
            abs < 86_400L * 365 -> (abs / (86_400L * 30)) to if (abs / (86_400L * 30) == 1L) "month" else "months"
            else -> (abs / (86_400L * 365)) to if (abs / (86_400L * 365) == 1L) "year" else "years"
        }
        return if (past) "$value $word ago" else "in $value $word"
    }

    private fun ruPluralIndex(n: Int): Int {
        val nAbs = kotlin.math.abs(n)
        return when {
            nAbs % 10 == 1 && nAbs % 100 != 11 -> 0
            nAbs % 10 in 2..4 && nAbs % 100 !in 12..14 -> 1
            else -> 2
        }
    }
}