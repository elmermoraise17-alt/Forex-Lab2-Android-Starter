package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle

/**
 * Resultado da detecção de candles duplicados.
 *
 * @param duplicates Pares de índices (i, j) onde o candle j é duplicado do candle i
 * @param duplicateIndices Índices dos candles identificados como duplicados
 */
data class DuplicateDetectionResult(
    val duplicates: List<Pair<Int, Int>>,
    val duplicateIndices: List<Int>
) {
    val hasDuplicates: Boolean get() = duplicates.isNotEmpty()
    val uniqueCount: Int
    get() = /* total de candles únicos */ 0 // definido no caller se necessário
}

/**
 * Detecta candles duplicados em uma lista.
 *
 * Um candle é considerado duplicado quando possui o mesmo símbolo e o mesmo
 * timestamp de outro candle já visto na lista.
 */
class DuplicateCandleDetector {

    /**
     * Detecta duplicados na lista informada.
     * Retorna os pares (índice original, índice duplicado) e a lista de índices duplicados.
     */
    fun detect(candles: List<Candle>): DuplicateDetectionResult {
        val seen = mutableMapOf<String, Int>() // "symbol|timestamp" -> índice original
        val duplicates = mutableListOf<Pair<Int, Int>>()
        val duplicateIndices = mutableListOf<Int>()

        candles.forEachIndexed { index, candle ->
            val key = "${candle.symbol}|${candle.timestamp}"
            val previousIndex = seen[key]
            if (previousIndex != null) {
                duplicates.add(previousIndex to index)
                duplicateIndices.add(index)
            } else {
                seen[key] = index
            }
        }

        return DuplicateDetectionResult(
            duplicates = duplicates.toList(),
            duplicateIndices = duplicateIndices.toList()
        )
    }

    /**
     * Remove candles duplicados, mantendo a primeira ocorrência de cada símbolo+timestamp.
     */
    fun removeDuplicates(candles: List<Candle>): List<Candle> {
        val seen = mutableSetOf<String>()
        return candles.filter { candle ->
            val key = "${candle.symbol}|${candle.timestamp}"
            if (key in seen) {
                false
            } else {
                seen.add(key)
                true
            }
        }
    }
}
