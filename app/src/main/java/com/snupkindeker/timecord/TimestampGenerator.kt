package com.snupkindeker.timecord

object TimestampGenerator {
    fun generate(unixSeconds: Long, style: Char): String =
        "<t:$unixSeconds:$style>"

    val styles: List<Pair<Char, String>> = listOf(
        't' to "t — 9:41 AM",
        'T' to "T — 9:41:00 AM",
        'd' to "d — 04/17/2021",
        'D' to "D — April 17, 2021",
        'f' to "f — 17.04.2021 9:41",
        'F' to "F — Saturday, April 17, 2021 9:41",
        'R' to "R — 2 месяца назад"
    )
}