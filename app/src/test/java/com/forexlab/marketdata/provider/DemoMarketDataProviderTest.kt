package com.forexlab.marketdata.provider

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoMarketDataProviderTest {

    @Test
    fun `providerId deve ser "demo"`() {
        val provider = DemoMarketDataProvider()
        assertEquals("demo", provider.providerId)
    }

    @Test
    fun `getLatestQuote deve retornar dado para simbolo conhecido`() {
        val provider = DemoMarketDataProvider()
        val quote = provider.getLatestQuote("EUR/USD")
        assertNotNull("Não deve retornar null para EUR/USD", quote)
        assertEquals("EUR/USD", quote?.symbol)
        assertTrue("bid deve ser finito e positivo", quote?.bid ?: -1.0 > 0.0)
        assertTrue("ask deve ser maior que bid", quote?.ask ?: 0.0 > quote?.bid ?: 0.0)
    }

    @Test
    fun `getLatestQuote deve retornar null para simbolo desconhecido`() {
        val provider = DemoMarketDataProvider()
        val quote = provider.getLatestQuote("XXX/YYY")
        assertNull("Simbolo desconhecido deve retornar null", quote)
    }

    @Test
    fun `mesma semente deve produzir mesmos candles (deterministico)`() {
        val from = 1704067200000L
        val to = 1704067200000L + 5 * 60_000L
        val p1 = DemoMarketDataProvider(seed = 42)
        val p2 = DemoMarketDataProvider(seed = 42)
        val c1 = p1.getCandles("EUR/USD", from, to, 1)
        val c2 = p2.getCandles("EUR/USD", from, to, 1)
        assertEquals("Mesma semente deve gerar mesma quantidade de candles", c1.size, c2.size)
        c1.indices.forEach { i ->
            assertEquals("Candle $i deve ser determinístico", c1[i], c2[i])
        }
    }

    @Test
    fun `sementes diferentes devem produzir resultados diferentes`() {
        val from = 1704067200000L
        val to = 1704067200000L + 100 * 60_000L
        val p1 = DemoMarketDataProvider(seed = 1)
        val p2 = DemoMarketDataProvider(seed = 2)
        val c1 = p1.getCandles("EUR/USD", from, to, 1)
        val c2 = p2.getCandles("EUR/USD", from, to, 1)
        assertFalse("Sementes diferentes devem gerar sequências diferentes", c1 == c2)
    }

    @Test
    fun `getCandles deve retornar vazio para simbolo desconhecido`() {
        val provider = DemoMarketDataProvider()
        val candles = provider.getCandles("XXX/YYY", 0, 100000, 1)
        assertTrue("Simbolo desconhecido deve retornar lista vazia", candles.isEmpty())
    }

    @Test
    fun `candles gerados devem ter OHLC valido`() {
        val provider = DemoMarketDataProvider(seed = 42)
        val from = 1704067200000L
        val to = 1704067200000L + 50 * 60_000L
        val candles = provider.getCandles("EUR/USD", from, to, 1)
        assertTrue("Deveria gerar pelo menos um candle", candles.isNotEmpty())
        candles.forEach { candle ->
            assertTrue("Candle ${candle.timestamp} deve ter OHLC válido", candle.isValidOhlc())
            assertEquals("EUR/USD", candle.symbol)
        }
    }

    @Test
    fun `subscribeTicks e unsubscribeTicks nao devem lancar excecao`() {
        val provider = DemoMarketDataProvider()
        provider.subscribeTicks("EUR/USD") { /* no-op */ }
        provider.unsubscribeTicks("EUR/USD")
        // Se chegou aqui sem excecao, passou
    }
}
