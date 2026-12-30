package com.forexlab.marketdata.model

/**
 * Representa um candle OHLC (Open, High, Low, Close) para um símbolo e período.
 *
 * @param symbol Símbolo do instrumento (ex: "EUR/USD")
 * @param timestamp Marca temporal de abertura do candle em milissegundos (epoch UTC)
 * @param open Preço de abertura
 * @param high Preço máximo do período
 * @param low Preço mínimo do período
 * @param close Preço de fechamento
 * @param volume Volume negociado no período
 */
data class Candle(
    val symbol: String,
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double = 0.0
) {
    /**
     * Retorna true se o candle é de alta (close >= open).
     */
    val isBullish: Boolean
        get() = close >= open

    /**
     * Retorna o tamanho do corpo do candle (|close - open|).
     */
    val bodySize: Double
        get() = (close - open).absoluteValue

    /**
     * Retorna o intervalo total (high - low).
     */
    val range: Double
        get() = high - low

    /**
     * Valida a integridade OHLC deste candle.
     * Um candle é válido quando:
     *  - open, high, low, close são finitos e não negativos
     *  - high >= max(open, close)
     *  - low <= min(open, close)
     */
    fun isValidOhlc(): Boolean {
        if (!open.isFinite() || !high.isFinite() || !low.isFinite() || !close.isFinite()) {
            return false
        }
        if (open < 0 || high < 0 || low < 0 || close < 0) {
            return false
        }
        if (high < max(open, close)) {
            return false
        }
        if (low > min(open, close)) {
            return false
        }
        return true
    }

    override fun toString(): String {
        return "Candle(symbol=$symbol, ts=$timestamp, O=$open, H=$high, L=$low, C=$close, V=$volume)"
    }
}
