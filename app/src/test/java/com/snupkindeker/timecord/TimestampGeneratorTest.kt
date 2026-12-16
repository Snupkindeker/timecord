package com.snupkindeker.timecord

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class TimestampGeneratorTest {

    private val zdt = ZonedDateTime.of(2026, 12, 16, 17, 0, 0, 0, ZoneId.of("Europe/Moscow"))

    @Test
    fun `generates discord timestamp`() {
        val ts = TimestampGenerator.generate(zdt.toEpochSecond(), 'f')
        assertTrue(ts.startsWith("<t:"))
        assertTrue(ts.endsWith(":f>"))
    }

    @Test
    fun `preview for style R contains relative word`() {
        val preview = TimestampGenerator.preview(zdt, 'R')
        assertTrue(preview.contains("назад") || preview.contains("через"))
    }
}