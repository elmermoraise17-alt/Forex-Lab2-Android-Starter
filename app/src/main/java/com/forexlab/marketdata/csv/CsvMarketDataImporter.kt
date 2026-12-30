package com.forexlab.marketdata.csv

import com.forexlab.marketdata.model.Candle
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

/**
 * Resultado da importação de candles a partir de CSV.
 *
 * @param candles Candles importados com sucesso
 * @param errors Linhas que falharam ao serem parseadas (número da linha e motivo)
 */
data class CsvImportResult(
    val candles: List<Candle>,
    val errors: List<CsvImportError>
) {
    val isSuccessful: Boolean get() = errors.isEmpty()
    val successCount: Int get() = candles.size
    val failureCount: Int get() = errors.size
}

/**
 * Erro de importação de uma linha CSV.
 *
 * @param lineNumber Número da linha no arquivo (1-based)
 * @param line Conteúdo bruto da linha
 * @param reason Motivo da falha
 */
data class CsvImportError(
    val lineNumber: Int,
    val line: String,
    val reason: String
)

/**
 * Importador de candles a partir de arquivo CSV.
 *
 * Formato esperado (cabeçalho opcional):
 *   symbol,timestamp,open,high,low,close,volume
 *   EUR/USD,1704067200000,1.0850,1.0875,1.0840,1.0860,1500.0
 *
 * O timestamp deve estar em milissegundos (epoch UTC).
 */
class CsvMarketDataImporter {

    /**
     * Importa candles de um InputStream contendo CSV.
     *
     * @param inputStream Fluxo de dados do arquivo CSV
     * @param hasHeader Se a primeira linha é um cabeçalho a ser ignorado
     */
    fun importFromStream(inputStream: InputStream, hasHeader: Boolean = true): CsvImportResult {
        val candles = mutableListOf<Candle>()
        val errors = mutableListOf<CsvImportError>()
        val reader = BufferedReader(InputStreamReader(inputStream))

        try {
            var lineNumber = 0
            reader.lineSequence().forEach { line ->
                lineNumber++
                if (hasHeader && lineNumber == 1) {
                    // ignora cabeçalho
                    return@forEach
                }
                val trimmed = line.trim()
                if (trimmed.isEmpty()) {
                    return@forEach
                }
                val parts = trimmed.split(",").map { it.trim() }
                if (parts.size < 6) {
                    errors.add(CsvImportError(lineNumber, line, "Colunas insuficientes (mínimo 6: symbol,timestamp,open,high,low,close)"))
                    return@forEach
                }
                try {
                    val symbol = parts[0]
                    val timestamp = parts[1].toLong()
                    val open = parts[2].toDouble()
                    val high = parts[3].toDouble()
                    val low = parts[4].toDouble()
                    val close = parts[5].toDouble()
                    val volume = if (parts.size >= 7) parts[6].toDouble() else 0.0

                    val candle = Candle(
                        symbol = symbol,
                        timestamp = timestamp,
                        open = open,
                        high = high,
                        low = low,
                        close = close,
                        volume = volume
                    )

                    if (!candle.isValidOhlc()) {
                        errors.add(CsvImportError(lineNumber, line, "OHLC inválido: high < max(open,close) ou low > min(open,close) ou valores negativos"))
                    } else {
                        candles.add(candle)
                    }
                } catch (e: NumberFormatException) {
                    errors.add(CsvImportError(lineNumber, line, "Falha ao parsear números: ${e.message}"))
                }
            }
        } finally {
            reader.close()
        }

        return CsvImportResult(candles = candles.toList(), errors = errors.toList())
    }
}
