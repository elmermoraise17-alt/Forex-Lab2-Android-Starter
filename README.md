# Forex Lab 2 — Android

Aplicação Android nativa construída com Kotlin e Jetpack Compose.

## Versão 0.3.0 — Integração SMC / ICT

- Dashboard em modo de simulação.
- Ecrã Mercados ligado ao `DemoMarketDataProvider`.
- Gráfico local de velas OHLC.
- Importação de histórico CSV através do seletor de ficheiros Android.
- Resumo estatístico simples dos dados importados.
- **Análise SMC:** Swing Highs/Lows, Fair Value Gaps (bullish/bearish), eventos BOS/CHOCH.
- Testes unitários existentes para modelos, importador, validação e SMC.

**Aviso:** os preços apresentados pelo provider demo são gerados localmente e não são cotações reais nem dados em tempo real. A aplicação não executa ordens nem gere dinheiro real. A análise SMC é experimental e requer confirmação manual.

## Formato CSV

```csv
symbol,timestamp,open,high,low,close,volume
EUR/USD,1735603200000,1.0400,1.0450,1.0380,1.0430,1200
```

O timestamp deve estar em milissegundos Unix. A primeira linha é tratada como cabeçalho.

## Compilação e testes

Requisitos: JDK 17, Android SDK API 35, Gradle 8.9.

```bash
gradle --no-daemon :app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug
```

## GitHub Actions

O workflow executa automaticamente em pushes para `main` e `feature/market-data-engine-v0-2`, e também pode ser iniciado manualmente. O APK Debug é publicado como artefacto.

## Identificadores

- Application ID: `com.forexlab.app`
- Versão: `0.3.0`
- Version code: `3`
- Min SDK: 23
- Target SDK: 35

## Licenças de terceiros

Consulte `THIRD_PARTY_NOTICES.md` para informações sobre a implementação SMC baseada em conceitos de [joshyattridge/smart-money-concepts](https://github.com/joshyattridge/smart-money-concepts).
