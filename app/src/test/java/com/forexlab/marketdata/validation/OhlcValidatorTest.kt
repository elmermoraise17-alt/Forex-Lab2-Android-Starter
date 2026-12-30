package com.forexlab.marketdata.validation

import com.forexlab.marketdata.model.Candle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OhlcValidatorTest {

    private val validator = OhlcValidator()

    @Test
    fun `candle valido deve retornar resultado valido`() {
        val candle = Candle("EUR/USD", 1704067200000, 1.0850, 1.0875, 1.0840, 1.0860, 1500.0)
        val result = validator.validate(candle)

        assertTrue("Candle válido não deveria ter erros: ${result.errors}", result.valid)
        assertTrue("Lista de erros deveria estar vazia", result.errors.isEmpty())
    }

    @Test
    fun `high abaixo do max(open,close) deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, 1.0860, 1.0850, 1.0840, 1.0855, 0.0)
        val result = validator.validate(candle)

        assertFalse("high < max(open,close) deve ser inválido", result.valid)
        assertTrue("Deveria mencionar high", result.errors.any { it.contains("high") })
    }

    @Test
    fun `low acima do min(open,close) deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0865, 1.0860, 0.0)
        val result = validator.validate(candle)

        assertFalse("low > min(open,close) deve ser inválido", result.valid)
        assertTrue("Deveria mencionar low", result.errors.any { it.contains("low") })
    }

    @Test
    fun `preço negativo deve ser invalido`() {
        val candle = Candle("EUR/USD", 1, -1.0850, 1.0875, 1.0840, 1.0860, 0.0)
        val result = validator.validate(candle)

        assertFalse("open negativo deve ser inválido", result.valid)
        assertTrue("Deveria mencionar negativo", result.errors.any { it.contains("negativo") })
    }

    @Test
    fun `validateAll deve retornar um resultado por candle`() {
        val candles = listOf(
            Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("EUR/USD", 2, 1.0860, 1.0875, 1.0850, 1.0870, 0.0)
        )
        val results = validator.validateAll(candles)

        assertEquals(2, results.size)
        assertTrue("Ambos devem ser válidos", results.all { it.valid })
    }

    @Test
    fun `validateAll deve detectar ordem cronologica invalida`() {
        val candles = listOf(
            Candle("EUR/USD", 1000, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("EUR/USD", 500, 1.0860, 1.0875, 1.0850, 1.0870, 0.0) // timestamp anterior
        )
        val results = validator.validateAll(candles)

        assertEquals(2, results.size)
        assertFalse("Candle fora de ordem cronológica deve ser inválido", results[1].valid)
        assertTrue("Deveria mencionar ordem cronológica", results[1].errors.any { it.contains("cronológica") })
    }

    @Test
    fun `areAllValid deve retornar true apenas quando todos validos`() {
        val validos = listOf(
            Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("GBP/USD", 2, 1.2640, 1.2670, 1.2630, 1.2655, 0.0)
        )
        val invalidos = listOf(
            Candle("EUR/USD", 1, 1.0850, 1.0875, 1.0840, 1.0860, 0.0),
            Candle("EUR/USD", 1, -1.0, 1.0875, 1.0840, 1.0860, 0.0)
        )

        assertTrue("Todos válidos deve retornar true", validator.areAllValid(validos))
        assertFalse("Pelo menos um inválido deve retornar false", validator.areAllValid(invalidos))
    }
}
