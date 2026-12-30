package com.forexlab.analysis.smc

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.*
import org.junit.Test

class SmcAnalyzerTest {
    private fun c(i: Int, o: Double, h: Double, l: Double, close: Double) =
        Candle("EUR/USD", i * 60_000L, o, h, l, close)

    @Test fun detectsBullishFvg() {
        val gaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.00,1.02,0.99,1.01), c(1,1.03,1.08,1.03,1.07), c(2,1.06,1.10,1.05,1.09)
        ))
        assertEquals(1, gaps.size)
        assertEquals(GapDirection.BULLISH, gaps.single().direction)
        assertEquals(1.05, gaps.single().top, 0.000001)
        assertEquals(1.02, gaps.single().bottom, 0.000001)
        assertNull(gaps.single().mitigatedIndex)
    }

    @Test fun detectsBearishFvg() {
        val gaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.10,1.11,1.08,1.09), c(1,1.08,1.09,1.02,1.03), c(2,1.04,1.05,1.00,1.01)
        ))
        assertEquals(1, gaps.size)
        assertEquals(GapDirection.BEARISH, gaps.single().direction)
        assertEquals(1.08, gaps.single().top, 0.000001)
        assertEquals(1.05, gaps.single().bottom, 0.000001)
    }

    @Test fun marksBullishFvgMitigation() {
        val gaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.00,1.02,0.99,1.01), c(1,1.03,1.08,1.03,1.07),
            c(2,1.06,1.10,1.05,1.09), c(3,1.08,1.09,1.04,1.06)
        ))
        assertEquals(3, gaps.single().mitigatedIndex)
    }

    @Test fun detectsSwingHighAndLow() {
        val candles = listOf(
            c(0,1.0,1.1,0.9,1.0), c(1,1.0,1.2,0.8,1.0),
            c(2,1.0,1.5,0.7,1.0), c(3,1.0,1.2,0.8,1.0), c(4,1.0,1.1,0.9,1.0)
        )
        val swings = SmcAnalyzer.findSwings(candles, 2)
        assertTrue(swings.any { it.index == 2 && it.type == SwingType.HIGH })
        assertTrue(swings.any { it.index == 2 && it.type == SwingType.LOW })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidSwingLength() {
        SmcAnalyzer.findSwings(emptyList(), 0)
    }
}
