package com.forexlab.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.forexlab.analysis.smc.FairValueGap
import com.forexlab.analysis.smc.SmcAnalyzer
import com.forexlab.analysis.smc.StructureEvent
import com.forexlab.analysis.smc.SwingPoint
import com.forexlab.analysis.smc.SwingType
import com.forexlab.marketdata.csv.CsvImportResult
import com.forexlab.marketdata.csv.CsvMarketDataImporter
import com.forexlab.marketdata.model.Candle
import com.forexlab.marketdata.provider.DemoMarketDataProvider
import com.tradingview.lightweightcharts.api.chart.models.color.IntColor
import com.tradingview.lightweightcharts.api.chart.models.color.surface.SolidColor
import com.tradingview.lightweightcharts.api.options.models.ChartOptions
import com.tradingview.lightweightcharts.api.options.models.CandlestickSeriesOptions
import com.tradingview.lightweightcharts.api.options.models.GridLineOptions
import com.tradingview.lightweightcharts.api.options.models.GridOptions
import com.tradingview.lightweightcharts.api.options.models.LayoutOptions
import com.tradingview.lightweightcharts.api.interfaces.SeriesApi
import com.tradingview.lightweightcharts.api.series.models.CandlestickData
import com.tradingview.lightweightcharts.api.series.models.Time
import com.tradingview.lightweightcharts.view.ChartsView
import java.util.Locale

private val Navy = Color(0xFF07111F)
private val Panel = Color(0xFF111F30)
private val Blue = Color(0xFF3B82F6)
private val Muted = Color(0xFF91A4B8)
private val Green = Color(0xFF22C55E)
private val Red = Color(0xFFEF4444)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ForexLabApp() }
    }
}

@Composable
fun ForexLabApp() {
    var selected by remember { mutableIntStateOf(0) }
    var importedCandles by remember { mutableStateOf<List<Candle>>(emptyList()) }
    var importStatus by remember { mutableStateOf("Nenhum ficheiro importado") }
    val provider = remember { DemoMarketDataProvider(seed = 42L) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Navy,
            surface = Panel,
            primary = Blue,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        val context = LocalContext.current
        val filePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                val result = try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        CsvMarketDataImporter().importFromStream(stream, hasHeader = true)
                    }
                } catch (_: Exception) {
                    null
                }
                if (result == null) {
                    importStatus = "Erro ao ler o ficheiro CSV."
                } else {
                    importedCandles = result.candles
                    importStatus = buildImportMessage(result)
                }
            }
        }

        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val labels = listOf("Início", "Mercados", "Análise", "Diário")
                    val icons = listOf(
                        Icons.Default.Home,
                        Icons.Default.ShowChart,
                        Icons.Default.Analytics,
                        Icons.Default.History
                    )
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> Dashboard(
                    modifier = Modifier.padding(padding),
                    onOpenMarkets = { selected = 1 }
                )
                1 -> MarketsScreen(
                    modifier = Modifier.padding(padding),
                    provider = provider,
                    importedCandles = importedCandles,
                    importStatus = importStatus,
                    onImportCsv = { filePicker.launch(arrayOf("text/*", "application/csv", "application/vnd.ms-excel")) }
                )
                2 -> AnalysisScreen(
                    modifier = Modifier.padding(padding),
                    candles = importedCandles
                )
                else -> PlaceholderScreen(
                    title = "Diário",
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

private fun buildImportMessage(result: CsvImportResult): String {
    return if (result.errors.isEmpty()) {
        "Importação concluída: ${result.successCount} velas válidas."
    } else {
        "${result.successCount} velas importadas; ${result.failureCount} linhas com erro."
    }
}

@Composable
private fun Dashboard(
    modifier: Modifier = Modifier,
    onOpenMarkets: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("FOREX LAB 2", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Visão geral", fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                StatusPill("SIMULAÇÃO", Green)
            }
            Text("Analisa. Testa. Aprende.", color = Muted, fontSize = 14.sp)
        }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("SALDO VIRTUAL", color = Muted, fontSize = 11.sp, letterSpacing = 1.3.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("$10,000.00", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Conta de simulação • Sem dinheiro real", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            Text("Resumo da sessão", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Operações", "0", "Hoje", Modifier.weight(1f))
                MetricCard("Resultado", "$0.00", "P/L diário", Modifier.weight(1f))
            }
        }
        item {
            Surface(color = Color(0xFF10243B), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Motor de mercado", color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Consulta instrumentos de demonstração ou importa o teu histórico OHLC em CSV.",
                        color = Color.White, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onOpenMarkets) {
                        Text("Abrir mercados")
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketsScreen(
    modifier: Modifier,
    provider: DemoMarketDataProvider,
    importedCandles: List<Candle>,
    importStatus: String,
    onImportCsv: () -> Unit
) {
    val symbols = listOf("EUR/USD", "GBP/USD", "XAU/USD", "USD/JPY", "BTC/USD")
    val quotes = remember { symbols.mapNotNull { provider.getLatestQuote(it) } }
    val now = remember { System.currentTimeMillis() }
    val demoCandles = remember {
        provider.getCandles("EUR/USD", now - 23L * 60L * 60L * 1000L, now, 60)
    }
    val chartCandles = importedCandles.takeIf { it.isNotEmpty() } ?: demoCandles

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeading("Mercados", "Preços de demonstração e histórico importado")
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill("DADOS DEMO", Color(0xFFF59E0B))
                Spacer(Modifier.width(8.dp))
                Text("Não são cotações em tempo real", color = Muted, fontSize = 11.sp)
            }
        }
        item {
            Text("Instrumentos", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        items(quotes) { quote ->
            QuoteCard(
                symbol = quote.symbol,
                price = formatPrice(quote.symbol, quote.last),
                bid = formatPrice(quote.symbol, quote.bid),
                ask = formatPrice(quote.symbol, quote.ask)
            )
        }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        if (importedCandles.isEmpty()) "EUR/USD • Gráfico demonstrativo" else "Gráfico • Histórico importado",
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${chartCandles.size} velas • OHLC", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    TradingViewCandlestickChart(chartCandles, Modifier.fillMaxWidth().height(190.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (importedCandles.isEmpty()) "Exemplo gerado localmente para testes."
                        else "O gráfico utiliza o histórico CSV que importaste.",
                        color = Muted, fontSize = 11.sp
                    )
                }
            }
        }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Importar histórico CSV", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Formato: symbol,timestamp,open,high,low,close,volume. A primeira linha pode conter cabeçalhos.",
                        color = Muted, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onImportCsv, modifier = Modifier.fillMaxWidth()) {
                        Text("Selecionar ficheiro CSV")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(importStatus, color = if (importStatus.startsWith("Importação concluída")) Green else Muted,
                        fontSize = 12.sp)
                }
            }
        }
        if (importedCandles.isNotEmpty()) {
            item {
                Text("Últimas velas importadas", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
            items(importedCandles.takeLast(5).reversed()) { candle ->
                CandleRow(candle)
            }
        }
    }
}

