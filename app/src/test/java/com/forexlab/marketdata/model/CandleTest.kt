package com.forexlab.marketdata.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CandleTest {

    @Test
    fun `candle valido OHLC deve retornar true`() {
        val candle = Candle("EUR/USD", 1704067200000, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        assertTrue("Candle OHLC válido deveria passar na validação", candle.isValidOhlc())
    }

    @Test
    fun `candle de alta tem close maior ou igual ao open`() {
        val bullish = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        val bearish = Candle("EUR/USD", 1, 1.0860, 1.0875, 1.0840, 1.0850, 0.0)
        assertTrue("Candle de alta deve ser bullish", bullish.isBullish)
        assertFalse("Candle de baixa não deve ser bullish", bearish.isBullish)
    }

    @Test
    fun `bodySize e range devem ser calculados corretamente`() {
        val candle = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        assertEquals(0.0010, candle.bodySize, 0.000001)
        assertEquals(0.0035, candle.range, 0.000001)
    }

    @Test
    fun `high menor que max(open,close) deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, 1.0860, 1.0850, 1.0840, 1.0855, 0.0)
        assertFalse("high abaixo do max(open,close) deve ser inválido", candle.isValidOhlc())
    }

    @Test
    fun `low maior que min(open,close) deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0865, 1.0860, 0.0)
        assertFalse("low acima do min(open,close) deve ser inválido", candle.isValidOhlc())
    }

    @Test
    fun `preço negativo deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, -1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        assertFalse("open negativo deve ser inválido", candle.isValidOhlc())
    }

    @Test
    fun `toString deve conter simbolo e preços`() {
        val candle = Candle("EUR/USD", 1704067200000, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        val s = candle.toString()
        assertTrue("toString deve conter o símbolo", s.contains("EUR/USD"))
        assertTrue("toString deve conter o timestamp", s.contains("1704067200000"))
    }
}
