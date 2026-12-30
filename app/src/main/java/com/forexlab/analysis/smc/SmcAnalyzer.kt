package com.forexlab.analysis.smc

import com.forexlab.marketdata.model.Candle

enum class SwingType { HIGH, LOW }
enum class StructureDirection { BULLISH, BEARISH }
enum class StructureType { BOS, CHOCH }
enum class GapDirection { BULLISH, BEARISH }

data class SwingPoint(val index: Int, val type: SwingType, val price: Double)
data class FairValueGap(
    val index: Int, val direction: GapDirection, val top: Double,
    val bottom: Double, val mitigatedIndex: Int? = null
)
data class StructureEvent(
    val index: Int, val type: StructureType,
    val direction: StructureDirection, val brokenLevel: Double
)
data class SmcAnalysisResult(
    val swings: List<SwingPoint>,
    val fairValueGaps: List<FairValueGap>,
    val structureEvents: List<StructureEvent>
)

/**
 * Initial deterministic on-device SMC implementation.
 * This is not a complete or behaviorally identical port of the upstream Python package.
 * Candles are expected to contain valid OHLC values and are analyzed oldest-first.
 */
object SmcAnalyzer {
    fun analyze(candles: List<Candle>, swingLength: Int = 3): SmcAnalysisResult {
        require(swingLength >= 1) { "swingLength must be >= 1" }
        if (candles.size < 3) return SmcAnalysisResult(emptyList(), emptyList(), emptyList())
        val ordered = candles.sortedBy { it.timestamp }
        require(ordered.all { it.isValidOhlc() }) { "All candles must contain valid OHLC values" }
        val swings = findSwings(ordered, swingLength)
        return SmcAnalysisResult(swings, findFairValueGaps(ordered), findStructureEvents(ordered, swings))
    }

    fun findSwings(candles: List<Candle>, swingLength: Int = 3): List<SwingPoint> {
        require(swingLength >= 1) { "swingLength must be >= 1" }
        if (candles.size < swingLength * 2 + 1) return emptyList()
        val result = mutableListOf<SwingPoint>()
        for (i in swingLength until candles.size - swingLength) {
            val current = candles[i]
            val window = candles.subList(i - swingLength, i + swingLength + 1)
            val isHigh = window.withIndex().all { (offset, c) -> offset == swingLength || current.high > c.high }
            val isLow = window.withIndex().all { (offset, c) -> offset == swingLength || current.low < c.low }
            if (isHigh) result += SwingPoint(i, SwingType.HIGH, current.high)
            if (isLow) result += SwingPoint(i, SwingType.LOW, current.low)
        }
        return result
    }

    fun findFairValueGaps(candles: List<Candle>): List<FairValueGap> {
        if (candles.size < 3) return emptyList()
        val result = mutableListOf<FairValueGap>()
        for (i in 1 until candles.lastIndex) {
            val prev = candles[i - 1]
            val current = candles[i]
            val next = candles[i + 1]
            val bullish = prev.high < next.low && current.close > current.open
            val bearish = prev.low > next.high && current.close < current.open
            if (bullish) {
                val top = next.low
                val bottom = prev.high
                val mitigated = (i + 2 until candles.size).firstOrNull { candles[it].low <= top }
                result += FairValueGap(i, GapDirection.BULLISH, top, bottom, mitigated)
            } else if (bearish) {
                val top = prev.low
                val bottom = next.high
                val mitigated = (i + 2 until candles.size).firstOrNull { candles[it].high >= bottom }
                result += FairValueGap(i, GapDirection.BEARISH, top, bottom, mitigated)
            }
        }
        return result
    }

    fun findStructureEvents(candles: List<Candle>, swings: List<SwingPoint>): List<StructureEvent> {
        if (candles.isEmpty() || swings.isEmpty()) return emptyList()
        val highs = swings.filter { it.type == SwingType.HIGH }
        val lows = swings.filter { it.type == SwingType.LOW }
        if (highs.isEmpty() || lows.isEmpty()) return emptyList()
        val events = mutableListOf<StructureEvent>()
        val consumedHighs = mutableSetOf<Int>()
        val consumedLows = mutableSetOf<Int>()
        var trend: StructureDirection? = null
        for (i in candles.indices) {
            val latestHigh = highs.lastOrNull { it.index < i }
            val latestLow = lows.lastOrNull { it.index < i }
            val high = latestHigh?.takeIf { it.index !in consumedHighs }
            val low = latestLow?.takeIf { it.index !in consumedLows }
            if (high != null && candles[i].close > high.price) {
                val direction = StructureDirection.BULLISH
                events += StructureEvent(i, if (trend == null || trend == direction) StructureType.BOS else StructureType.CHOCH, direction, high.price)
                trend = direction
                consumedHighs += high.index
            } else if (low != null && candles[i].close < low.price) {
                val direction = StructureDirection.BEARISH
                events += StructureEvent(i, if (trend == null || trend == direction) StructureType.BOS else StructureType.CHOCH, direction, low.price)
                trend = direction
                consumedLows += low.index
            }
        }
        return events
    }
}
