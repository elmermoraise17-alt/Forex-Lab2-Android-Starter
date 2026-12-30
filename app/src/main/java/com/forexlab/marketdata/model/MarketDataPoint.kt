package com.forexlab.marketdata.model

/**
 * Representa um ponto de dados de mercado genérico.
 *
 * @param symbol Símbolo do instrumento (ex: "EUR/USD", "XAU/USD")
 * @param timestamp Marca temporal em milissegundos (epoch UTC)
 * @param bid Preço de compra (bid)
 * @param ask Preço de venda (ask)
 * @param last Último preço negociado
 * @param volume Volume associado ao ponto de dados
 */
data class MarketDataPoint(
    val symbol: String,
    val timestamp: Long,
    val bid: Double,
    val ask: Double,
    val last: Double,
    val volume: Double = 0.0
) {
    val mid: Double
        get() = (bid + ask) / 2.0
    val spread: Double
        get() = ask - bid
}
