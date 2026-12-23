package com.nebula.telegram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebula.telegram.core.TdClientGateway
import com.nebula.telegram.core.UnavailableTdClientGateway
import com.nebula.telegram.plugins.PluginDescriptor
import com.nebula.telegram.plugins.PluginRegistry

private val NebulaBackground = Color(0xFF0C0D16)
private val NebulaSurface = Color(0xFF171927)
private val NebulaPurple = Color(0xFF9B8CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NebulaApp() }
    }
}

@Composable
private fun NebulaApp() {
    var accent by remember { mutableStateOf(NebulaPurple) }
    var glow by remember { mutableStateOf(true) }
    var animations by remember { mutableStateOf(true) }
    var blur by remember { mutableFloatStateOf(0.65f) }
    var showOnline by remember { mutableStateOf(true) }
    var readReceiptsHint by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Обзор") }
    val gateway: TdClientGateway = remember { UnavailableTdClientGateway() }
    val pluginRegistry = remember { PluginRegistry.builtIns() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent, secondary = Color(0xFF63D9C6),
            background = NebulaBackground, surface = NebulaSurface,
            onBackground = Color(0xFFF4F2FF), onSurface = Color(0xFFF4F2FF)
        )
    ) {
        Scaffold(
            containerColor = NebulaBackground,
            bottomBar = {
                NavigationBar(containerColor = NebulaSurface) {
                    listOf("Обзор", "Внешний вид", "Приватность", "Плагины").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    when (tab) {
                                        "Внешний вид" -> Icons.Rounded.Palette
                                        "Приватность" -> Icons.Rounded.Shield
                                        "Плагины" -> Icons.Rounded.Extension
                                        else -> Icons.Rounded.BubbleChart
                                    }, contentDescription = tab
                                )
                            },
                            label = { Text(tab, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(15.dp), color = accent.copy(alpha = .18f)) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = accent,
                                modifier = Modifier.padding(12.dp).size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("NEBULA", fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("TELEGRAM CLIENT • 0.1.0", color = Color.LightGray, fontSize = 10.sp)
                        }
                        Surface(color = Color(0xFF233B35), shape = RoundedCornerShape(50)) {
                            Text("DEV BUILD", color = Color(0xFF7DE0B5), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 10.sp)
                        }
                    }
                }
                item {
                    Surface(
                        color = NebulaSurface, shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(when (selectedTab) {
                                "Внешний вид" -> "Твой интерфейс"
                                "Приватность" -> "Центр приватности"
                                "Плагины" -> "Расширения"
                                else -> "Твой Telegram. Твои правила."
                            }, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text(when (selectedTab) {
                                "Внешний вид" -> "Меняй акцент, эффекты и поведение интерфейса."
                                "Приватность" -> "Локальные предпочтения интерфейса. Серверные настройки Telegram подключим через TDLib."
                                "Плагины" -> "Безопасная основа для будущих расширений."
                                else -> "Персонализация без границ — от цветов до поведения каждого элемента."
                            }, color = Color.LightGray, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Tag("Kotlin")
                                Tag("Compose")
                                Tag("TDLib-ready")
                            }
                        }
                    }
                }
                when (selectedTab) {
                    "Внешний вид" -> {
                        item { SectionTitle("Цветовая схема") }
                        item {
                            SettingCard {
                                Text("Акцентный цвет", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    listOf(Color(0xFF9B8CFF), Color(0xFF55D6BE), Color(0xFFFF7EAB), Color(0xFFFFB86B), Color(0xFF67B7FF), Color.White).forEach { color ->
                                        val animated by animateColorAsState(if (animations) color else color, label = "swatch")
                                        Surface(
                                            modifier = Modifier.size(34.dp).clickable { accent = animated },
                                            color = animated, shape = RoundedCornerShape(50),
                                            border = if (accent == color) androidx.compose.foundation.BorderStroke(3.dp, Color.White) else null
                                        ) {}
                                    }
                                }
                            }
                        }
                        item {
                            SettingCard {
                                SettingSwitch("Плавные анимации", "Переходы и микроэффекты", animations) { animations = it }
                                HorizontalDivider(color = Color.White.copy(.08f))
                                SettingSwitch("Неоновое свечение", "Подсветка активных элементов", glow) { glow = it }
                            }
                        }
                        item {
                            SettingCard {
                                Text("Интенсивность прозрачности", fontWeight = FontWeight.SemiBold)
                                Slider(value = blur, onValueChange = { blur = it }, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
                                Text("${(blur * 100).toInt()}%", color = Color.LightGray, fontSize = 12.sp)
                            }
                        }
                        item {
                            SettingCard {
                                Text("Предпросмотр элемента", fontWeight = FontWeight.SemiBold)
                                val alpha by animateFloatAsState(if (glow) .25f else .08f, label = "glow")
                                Surface(color = accent.copy(alpha = alpha), shape = RoundedCornerShape(16.dp)) {
                                    Text("  NEBULA • Сообщение  ", modifier = Modifier.padding(16.dp), color = Color.White)
                                }
                            }
                        }
                    }
                    "Приватность" -> {
                        item { SectionTitle("Предпочтения") }
                        item {
                            SettingCard {
                                SettingSwitch("Показывать статус онлайн", "Настройка интерфейса клиента; не меняет серверный статус", showOnline) { showOnline = it }
                                HorizontalDivider(color = Color.White.copy(.08f))
                                SettingSwitch("Подсказка о прочтении", "Показывать локальное предупреждение перед действием", readReceiptsHint) { readReceiptsHint = it }
                            }
                        }
                        item {
                            InfoCard("Важно", "Эти переключатели пока демонстрационные и не скрывают статус, не блокируют отправку отметок о прочтении и не меняют настройки аккаунта. Для этого нужна реальная интеграция с TDLib и поддерживаемыми Telegram API.")
                        }
                    }
                    "Плагины" -> {
                        item { SectionTitle("Встроенные модули") }
                        items(pluginRegistry.plugins.size) { index ->
                            val plugin = pluginRegistry.plugins[index]
                            SettingCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Extension, null, tint = accent, modifier = Modifier.size(25.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(plugin.name, fontWeight = FontWeight.SemiBold)
                                        Text(plugin.description, color = Color.LightGray, fontSize = 12.sp)
                                    }
                                    Text("CORE", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item { InfoCard("Песочница плагинов", "Сторонние APK-классы не загружаются. Следующий этап — разрешения, подпись манифеста, изоляция и проверка каждого расширения.") }
                    }
                    else -> {
                        item { SectionTitle("Состояние клиента") }
                        item {
                            SettingCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudOff, null, tint = Color(0xFFFFC078))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("TDLib не подключена", fontWeight = FontWeight.SemiBold)
                                        Text(gateway.status, color = Color.LightGray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        item { SectionTitle("Быстрые настройки") }
                        item {
                            SettingCard {
                                SettingSwitch("Анимации", "Системные переходы NEBULA", animations) { animations = it }
                                HorizontalDivider(color = Color.White.copy(.08f))
                                SettingSwitch("Неоновый режим", "Акцентная подсветка", glow) { glow = it }
                            }
                        }
                        item {
                            SettingCard {
                                Text("Следующие этапы", fontWeight = FontWeight.Bold)
                                Bullet("Подключение и авторизация через TDLib")
                                Bullet("Список чатов и экран переписки")
                                Bullet("Редактор тем с экспортом и импортом")
                                Bullet("Плагин API и система разрешений")
                            }
                        }
                    }
                }
                item {
                    Text("NEBULA — независимый экспериментальный клиент. Неофициальное приложение Telegram.",
                        color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}

@Composable private fun Tag(text: String) {
    Surface(color = Color.White.copy(.08f), shape = RoundedCornerShape(50)) {
        Text(text, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), fontSize = 10.sp, color = Color(0xFFD8D2FF))
    }
}
@Composable private fun SectionTitle(text: String) {
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
}
@Composable private fun SettingCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(color = NebulaSurface, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}
@Composable private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.LightGray, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
@Composable private fun InfoCard(title: String, body: String) {
    Surface(color = Color(0xFF29243A), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color(0xFFC5B8FF), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(body, color = Color(0xFFE0DCEE), fontSize = 12.sp)
        }
    }
}
@Composable private fun Bullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text("•", color = NebulaPurple, modifier = Modifier.padding(end = 8.dp))
        Text(text, color = Color.LightGray, fontSize = 13.sp)
    }
}
