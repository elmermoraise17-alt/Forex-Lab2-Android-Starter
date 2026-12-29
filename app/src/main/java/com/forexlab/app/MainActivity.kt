package com.forexlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07111F)
private val Panel = Color(0xFF111F30)
private val Blue = Color(0xFF3B82F6)
private val Muted = Color(0xFF91A4B8)
private val Green = Color(0xFF22C55E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ForexLabApp() }
    }
}

@Composable
fun ForexLabApp() {
    var selected by remember { mutableIntStateOf(0) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Navy, surface = Panel, primary = Blue,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val items = listOf("Início", "Mercados", "Análise", "Diário")
                    val icons = listOf(Icons.Default.Home, Icons.Default.ShowChart,
                        Icons.Default.Analytics, Icons.Default.History)
                    items.forEachIndexed { index, label ->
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
                0 -> Dashboard(Modifier.padding(padding))
                else -> PlaceholderScreen(items = listOf("Mercados", "Análise", "Diário")[selected - 1],
                    modifier = Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun Dashboard(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("FOREX LAB", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Visão geral", fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                Surface(color = Color(0xFF123B31), shape = RoundedCornerShape(50)) {
                    Text("MODO DEMO", color = Green, fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        fontWeight = FontWeight.Bold)
                }
            }
            Text("Treina. Testa. Aprende.", color = Muted, fontSize = 14.sp)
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
            Text("Lista de observação", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            MarketRow("EUR/USD", "Euro / Dólar", "Aguardando dados")
            MarketRow("GBP/USD", "Libra / Dólar", "Aguardando dados")
            MarketRow("XAU/USD", "Ouro / Dólar", "Aguardando dados")
        }
        item {
            Surface(color = Color(0xFF10243B), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Próxima etapa", color = Color(0xFF93C5FD), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Ligar o motor de mercado e substituir os dados de demonstração por cotações verificadas.",
                        color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, foot: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(foot, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun MarketRow(symbol: String, name: String, status: String) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(symbol, fontWeight = FontWeight.SemiBold)
                Text(name, color = Muted, fontSize = 12.sp)
            }
            Text(status, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(items: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(items, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Este módulo será implementado na próxima etapa.",
            color = Muted)
    }
}
