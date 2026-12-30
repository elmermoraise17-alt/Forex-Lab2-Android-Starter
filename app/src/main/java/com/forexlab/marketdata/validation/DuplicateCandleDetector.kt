package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle

data class DuplicateDetectionResult(
    val duplicates: List<Pair<Int, Int>>,
    val duplicateIndices: List<Int>
) {
    val hasDuplicates: Boolean get() = duplicates.isNotEmpty()
}

class DuplicateCandleDetector {
    fun detect(candles: List<Candle>): DuplicateDetectionResult {
        val seen = mutableMapOf<String, Int>()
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
        return DuplicateDetectionResult(duplicates.toList(), duplicateIndices.toList())
    }

    fun removeDuplicates(candles: List<Candle>): List<Candle> {
        val seen = mutableSetOf<String>()
        return candles.filter { candle ->
            val key = "${candle.symbol}|${candle.timestamp}"
            if (key in seen) false else { seen.add(key); true }
        }
    }
}
