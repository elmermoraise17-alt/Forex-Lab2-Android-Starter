package com.forexlab.marketdata.provider

import com.forexlab.marketdata.model.Candle
import com.forexlab.marketdata.model.MarketDataPoint
import com.forexlab.marketdata.model.Tick

class DemoMarketDataProvider(private val seed: Long = 42) : MarketDataProvider {
    override val providerId: String = "demo"
    private val rng = java.util.Random(seed)
    private val basePrices = mapOf(
        "EUR/USD" to 1.0850,
        "GBP/USD" to 1.2650,
        "XAU/USD" to 2030.0,
        "USD/JPY" to 149.50,
        "BTC/USD" to 67000.0
    )

    override fun getLatestQuote(symbol: String): MarketDataPoint? {
        val base = basePrices[symbol] ?: return null
        val spread = if (symbol == "XAU/USD") 0.05 else if (symbol == "BTC/USD") 5.0 else 0.00015
        val bid = base + rng.nextGaussian() * base * 0.0005
        val ask = bid + spread
        return MarketDataPoint(symbol, System.currentTimeMillis(), bid, ask, (bid + ask) / 2.0, 1000.0 + rng.nextDouble() * 9000.0)
    }

    override fun getCandles(symbol: String, fromTimestamp: Long, toTimestamp: Long, intervalMinutes: Int): List<Candle> {
        val base = basePrices[symbol] ?: return emptyList()
        val candles = mutableListOf<Candle>()
        val intervalMs = intervalMinutes.toLong() * 60_000L
        var time = fromTimestamp
        var price = base
        while (time <= toTimestamp) {
            val change = rng.nextGaussian() * price * 0.001
            val open = price
            val close = (price + change).coerceAtLeast(0.0001)
            val volatility = price * 0.0005
            val high = maxOf(open, close) + rng.nextDouble() * volatility
            val low = minOf(open, close) - rng.nextDouble() * volatility
            candles.add(Candle(symbol, time, open, high, low, close, 100.0 + rng.nextDouble() * 1000.0))
            price = close
            time += intervalMs
        }
        return candles
    }

    override fun subscribeTicks(symbol: String, onTick: (Tick) -> Unit) {}
    override fun unsubscribeTicks(symbol: String) {}
}
