package com.forexlab.marketdata.csv

import com.forexlab.marketdata.model.Candle
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

data class CsvImportResult(val candles: List<Candle>, val errors: List<CsvImportError>) {
    val isSuccessful: Boolean get() = errors.isEmpty()
    val successCount: Int get() = candles.size
    val failureCount: Int get() = errors.size
}

data class CsvImportError(val lineNumber: Int, val line: String, val reason: String)

class CsvMarketDataImporter {
    fun importFromStream(inputStream: InputStream, hasHeader: Boolean = true): CsvImportResult {
        val candles = mutableListOf<Candle>()
        val errors = mutableListOf<CsvImportError>()
        val reader = BufferedReader(InputStreamReader(inputStream))
        try {
            var lineNumber = 0
            reader.lineSequence().forEach { line ->
                lineNumber++
                if (hasHeader && lineNumber == 1) return@forEach
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@forEach
                val parts = trimmed.split(",").map { it.trim() }
                if (parts.size < 6) {
                    errors.add(CsvImportError(lineNumber, line, "Colunas insuficientes"))
                    return@forEach
                }
                try {
                    val candle = Candle(
                        parts[0],
                        parts[1].toLong(),
                        parts[2].toDouble(),
                        parts[3].toDouble(),
                        parts[4].toDouble(),
                        parts[5].toDouble(),
                        if (parts.size >= 7) parts[6].toDouble() else 0.0
                    )
                    if (candle.isValidOhlc()) candles.add(candle)
                    else errors.add(CsvImportError(lineNumber, line, "OHLC invalido"))
                } catch (e: NumberFormatException) {
                    errors.add(CsvImportError(lineNumber, line, "Falha ao parsear numeros"))
                }
            }
        } finally {
            reader.close()
        }
        return CsvImportResult(candles.toList(), errors.toList())
    }
}
