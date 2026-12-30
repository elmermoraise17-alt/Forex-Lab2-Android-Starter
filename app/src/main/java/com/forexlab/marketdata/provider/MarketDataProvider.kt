package com.forexlab.marketdata.provider

import com.forexlab.marketdata.model.Candle
import com.forexlab.marketdata.model.MarketDataPoint
import com.forexlab.marketdata.model.Tick

interface MarketDataProvider {
    val providerId: String
    fun getLatestQuote(symbol: String): MarketDataPoint?
    fun getCandles(symbol: String, fromTimestamp: Long, toTimestamp: Long, intervalMinutes: Int): List<Candle>
    fun subscribeTicks(symbol: String, onTick: (Tick) -> Unit)
    fun unsubscribeTicks(symbol: String)
}
