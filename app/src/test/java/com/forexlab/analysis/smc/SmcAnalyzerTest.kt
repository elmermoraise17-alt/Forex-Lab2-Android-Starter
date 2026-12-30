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

    @Test fun marksBearishFvgMitigation() {
        val gaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.10,1.11,1.08,1.09), c(1,1.08,1.09,1.02,1.03),
            c(2,1.04,1.05,1.00,1.01), c(3,1.07,1.08,1.06,1.07)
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

    @Test fun doesNotAssignBosBeforeSwingConfirmed() {
        // Com swingLength=2, um swing em índice 2 só é confirmado quando vemos índice 4
        // Não deve haver BOS/CHOCH antes do swing estar confirmado
        val candles = listOf(
            c(0,1.00,1.05,0.95,1.00), c(1,1.00,1.06,0.94,1.00),
            c(2,1.00,1.10,0.90,1.00), c(3,1.00,1.02,0.98,1.00),
            c(4,1.00,1.01,0.99,1.05) // close acima do swing high de 1.10? Não, 1.05 < 1.10
        )
        val swings = SmcAnalyzer.findSwings(candles, 2)
        // Swing high confirmado em índice 2 (preço 1.10)
        assertTrue(swings.any { it.index == 2 && it.type == SwingType.HIGH })
        val events = SmcAnalyzer.findStructureEvents(candles, swings, 2)
        // Não deve haver BOS antes do swing estar confirmado (índice 2 + 2 = 4)
        assertTrue(events.isEmpty() || events.all { it.index >= 4 })
    }

    @Test fun doesNotReuseOldSwingAfterReversal() {
        // Cenário: swing high alto, depois preço cai abaixo de swing low antigo,
        // depois sobe novamente. Não deve gerar CHOCH usando swing high antigo.
        val candles = listOf(
            c(0,1.00,1.10,0.95,1.00), c(1,1.00,1.12,0.96,1.00),
            c(2,1.00,1.15,0.97,1.00), c(3,1.00,1.05,0.90,1.00),
            c(4,1.00,1.03,0.88,1.00), c(5,1.00,1.04,0.89,1.00),
            c(6,1.00,1.06,0.92,1.08) // sobe acima do swing high antigo (1.15)? Não, 1.08 < 1.15
        )
        val swings = SmcAnalyzer.findSwings(candles, 2)
        val events = SmcAnalyzer.findStructureEvents(candles, swings, 2)
        // Deve haver eventos, mas não deve reutilizar swings antigos indevidamente
        // Verificar que não há eventos duplicados para o mesmo nível
        val brokenLevels = events.map { it.brokenLevel }.toSet()
        assertEquals(events.size, brokenLevels.size)
    }

    @Test fun fvgMitigationBothDirections() {
        // Bullish FVG mitigada
        val bullishGaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.00,1.02,0.99,1.01), c(1,1.03,1.08,1.03,1.07),
            c(2,1.06,1.10,1.05,1.09), c(3,1.08,1.09,1.04,1.06)
        ))
        assertNotNull(bullishGaps.single().mitigatedIndex)

        // Bearish FVG mitigada
        val bearishGaps = SmcAnalyzer.findFairValueGaps(listOf(
            c(0,1.10,1.11,1.08,1.09), c(1,1.08,1.09,1.02,1.03),
            c(2,1.04,1.05,1.00,1.01), c(3,1.07,1.08,1.06,1.07)
        ))
        assertNotNull(bearishGaps.single().mitigatedIndex)
    }
}
