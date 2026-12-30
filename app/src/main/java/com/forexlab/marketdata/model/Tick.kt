package com.forexlab.marketdata.model

data class Tick(
    val symbol: String,
    val timestamp: Long,
    val price: Double,
    val volume: Double = 0.0
) {
    val isValid: Boolean get() = price.isFinite() && price >= 0 && timestamp > 0
}
