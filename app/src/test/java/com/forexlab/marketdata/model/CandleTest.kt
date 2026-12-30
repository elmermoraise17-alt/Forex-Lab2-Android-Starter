package com.forexlab.marketdata.model

import org.junit.Assert.assertTrue
import org.junit.Test

class CandleTest {
    @Test
    fun `valid candle is valid`() {
        val candle = Candle("EUR/USD", 1704067200000, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        assertTrue(candle.isValidOhlc())
    }
}
