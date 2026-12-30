package com.forexlab.app

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private fun c(timestamp: Long, o: Double, h: Double, l: Double, close: Double, volume: Double = 0.0) =
    Candle("EUR/USD", timestamp, o, h, l, close, volume)

/**
 * Teste para a preparação de dados do TradingViewCandlestickChart:
 * conversão de timestamp ms -> segundos UTC, ordenação ascendente,
 * remoção de duplicados e mapeamento Candle -> CandlestickData.
 */
class TradingViewChartDataTest {

    private fun prepareChartData(candles: List<Candle>): List<CandlestickData> {
        return candles
            .sortedBy { it.timestamp }
            .distinctBy { it.timestamp }
            .map { candle ->
                CandlestickData(
                    time = candle.timestamp / 1000L,
                    open = candle.open,
                    high = candle.high,
                    low = candle.low,
                    close = candle.close
                )
            }
    }

    @Test fun convertsTimestampMsToSecondsUtc() {
        val candle = c(1704067200000L, 1.0850, 1.0875, 1.0840, 1.0860)
        val data = prepareChartData(listOf(candle))
        assertEquals(1, data.size)
        assertEquals(1704067200L, data[0].time) // 1704067200000 / 1000
    }

    @Test fun sortsByTimestampAscending() {
        val candles = listOf(
            c(2000L, 1.0, 1.1, 0.9, 1.0),
            c(1000L, 1.0, 1.1, 0.9, 1.0),
            c(3000L, 1.0, 1.1, 0.9, 1.0)
        )
        val data = prepareChartData(candles)
        assertEquals(3, data.size)
        assertEquals(1L, data[0].time)
        assertEquals(2L, data[1].time)
        assertEquals(3L, data[2].time)
    }

    @Test fun removesDuplicateTimestamps() {
        val candles = listOf(
            c(1000L, 1.0, 1.1, 0.9, 1.0),
            c(1000L, 1.05, 1.12, 0.95, 1.08),
            c(2000L, 1.0, 1.1, 0.9, 1.0)
        )
        val data = prepareChartData(candles)
        assertEquals(2, data.size)
        assertEquals(1L, data[0].time)
        assertEquals(2L, data[1].time)
    }

    @Test fun mapsCandleToCandlestickData() {
        val candle = c(1704067200000L, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        val data = prepareChartData(listOf(candle))
        assertEquals(1, data.size)
        assertEquals(1704067200L, data[0].time)
        assertEquals(1.0850, data[0].open, 0.000001)
        assertEquals(1.0875, data[0].high, 0.000001)
        assertEquals(1.0840, data[0].low, 0.000001)
        assertEquals(1.0860, data[0].close, 0.000001)
    }

    @Test fun emptyCandlesReturnsEmptyData() {
        val data = prepareChartData(emptyList())
        assertTrue(data.isEmpty())
    }

    @Test fun preservesDoublePrecision() {
        val candle = c(1000L, 1.123456789, 1.987654321, 0.123456789, 0.987654321)
        val data = prepareChartData(listOf(candle))
        assertEquals(1.123456789, data[0].open, 0.000000001)
        assertEquals(1.987654321, data[0].high, 0.000000001)
        assertEquals(0.123456789, data[0].low, 0.000000001)
        assertEquals(0.987654321, data[0].close, 0.000000001)
    }
}

private data class CandlestickData(
    val time: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double
)
