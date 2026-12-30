package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuplicateCandleDetectorTest {

    private val detector = DuplicateCandleDetector()

    @Test
    fun `lista sem duplicados deve retornar resultado vazio`() {
        val candles = listOf(
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("EUR/USD", 2000, 1.0860, 1.0875, 1.0850, 1.0870, 0.0),
            Candle("GBP/USD", 1000, 1.2640, 1.2670, 1.2630, 1.2655, 0.0) // mesmo timestamp, simbolo diferente
        )
        val result = detector.detect(candles)

        assertFalse("Não deve haver duplicados", result.hasDuplicates)
        assertTrue("Lista de duplicados deveria estar vazia", result.duplicates.isEmpty())
        assertTrue("Lista de índices duplicados deveria estar vazia", result.duplicateIndices.isEmpty())
    }

    @Test
    fun `deve detectar velas duplicadas por simbolo e timestamp`() {
        val candles = listOf(
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0), // índice 0
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0), // índice 1 - duplicado
            Candle("EUR/USD", 2000, 1.0860, 1.0875, 1.0850, 1.0870, 0.0), // índice 2
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0)  // índice 3 - duplicado do 0
        )
        val result = detector.detect(candles)

        assertTrue("Deveria detectar duplicados", result.hasDuplicates)
        assertEquals(2, result.duplicates.size)
        assertEquals(0 to 1, result.duplicates[0])
        assertEquals(0 to 3, result.duplicates[1])
        assertEquals(listOf(1, 3), result.duplicateIndices)
    }

    @Test
    fun `mesmo timestamp com simbolos diferentes nao sao duplicados`() {
        val candles = listOf(
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("GBP/USD", 1000, 1.2640, 1.2670, 1.2630, 1.2655, 0.0)
        )
        val result = detector.detect(candles)

        assertFalse("Símbolos diferentes com mesmo timestamp não são duplicados", result.hasDuplicates)
    }

    @Test
    fun `removeDuplicates deve manter primeira ocorrencia`() {
        val candles = listOf(
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 100.0), // primeira - manter
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 200.0), // duplicado - remover
            Candle("EUR/USD", 2000, 1.0860, 1.0875, 1.0850, 1.0870, 300.0), // manter
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 400.0)  // duplicado - remover
        )
        val unique = detector.removeDuplicates(candles)

        assertEquals(2, unique.size)
        assertEquals(100.0, unique[0].volume, 0.000001) // primeira ocorrência
        assertEquals(300.0, unique[1].volume, 0.000001)
    }

    @Test
    fun `lista vazia nao deve causar erro`() {
        val result = detector.detect(emptyList())

        assertFalse("Lista vazia não deve ter duplicados", result.hasDuplicates)
        assertTrue(result.duplicateIndices.isEmpty())
    }
}
