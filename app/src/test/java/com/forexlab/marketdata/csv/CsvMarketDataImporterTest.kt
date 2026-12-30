package com.forexlab.marketdata.csv

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

class CsvMarketDataImporterTest {

    private fun csvInput(csv: String): ByteArrayInputStream {
        return ByteArrayInputStream(csv.toByteArray(StandardCharsets.UTF_8))
    }

    @Test
    fun `importacao de CSV valido deve retornar candles corretos`() {
        val csv = """symbol,timestamp,open,high,low,close,volume
EUR/USD,1704067200000,1.0850,1.0875,1.0840,1.0860,1500.0
GBP/USD,1704067260000,1.2640,1.2670,1.2630,1.2655,2200.0
"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = true)

        assertTrue("Importação não deveria ter erros: ${result.errors}", result.isSuccessful)
        assertEquals(2, result.successCount)
        assertEquals("EUR/USD", result.candles[0].symbol)
        assertEquals(1704067200000L, result.candles[0].timestamp)
        assertEquals(1.0850, result.candles[0].open, 0.000001)
        assertEquals(1.0875, result.candles[0].high, 0.000001)
        assertEquals(1.0840, result.candles[0].low, 0.000001)
        assertEquals(1.0860, result.candles[0].close, 0.000001)
        assertEquals(1500.0, result.candles[0].volume, 0.000001)
    }

    @Test
    fun `importacao sem cabeca deve funcionar`() {
        val csv = """EUR/USD,1704067200000,1.0850,1.0875,1.0840,1.0860,1500.0
"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = false)

        assertTrue("Sem cabeçalho não deveria ter erros: ${result.errors}", result.isSuccessful)
        assertEquals(1, result.successCount)
    }

    @Test
    fun `linha com colunas insuficientes deve gerar erro`() {
        val csv = """symbol,timestamp,open,high,low,close,volume
EUR/USD,1704067200000,1.0850,1.0875
"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = true)

        assertFalse("Deveria haver erro de colunas insuficientes", result.isSuccessful)
        assertEquals(1, result.failureCount)
        assertEquals("Colunas insuficientes", result.errors[0].reason.substringBefore(" ("))
        assertEquals(0, result.successCount)
    }

    @Test
    fun `OHLC invalido deve ser rejeitado`() {
        val csv = """symbol,timestamp,open,high,low,close,volume
EUR/USD,1704067200000,1.0860,1.0850,1.0840,1.0855,1500.0
"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = true)

        assertFalse("OHLC inválido deve ser rejeitado", result.isSuccessful)
        assertEquals(1, result.failureCount)
        assertTrue("Motivo deve mencionar OHLC", result.errors[0].reason.contains("OHLC"))
        assertEquals(0, result.successCount)
    }

    @Test
    fun `numero invalido deve gerar erro`() {
        val csv = """symbol,timestamp,open,high,low,close,volume
EUR/USD,abc,1.0850,1.0875,1.0840,1.0860,1500.0
"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = true)

        assertFalse("Timestamp invalido deve gerar erro", result.isSuccessful)
        assertEquals(1, result.failureCount)
        assertTrue("Motivo deve mencionar parsear", result.errors[0].reason.contains("parsear"))
    }

    @Test
    fun `linhas vazias devem ser ignoradas`() {
        val csv = """symbol,timestamp,open,high,low,close,volume

EUR/USD,1704067200000,1.0850,1.0875,1.0840,1.0860,1500.0

"""
        val importer = CsvMarketDataImporter()
        val result = importer.importFromStream(csvInput(csv), hasHeader = true)

        assertTrue("Linhas vazias devem ser ignoradas: ${result.errors}", result.isSuccessful)
        assertEquals(1, result.successCount)
    }
}
