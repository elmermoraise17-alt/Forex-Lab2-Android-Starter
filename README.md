# Forex Lab 2 — Android

Aplicação Android nativa construída com Kotlin e Jetpack Compose.

## Versão 0.4.0 — TradingView Lightweight Charts + Open UI Patterns

- Dashboard em modo de simulação.
- Ecrã Mercados ligado ao `DemoMarketDataProvider`.
- **Gráfico interativo com TradingView Lightweight Charts Android wrapper** (velas OHLC).
- **Seletor de timeframe** (1D, 1W, 1M) com padrão Trading View (tabs + morphing).
- **Indicador de preço atual** com variação (padrão Trading View tooltip).
- **Cor de fundo adaptativa** baseada na performance (padrão Stocks: verde=alta, vermelho=baixa).
- Importação de histórico CSV através do seletor de ficheiros Android.
- Resumo estatístico simples dos dados importados.
- **Análise SMC:** Swing Highs/Lows, Fair Value Gaps (bullish/bearish), eventos BOS/CHOCH.
- Testes unitários existentes para modelos, importador, validação, SMC e dados do chart.

**Padrões Open UI aplicados (21ar/open-ui):**
- **Trading View** (ref 1991653654): drag/scrub com tooltip, morphing entre timeframes, cor vermelho/verde
- **Apple Stocks** (ref 1120396082): swipe entre ativos, background adapta à performance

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
- Versão: `0.4.0`
- Version code: `4`
- Min SDK: 23
- Target SDK: 35

## Dependências de terceiros

- **TradingView Lightweight Charts** (Apache 2.0): `com.tradingview:lightweightcharts:4.0.0`
  - Usa WebView; requer Android System WebView/Chrome WebView com ES2020.
  - Atribuição obrigatória: identificar TradingView como criador, incluir notice oficial e link para https://www.tradingview.com/.
- **Smart Money Concepts**: implementação baseada em conceitos de [joshyattridge/smart-money-concepts](https://github.com/joshyattridge/smart-money-concepts) (MIT).

Consulte `THIRD_PARTY_NOTICES.md` para os textos oficiais de atribuição.

## Limitações

- Não há cotações reais ou feed em tempo real.
- Não há backtesting, sinais SMC/ICT, previsões IA nem execução de ordens.
- O wrapper TradingView requer WebView com ES2020 (Android System WebView/Chrome).
- Testes executados em CI/emulador; não validado em dispositivo Android 11 real.
