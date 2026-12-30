package com.forexlab.marketdata.model

data class MarketDataPoint(
    val symbol: String,
    val timestamp: Long,
    val bid: Double,
    val ask: Double,
    val last: Double,
    val volume: Double = 0.0
) {
    val mid: Double get() = (bid + ask) / 2.0
    val spread: Double get() = ask - bid
}
