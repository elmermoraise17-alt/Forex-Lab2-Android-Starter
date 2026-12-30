package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle

data class OhlcValidationResult(val valid: Boolean, val errors: List<String>) {
    val hasErrors: Boolean get() = errors.isNotEmpty()
}

class OhlcValidator {
    fun validate(candle: Candle): OhlcValidationResult {
        val errors = mutableListOf<String>()
        if (!candle.open.isFinite() || !candle.high.isFinite() || !candle.low.isFinite() || !candle.close.isFinite())
            errors.add("Precos nao finitos")
        if (candle.open < 0 || candle.high < 0 || candle.low < 0 || candle.close < 0)
            errors.add("Precos negativos")
        if (candle.high < maxOf(candle.open, candle.close))
            errors.add("high invalido")
        if (candle.low > minOf(candle.open, candle.close))
            errors.add("low invalido")
        return OhlcValidationResult(errors.isEmpty(), errors.toList())
    }

    fun validateAll(candles: List<Candle>): List<OhlcValidationResult> {
        return candles.mapIndexed { index, candle ->
            val result = validate(candle)
            if (index > 0 && candle.timestamp < candles[index - 1].timestamp) {
                OhlcValidationResult(false, result.errors + listOf("Fora de ordem cronológica"))
            } else {
                result
            }
        }
    }

    fun areAllValid(candles: List<Candle>): Boolean = validateAll(candles).all { it.valid }
}
