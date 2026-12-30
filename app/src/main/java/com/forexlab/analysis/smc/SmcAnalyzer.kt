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
 *
 * Auditoria v0.3 — correções aplicadas:
 * - Swing points só são considerados confirmados quando existem barras futuras suficientes
 *   (janela simétrica). Não atribuímos BOS/CHOCH a uma barra anterior ao momento em que o
 *   swing ficou confirmado.
 * - A lógica de estrutura não volta a usar um swing antigo depois de um swing mais recente
 *   ter sido quebrado. Cada swing só é consumido uma vez e swings antigos do tipo oposto
 *   são invalidados quando ocorre uma quebra de estrutura na direção oposta.
 * - A mitigação de FVG: uma FVG bullish fica mitigada quando uma vela posterior tem low <= top;
 *   uma FVG bearish fica mitigada quando uma vela posterior tem high >= bottom.
 */
object SmcAnalyzer {
    fun analyze(candles: List<Candle>, swingLength: Int = 3): SmcAnalysisResult {
        require(swingLength >= 1) { "swingLength must be >= 1" }
        if (candles.size < 3) return SmcAnalysisResult(emptyList(), emptyList(), emptyList())
        val ordered = candles.sortedBy { it.timestamp }
        require(ordered.all { it.isValidOhlc() }) { "All candles must contain valid OHLC values" }
        val swings = findSwings(ordered, swingLength)
        return SmcAnalysisResult(swings, findFairValueGaps(ordered), findStructureEvents(ordered, swings, swingLength))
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
                // Mitigação: primeira vela depois da FVG cujo low <= top
                val mitigated = (i + 2 until candles.size).firstOrNull { candles[it].low <= top }
                result += FairValueGap(i, GapDirection.BULLISH, top, bottom, mitigated)
            } else if (bearish) {
                val top = prev.low
                val bottom = next.high
                // Mitigação: primeira vela depois da FVG cujo high >= bottom
                val mitigated = (i + 2 until candles.size).firstOrNull { candles[it].high >= bottom }
                result += FairValueGap(i, GapDirection.BEARISH, top, bottom, mitigated)
            }
        }
        return result
    }

    fun findStructureEvents(
        candles: List<Candle>,
        swings: List<SwingPoint>,
        swingLength: Int = 3
    ): List<StructureEvent> {
        if (candles.isEmpty() || swings.isEmpty()) return emptyList()
        val highs = swings.filter { it.type == SwingType.HIGH }
        val lows = swings.filter { it.type == SwingType.LOW }
        if (highs.isEmpty() || lows.isEmpty()) return emptyList()
        val events = mutableListOf<StructureEvent>()
        val consumedHighs = mutableSetOf<Int>()
        val consumedLows = mutableSetOf<Int>()
        var trend: StructureDirection? = null
        for (i in candles.indices) {
            // Só considerar swings já confirmados: index <= i - swingLength
            // Isso evita atribuir BOS/CHOCH a uma barra anterior ao momento em que o swing foi confirmado
            val confirmationIndex = i - swingLength
            val latestHigh = highs.lastOrNull { h -> h.index <= confirmationIndex && h.index !in consumedHighs }
            val latestLow = lows.lastOrNull { l -> l.index <= confirmationIndex && l.index !in consumedLows }
            val high = latestHigh
            val low = latestLow
            if (high != null && candles[i].close > high.price) {
                val direction = StructureDirection.BULLISH
                val eventType = if (trend == null || trend == direction) StructureType.BOS else StructureType.CHOCH
                events += StructureEvent(i, eventType, direction, high.price)
                trend = direction
                consumedHighs += high.index
                // Invalidar swings baixos antigos: não voltar a eles depois de uma alta de estrutura
                consumedLows.addAll(lows.filter { it.index < high.index }.map { it.index })
            } else if (low != null && candles[i].close < low.price) {
                val direction = StructureDirection.BEARISH
                val eventType = if (trend == null || trend == direction) StructureType.BOS else StructureType.CHOCH
                events += StructureEvent(i, eventType, direction, low.price)
                trend = direction
                consumedLows += low.index
                // Invalidar swings altos antigos: não voltar a eles depois de uma baixa de estrutura
                consumedHighs.addAll(highs.filter { it.index < low.index }.map { it.index })
            }
        }
        return events
    }
}
