package com.snupkindeker.timecord

import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimestampGenerator {

    fun generate(unixSeconds: Long, style: Char): String =
        "<t:$unixSeconds:$style>"

    // Порядок стилей в списке
    val styles: List<Char> = listOf('t', 'T', 'd', 'D', 'f', 'F', 'R')

    fun preview(
        zdt: ZonedDateTime,
        style: Char,
        locale: Locale = Locale.getDefault()
    ): String = when (style) {
        't' -> DateTimeFormatter.ofPattern("HH:mm", locale).format(zdt)
        'T' -> DateTimeFormatter.ofPattern("HH:mm:ss", locale).format(zdt)
        'd' -> DateTimeFormatter.ofPattern("dd.MM.yyyy", locale).format(zdt)
        'D' -> DateTimeFormatter.ofPattern("d MMMM yyyy 'г.'", locale).format(zdt)
        'f' -> DateTimeFormatter.ofPattern("d MMMM yyyy 'г.,' HH:mm", locale).format(zdt)
        'F' -> DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy 'г.,' HH:mm", locale).format(zdt)
        'R' -> relative(zdt)
        else -> "?"
    }

    private fun relative(target: ZonedDateTime): String {
        val now = ZonedDateTime.now(target.zone)
        val seconds = Duration.between(now, target).seconds
        val abs = kotlin.math.abs(seconds)
        val past = seconds < 0

        if (abs < 1) return "сейчас"

        val (value, forms) = when {
            abs < 60 -> abs to listOf("секунду", "секунды", "секунд")
            abs < 3600 -> (abs / 60) to listOf("минуту", "минуты", "минут")
            abs < 86_400 -> (abs / 3600) to listOf("час", "часа", "часов")
            abs < 86_400L * 30 -> (abs / 86_400) to listOf("день", "дня", "дней")
            abs < 86_400L * 365 -> (abs / (86_400L * 30)) to listOf("месяц", "месяца", "месяцев")
            else -> (abs / (86_400L * 365)) to listOf("год", "года", "лет")
        }
        val word = pluralize(value.toInt(), forms)
        return if (past) "$value $word назад" else "через $value $word"
    }

    private fun pluralize(n: Int, forms: List<String>): String {
        val nAbs = kotlin.math.abs(n)
        val idx = when {
            nAbs % 10 == 1 && nAbs % 100 != 11 -> 0
            nAbs % 10 in 2..4 && nAbs % 100 !in 12..14 -> 1
            else -> 2
        }
        return "$n ${forms[idx]}"
    }
}