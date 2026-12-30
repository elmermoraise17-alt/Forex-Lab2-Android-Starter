package com.forexlab.marketdata.model

data class Tick(
    val symbol: String,
    val timestamp: Long,
    val price: Double,
    val volume: Double = 0.0
)
