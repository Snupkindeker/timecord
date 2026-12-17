package com.snupkindeker.timecord

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class TimestampGeneratorTest {

    private val zdt = ZonedDateTime.of(2026, 12, 16, 17, 0, 0, 0, ZoneId.of("Europe/Moscow"))

    @Test
    fun `generates discord timestamp`() {
        val ts = TimestampGenerator.generate(zdt.toEpochSecond(), 'f')
        assertTrue(ts.startsWith("<t:"))
        assertTrue(ts.endsWith(":f>"))
    }

    @Test
    fun `preview for style R in Russian contains relative word`() {
        val preview = TimestampGenerator.preview(zdt, 'R', Locale.forLanguageTag("ru"))
        assertTrue(
            "Ожидалось «назад» или «через», получено: $preview",
            preview.contains("назад") || preview.contains("через")
        )
    }

    @Test
    fun `preview for style R in English contains relative word`() {
        val preview = TimestampGenerator.preview(zdt, 'R', Locale.US)
        assertTrue(
            "Ожидалось «ago» или «in», получено: $preview",
            preview.contains("ago") || preview.contains("in ")
        )
    }
}