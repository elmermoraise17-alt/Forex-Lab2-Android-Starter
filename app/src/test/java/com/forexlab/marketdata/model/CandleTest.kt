package com.forexlab.marketdata.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CandleTest {
    @Test
    fun `valid candle is valid`() {
        val candle = Candle("EUR/USD", 1704067200000, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        assertTrue(candle.isValidOhlc())
    }

    @Test
    fun `bullish and bearish`() {
        val bullish = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        val bearish = Candle("EUR/USD", 1, 1.0860, 1.0875, 1.0840, 1.0850, 0.0)
        assertTrue(bullish.isBullish)
        assertFalse(bearish.isBullish)
    }

    @Test
    fun `bodySize e range`() {
        val candle = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        assertEquals(0.0010, candle.bodySize, 0.000001)
        assertEquals(0.0035, candle.range, 0.000001)
    }
}