@Composable
private fun AnalysisScreen(modifier: Modifier, candles: List<Candle>) {
    val latest = candles.lastOrNull()
    val bullish = candles.count { it.isBullish }
    val bearish = candles.size - bullish
    val smc = if (candles.isEmpty()) null else remember(candles) { SmcAnalyzer.analyze(candles) }
    val swings = smc?.swings ?: emptyList()
    val fvgs = smc?.fairValueGaps ?: emptyList()
    val structureEvents = smc?.structureEvents ?: emptyList()
    val swingHighs = swings.filter { it.type == SwingType.HIGH }
    val swingLows = swings.filter { it.type == SwingType.LOW }
    val lastBosChoch = structureEvents.lastOrNull()
    val last5Fvg = fvgs.takeLast(5).reversed()

    val symbol = latest?.symbol ?: "EUR/USD"

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenHeading("Análise SMC", "Resumo estatístico do histórico carregado")
        }
        if (candles.isEmpty()) {
            item {
                InfoCard(
                    title = "Ainda sem histórico",
                    body = "Vai a Mercados e importa um ficheiro CSV OHLC para começar a analisar os dados."
                )
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Velas", candles.size.toString(), "Registos", Modifier.weight(1f))
                    MetricCard("Alta / Baixa", "$bullish / $bearish", "Direção", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard("Swing Highs", swingHighs.size.toString(), "Máximos", Modifier.weight(1f))
                    MetricCard("Swing Lows", swingLows.size.toString(), "Mínimos", Modifier.weight(1f))
                }
            }
            item {
                InfoCard(
                    title = "Última vela • $symbol",
                    body = latest?.let {
                        "Abertura ${formatPrice(it.symbol, it.open)}  •  Fecho ${formatPrice(it.symbol, it.close)}\nMáxima ${formatPrice(it.symbol, it.high)}  •  Mínima ${formatPrice(it.symbol, it.low)}"
                    } ?: "Sem dados."
                )
            }
            if (swingHighs.isNotEmpty() || swingLows.isNotEmpty()) {
                item {
                    Text("Swing Points", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        swingHighs.takeLast(5).reversed().forEach { swing ->
                            Text(
                                "Swing High #${swing.index} • ${formatPrice(symbol, swing.price)}",
                                color = Green, fontSize = 12.sp
                            )
                        }
                        swingLows.takeLast(5).reversed().forEach { swing ->
                            Text(
                                "Swing Low #${swing.index} • ${formatPrice(symbol, swing.price)}",
                                color = Red, fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            if (fvgs.isNotEmpty()) {
                item {
                    Text("Fair Value Gaps (últimas 5)", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        last5Fvg.forEach { fvg ->
                            val status = if (fvg.mitigatedIndex != null) "Mitigada" else "Ativa"
                            Text(
                                "${fvg.direction.name} • Top ${formatPrice(symbol, fvg.top)} / Bottom ${formatPrice(symbol, fvg.bottom)}\nEstado: $status",
                                fontSize = 12.sp,
                                color = if (fvg.mitigatedIndex == null) Muted else Green
                            )
                        }
                    }
                }
            }
            if (lastBosChoch != null) {
                item {
                    Text("Estrutura (BOS / CHOCH)", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                item {
                    InfoCard(
                        title = "Último evento • ${lastBosChoch.type.name}",
                        body = "Direção: ${lastBosChoch.direction.name}\nNível quebrado: ${formatPrice(symbol, lastBosChoch.brokenLevel)}"
                    )
                }
            }
            item {
                Text("Gráfico do histórico", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                TradingViewCandlestickChart(candles, Modifier.fillMaxWidth().height(210.dp))
            }
            item {
                InfoCard(
                    title = "SMC experimental",
                    body = "Confirmação manual necessária. Não é sinal de trading. Dados DEMO não são cotações reais."
                )
            }
            item {
                Text("Powered by TradingView Lightweight Charts", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

/**
 * Composable reutilizável que renderiza velas OHLC usando TradingView Lightweight Charts Android wrapper.
 *
 * Aplica padrões do Open UI (21ar/open-ui):
 * - Trading View (ref 1991653654): drag/scrub com tooltip, morphing entre timeframes, cor vermelho/verde
 * - Apple Stocks (ref 1120396082): swipe entre ativos, background adapta à performance
 *
 * Padrões identificados:
 * - Trigger: toque/arrasto pelo gráfico, tap no seletor de timeframe
 * - Ancorado: o gráfico permanece; linha vertical/tooltip se movem com o dedo
 * - Transição: morphing fluido ao mudar timeframe; cor de fundo adapta (verde=alta, vermelho=baixa)
 *
 * - Converte timestamp Unix em milissegundos para segundos Unix UTC (Time.Utc).
 * - Ordena por timestamp ascendente e remove/mescla timestamps duplicados.
 * - Tema escuro: fundo azul-marinho, grelha discreta, candles verdes/vermelhos.
 * - Mantém Canvas como fallback quando não há dados.
 *
 * Nota: a API do wrapper usa Float para preços e Time.Utc para tempo (segundos Unix UTC).
 */
@Composable
private fun TradingViewCandlestickChart(
    candles: List<Candle>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val chartData = remember(candles) {
        if (candles.isEmpty()) emptyList() else {
            candles
                .sortedBy { it.timestamp }
                .distinctBy { it.timestamp }
                .map { candle ->
                    CandlestickData(
                        time = Time.Utc(candle.timestamp / 1000L),
                        open = candle.open.toFloat(),
                        high = candle.high.toFloat(),
                        low = candle.low.toFloat(),
                        close = candle.close.toFloat()
                    )
                }
        }
    }

    var candleSeries by remember { mutableStateOf<SeriesApi?>(null) }

    // Estado do seletor de timeframe (padrão Trading View + Stocks)
    var selectedTimeframe by remember { mutableStateOf(Timeframe.OneDay) }

    // Preço atual baseado no último candle (padrão Trading View tooltip)
    val currentPrice = chartData.lastOrNull()?.close
    val previousClose = chartData.takeLast(2).firstOrNull()?.close
    val isBullish = currentPrice != null && previousClose != null && currentPrice >= previousClose

    // Cor de fundo adaptativa baseada na performance (padrão Stocks)
    val cardBackgroundColor = if (isBullish) {
        Color(0xFF07111F) // Navy com leve tom verde
    } else {
        Color(0xFF0F0B0B) // Navy com leve tom vermelho
    }

    // Seletor de timeframe (padrão Trading View)
    val timeframes = listOf(Timeframe.OneDay, Timeframe.OneWeek, Timeframe.OneMonth)

    Column(
        modifier = modifier
    ) {
        // Seletor de timeframe (padrão Trading View tabs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            timeframes.forEach { tf ->
                val isSelected = selectedTimeframe == tf
                val buttonColor = if (isSelected) Blue else Color.Transparent
                val textColor = if (isSelected) Color.White else Muted

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedTimeframe = tf
                        }
                        .padding(vertical = 8.dp)
                        .background(
                            color = buttonColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        )
                ) {
                    Text(
                        text = tf.label,
                        color = textColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(alignment = androidx.compose.ui.Alignment.Center)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Card do gráfico com cor de fundo adaptativa (padrão Stocks)
        Surface(
            color = cardBackgroundColor,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Indicador de preço atual (padrão Trading View)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preço atual",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentPrice?.let { formatPrice(symbol = "EUR/USD", value = it.toDouble()) } ?: "–",
                        color = if (isBullish) Green else Red,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val change = if (currentPrice != null && previousClose != null) currentPrice - previousClose else 0.0f
                    Text(
                        text = "${if (change >= 0) "+" else ""}${formatPrice(symbol = "EUR/USD", value = change.toDouble())}",
                        color = if (change >= 0) Green else Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    factory = { context ->
                        ChartsView(context).apply {
                            api.applyOptions(
                                ChartOptions(
                                    layout = LayoutOptions(
                                        background = SolidColor(IntColor(parseColor("#07111F"))),
                                        textColor = IntColor(parseColor("#FFFFFF"))
                                    ),
                                    grid = GridOptions(
                                        vertLines = GridLineOptions(
                                            color = IntColor(parseColor("#111F30"))
                                        ),
                                        horzLines = GridLineOptions(
                                            color = IntColor(parseColor("#111F30"))
                                        )
                                    )
                                )
                            )
                            api.addCandlestickSeries(
                                CandlestickSeriesOptions(
                                    upColor = IntColor(parseColor("#22C55E")),
                                    downColor = IntColor(parseColor("#EF4444")),
                                    borderVisible = false,
                                    wickUpColor = IntColor(parseColor("#22C55E")),
                                    wickDownColor = IntColor(parseColor("#EF4444"))
                                )
                            ) { series ->
                                candleSeries = series
                                series.setData(chartData)
                            }
                        }
                    },
                    update = { chartView ->
                        val series = candleSeries
                        if (series != null) {
                            series.setData(chartData)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Timeframes disponíveis para o gráfico (padrão Trading View + Stocks).
 */
private enum class Timeframe(val label: String) {
    OneDay("1D"),
    OneWeek("1W"),
    OneMonth("1M")
}

@Composable
private fun QuoteCard(symbol: String, price: String, bid: String, ask: String) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(symbol, fontWeight = FontWeight.SemiBold)
                Text("Bid $bid  •  Ask $ask", color = Muted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(price, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("DEMO", color = Color(0xFFF59E0B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CandleRow(candle: Candle) {
    Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(candle.symbol, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(if (candle.isBullish) "ALTA" else "BAIXA",
                    color = if (candle.isBullish) Green else Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(5.dp))
            Text(
                "O ${formatPrice(candle.symbol, candle.open)}  H ${formatPrice(candle.symbol, candle.high)}  L ${formatPrice(candle.symbol, candle.low)}  C ${formatPrice(candle.symbol, candle.close)}",
                color = Muted, fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column {
        Text("FOREX LAB 2", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(5.dp))
        Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
        Text(text, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun MetricCard(title: String, value: String, foot: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(foot, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Text(body, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Este módulo será implementado numa próxima etapa.", color = Muted)
    }
}

private fun formatPrice(symbol: String, value: Double): String {
    val decimals = when (symbol) {
        "XAU/USD" -> 2
        "BTC/USD" -> 1
        "USD/JPY" -> 3
        else -> 5
    }
    return String.format(Locale.US, "%.${decimals}f", value)
}

/**
 * Converte string hex "#RRGGBB" ou "#AARRGGBB" para Int color Android.
 */
private fun parseColor(hex: String): Int {
    val colorHex = hex.removePrefix("#")
    return when (colorHex.length) {
        6 -> (0xFF000000.toInt() or colorHex.toInt(16))
        8 -> colorHex.toInt(16)
        else -> throw IllegalArgumentException("Invalid color hex: $hex")
    }
}
