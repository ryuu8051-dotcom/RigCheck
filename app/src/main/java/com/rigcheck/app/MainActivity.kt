package com.rigcheck.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF10131B)
private val Panel = Color(0xFF1B2130)
private val Lime = Color(0xFFB8F36B)
private val Muted = Color(0xFF9BA5B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { RigCheckApp() } }
}

@Composable fun RigCheckApp() {
    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("Overview", "FPS Check", "Device")
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, background = Ink, surface = Panel)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                val icons = listOf(Icons.Default.Dashboard, Icons.Default.Speed, Icons.Default.PhoneAndroid)
                titles.forEachIndexed { i, title ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icons[i], null) }, label = { Text(title) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Lime, selectedTextColor = Lime, indicatorColor = Ink, unselectedTextColor = Muted))
                }
            }
        }) { padding -> when (tab) { 0 -> Overview(Modifier.padding(padding)); 1 -> FpsCheck(Modifier.padding(padding)); else -> DeviceInfo(Modifier.padding(padding)) } }
    }
}
@Composable fun Header(subtitle: String) {
    Column(Modifier.padding(bottom = 22.dp)) {
        Text("RIGCHECK", color = Lime, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text(subtitle, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
    }
}
@Composable fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(18.dp), content = content)
}
@Composable fun Overview(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Header("Know your rig.") }
        item { PanelCard {
            Text("YOUR DEVICE", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp)); Text(Build.MODEL ?: "Android device", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}", color = Muted)
        } }
        item { PanelCard { Text("WHAT RIGCHECK DOES", color = Lime, fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text("Check your device, estimate gaming performance, and understand what your hardware can handle.", color = Color.White, lineHeight = 23.sp) } }
        item { Text("Quick tip", color = Lime, fontWeight = FontWeight.Bold) }
        item { Text("Close background apps and keep your phone cool before gaming for more stable performance.", color = Muted) }
    }
}
@Composable fun FpsCheck(modifier: Modifier = Modifier) {
    var ram by remember { mutableStateOf("8") }; var cores by remember { mutableStateOf("8") }
    var game by remember { mutableStateOf("Medium") }; var result by remember { mutableStateOf(false) }
    val score = (((ram.toIntOrNull() ?: 0) * 7) + ((cores.toIntOrNull() ?: 0) * 4)).coerceIn(0,100)
    val estimate = when { score >= 90 -> "45–60 FPS"; score >= 60 -> "30–45 FPS"; score >= 35 -> "20–30 FPS"; else -> "Below 20 FPS" }
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Header("FPS estimator")
        Text("A rough hardware-based estimate — actual FPS depends on the game, graphics settings and thermal limits.", color = Muted, lineHeight = 21.sp)
        Spacer(Modifier.height(20.dp))
        PanelCard {
            NumberField("RAM (GB)", ram) { ram = it; result = false }; Spacer(Modifier.height(12.dp))
            NumberField("CPU core count", cores) { cores = it; result = false }; Spacer(Modifier.height(16.dp))
            Text("Graphics preset", color = Color.White, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Low","Medium","High").forEach { p -> FilterChip(selected = game == p, onClick = { game = p; result = false }, label = { Text(p) }) } }
            Spacer(Modifier.height(18.dp))
            Button(onClick = { result = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) { Text("Estimate FPS", fontWeight = FontWeight.Bold) }
        }
        if (result) { Spacer(Modifier.height(18.dp)); PanelCard {
            Text("ESTIMATED PERFORMANCE", color = Lime, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(estimate, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("$game preset • illustrative estimate, not a live benchmark", color = Muted)
        } }
    }
}
@Composable fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = { onValue(it.filter(Char::isDigit).take(2)) }, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
}
@Composable fun DeviceInfo(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("Device details") }
        item { InfoCard("Manufacturer", Build.MANUFACTURER) }; item { InfoCard("Model", Build.MODEL) }
        item { InfoCard("Device", Build.DEVICE) }; item { InfoCard("Android version", Build.VERSION.RELEASE ?: "Unknown") }
        item { InfoCard("SDK level", Build.VERSION.SDK_INT.toString()) }; item { InfoCard("Supported ABI", Build.SUPPORTED_ABIS.joinToString()) }
        item { InfoCard("Hardware", Build.HARDWARE ?: "Unknown") }
    }
}
@Composable fun InfoCard(label: String, value: String) {
    PanelCard { Text(label.uppercase(), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp); Spacer(Modifier.height(5.dp)); Text(value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp) }
}