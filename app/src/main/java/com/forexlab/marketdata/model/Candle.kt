package com.forexlab.marketdata.model

data class Candle(
    val symbol: String,
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double = 0.0
) {
    val isBullish: Boolean get() = close >= open
    val bodySize: Double get() = (close - open).absoluteValue
    val range: Double get() = high - low

    fun isValidOhlc(): Boolean {
        if (!open.isFinite() || !high.isFinite() || !low.isFinite() || !close.isFinite()) return false
        if (open < 0 || high < 0 || low < 0 || close < 0) return false
        if (high < maxOf(open, close)) return false
        if (low > minOf(open, close)) return false
        return true
    }
}
