package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle

/**
 * Resultado da validação de um candle OHLC.
 *
 * @param valid Se o candle passou em todas as validações
 * @param errors Lista de mensagens de erro, vazia quando válido
 */
data class OhlcValidationResult(
    val valid: Boolean,
    val errors: List<String>
) {
    val hasErrors: Boolean get() = errors.isNotEmpty()
}

/**
 * Validador de integridade OHLC e cronologia de candles.
 *
 * Verifica se cada candle respeita as regras de consistência:
 *  - high >= max(open, close)
 *  - low <= min(open, close)
 *  - todos os preços finitos e não negativos
 *  - timestamps em ordem cronológica (quando validando uma lista)
 */
class OhlcValidator {

    /**
     * Valida um único candle.
     */
    fun validate(candle: Candle): OhlcValidationResult {
        val errors = mutableListOf<String>()

        if (!candle.open.isFinite() || !candle.high.isFinite() ||
            !candle.low.isFinite() || !candle.close.isFinite()
        ) {
            errors.add("Preços contêm valores não finitos (NaN/Infinito)")
        }

        if (candle.open < 0 || candle.high < 0 || candle.low < 0 || candle.close < 0) {
            errors.add("Preços não podem ser negativos")
        }

        if (candle.high < maxOf(candle.open, candle.close)) {
            errors.add("high (${candle.high}) deve ser >= max(open, close) = ${maxOf(candle.open, candle.close)}")
        }

        if (candle.low > minOf(candle.open, candle.close)) {
            errors.add("low (${candle.low}) deve ser <= min(open, close) = ${minOf(candle.open, candle.close)}")
        }

        return OhlcValidationResult(valid = errors.isEmpty(), errors = errors.toList())
    }

    /**
     * Valida uma lista de candles, incluindo a ordem cronológica dos timestamps.
     * Retorna uma lista de resultados, um por candle, na mesma ordem da entrada.
     */
    fun validateAll(candles: List<Candle>): List<OhlcValidationResult> {
        return candles.mapIndexed { index, candle ->
            val result = validate(candle)
            // Verifica ordem cronológica em relação ao candle anterior
            if (index > 0 && candle.timestamp < candles[index - 1].timestamp) {
                val additional = result.errors + listOf("Timestamp (${candle.timestamp}) anterior ao candle anterior (${candles[index - 1].timestamp}) - fora de ordem cronológica")
                OhlcValidationResult(valid = false, errors = additional)
            } else {
                result
            }
        }
    }

    /**
     * Retorna true apenas se todos os candles da lista forem válidos e estiverem em ordem cronológica.
     */
    fun areAllValid(candles: List<Candle>): Boolean {
        return validateAll(candles).all { it.valid }
    }
}
