package com.forexlab.marketdata.provider

import com.forexlab.marketdata.model.Candle
import com.forexlab.marketdata.model.MarketDataPoint
import com.forexlab.marketdata.model.Tick

/**
 * Interface independente para fornecedores de dados de mercado.
 *
 * Qualquer implementação (demonstração, API real, websocket, arquivo local)
 * deve cumprir este contrato para ser consumida pelo restante da aplicação.
 */
interface MarketDataProvider {

    /** Identificador legível do provedor (ex: "demo", "alpha-vantage", "csv-file"). */
    val providerId: String

    /**
     * Retorna o último ponto de dados para o símbolo, se disponível.
     */
    fun getLatestQuote(symbol: String): MarketDataPoint?

    /**
     * Retorna um histórico de candles para o símbolo e intervalo informados.
     *
     * @param symbol Símbolo do instrumento
     * @param fromTimestamp Início do período (epoch ms)
     * @param toTimestamp Fim do período (epoch ms)
     * @param intervalMinutes Intervalo do candle em minutos
     */
    fun getCandles(
        symbol: String,
        fromTimestamp: Long,
        toTimestamp: Long,
        intervalMinutes: Int
    ): List<Candle>

    /**
     * Assina cotações em tempo real (ou simuladas) para um símbolo.
     * O callback é invocado a cada novo tick disponível.
     */
    fun subscribeTicks(symbol: String, onTick: (Tick) -> Unit): Unit

    /** Cancela uma assinatura de ticks previamente registrada. */
    fun unsubscribeTicks(symbol: String): Unit
}
