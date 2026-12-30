package com.forexlab.marketdata.model

/**
 * Representa um tick (cotação pontual) de mercado.
 *
 * @param symbol Símbolo do instrumento
 * @param timestamp Marca temporal em milissegundos (epoch UTC)
 * @param price Preço do tick
 * @param volume Volume associado
 */
data class Tick(
    val symbol: String,
    val timestamp: Long,
    val price: Double,
    val volume: Double = 0.0
) {
    val isValid: Boolean
        get() = price.isFinite() && price >= 0 && timestamp > 0
}
