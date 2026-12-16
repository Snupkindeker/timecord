package com.snupkindeker.timecord

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId

class TimestampParserTest {

    private val msk = ZoneId.of("Europe/Moscow")

    @Test
    fun `parses full date and time with alias`() {
        val result = TimestampParser.parse("16.12.2026 17:00 МСК", msk)
        assertNotNull(result.zonedDateTime)
        assertEquals(2026, result.zonedDateTime!!.year)
        assertEquals(12, result.zonedDateTime!!.monthValue)
        assertEquals(16, result.zonedDateTime!!.dayOfMonth)
        assertEquals(17, result.zonedDateTime!!.hour)
    }

    @Test
    fun `parses short date with seconds`() {
        val result = TimestampParser.parse("16.12.26 16:56:20", msk)
        assertNotNull(result.zonedDateTime)
        assertEquals(20, result.zonedDateTime!!.second)
    }

    @Test
    fun `parses time only and uses today`() {
        val result = TimestampParser.parse("16:00", msk)
        assertNotNull(result.zonedDateTime)
        assertEquals(16, result.zonedDateTime!!.hour)
        assertEquals(0, result.zonedDateTime!!.minute)
    }

    @Test
    fun `returns error for invalid format`() {
        val result = TimestampParser.parse("not a date", msk)
        assertNull(result.zonedDateTime)
        assertNotNull(result.error)
    }
}