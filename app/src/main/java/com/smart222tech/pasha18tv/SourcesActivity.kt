package com.smart222tech.pasha18tv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.smart222tech.pasha18tv.providers.GlobalSearchManager
import com.smart222tech.pasha18tv.providers.ProviderManager
import com.smart222tech.pasha18tv.providers.ProviderManifest
import com.smart222tech.pasha18tv.providers.ProviderSearchResult
import com.smart222tech.pasha18tv.providers.ProviderType
import com.smart222tech.pasha18tv.security.AdultPinStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll

private val SourcesBg = Color(0xFF080B12)
private val SourcesPanel = Color(0xFF151C29)
private val SourcesAccent = Color(0xFFFF6B45)
private val SourcesMuted = Color(0xFF98A4B7)

class SourcesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = SourcesAccent, background = SourcesBg, surface = SourcesPanel)) {
                SourcesManagerScreen(
                    openUrl = { url -> startActivity(Intent(this, TvBrowserActivity::class.java).putExtra(TvBrowserActivity.EXTRA_START_URL, url)) },
                    onBack = { finish() }
                )
            }
        }
    }
}

@Composable
private fun SourcesManagerScreen(openUrl: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val manager = remember { ProviderManager(context).apply { registerBuiltIns(ProviderManager.builtInProviders()) } }
    val searchManager = remember { GlobalSearchManager(manager) }
    val pinStore = remember { AdultPinStore(context) }
    val scope = rememberCoroutineScope()
    var unlocked by remember { mutableStateOf(!pinStore.isConfigured()) }
    var pinEntry by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var pinDialog by remember { mutableStateOf(false) }
    var manifestDialog by remember { mutableStateOf(false) }
    var manifestJson by remember { mutableStateOf("") }
    var healthChecking by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<ProviderSearchResult>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf("Все") }
    var providers by remember { mutableStateOf(manager.all()) }
    var status by remember { mutableStateOf<String?>(null) }
    val categories = listOf("Все", "Видео", "Авторы", "Live")
    fun category(provider: ProviderManifest): String = when {
        provider.id in setOf("site.onlyfans", "site.fansly", "site.manyvids") -> "Авторы"
        provider.id in setOf("site.chaturbate", "site.stripchat", "site.livejasmin", "site.bongacams", "site.camsoda") -> "Live"
        else -> "Видео"
    }
    val visible = providers.filter { (it.type == ProviderType.WEB_SITE || it.type == ProviderType.UNRESOLVED) && (selectedCategory == "Все" || category(it) == selectedCategory) }

    if (!unlocked) {
        Surface(Modifier.fillMaxSize(), color = SourcesBg) {
            Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PASHXXX · PIN", color = SourcesAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Взрослый раздел заблокирован", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = pinEntry, onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinEntry = it }, label = { Text("PIN-код") }, singleLine = true)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { if (pinStore.verify(pinEntry)) unlocked = true else status = "Неверный PIN-код"; pinEntry = "" }, enabled = pinEntry.length in 4..8) { Text("Разблокировать") }
                TextButton(onClick = onBack) { Text("Назад") }
                status?.let { Text(it, color = Color(0xFFFF9A82)) }
            }
        }
        return
    }

    Surface(Modifier.fillMaxSize(), color = SourcesBg) {
        Column(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹ Назад", color = Color.White) }
                Column {
                    Text("PASHXXX  ·  PROVIDER MANAGER", color = SourcesAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Источники и глобальный поиск", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Text("${providers.count { it.type == ProviderType.WEB_SITE && it.enabled }} активных сайтов", color = SourcesMuted)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    modifier = Modifier.weight(1f),
                    label = { Text("Поиск по всем включённым сайтам") }
                )
                Button(onClick = {
                    searching = true; status = null
                    scope.launch {
                        results = runCatching { searchManager.search(query) }.getOrElse {
                            status = "Ошибка поиска: ${it.message}"; emptyList()
                        }
                        searching = false
                    }
                }, enabled = query.isNotBlank() && !searching) { Text(if (searching) "Ищу…" else "Искать везде") }
            }
            Spacer(Modifier.height(8.dp))
            Text("Поиск формирует отдельные доменные запросы и открывает результаты в браузере. Он не извлекает закрытые API и не обходит ограничения сайтов.", color = SourcesMuted, fontSize = 12.sp)
            if (results.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Результаты поиска", color = Color.White, fontWeight = FontWeight.Bold)
                LazyVerticalGrid(columns = GridCells.Adaptive(210.dp), modifier = Modifier.heightIn(max = 170.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results, key = { it.id }) { result ->
                        SourceTile(result.providerName, result.description, onClick = { openUrl(result.url) })
                    }
                }
            }
            status?.let { Text(it, color = Color(0xFFFF9A82)) }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                categories.forEach { item ->
                    FilterChip(selected = selectedCategory == item, onClick = { selectedCategory = item }, label = { Text(item) })
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    healthChecking = true
                    scope.launch {
                        val checks = manager.enabled().filter { it.type == ProviderType.WEB_SITE }.map { provider ->
                            async { manager.checkHealth(provider) }
                        }.awaitAll()
                        val online = checks.count { it.available }
                        status = "Проверка завершена: $online из ${checks.size} сайтов ответили."
                        healthChecking = false
                    }
                }, enabled = !healthChecking) { Text(if (healthChecking) "Проверяю…" else "Проверить") }
                TextButton(onClick = { manifestDialog = true }) { Text("Добавить JSON") }
                TextButton(onClick = { pinDialog = true }) { Text(if (pinStore.isConfigured()) "Изменить PIN" else "Установить PIN") }
            }
            Text("Каталог сайтов · включение и отключение управляется отдельно для каждого источника", color = SourcesMuted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 190.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visible, key = { it.id }) { provider ->
                    SourceTile(
                        provider.name,
                        if (provider.type == ProviderType.UNRESOLVED) "Нужен точный URL" else category(provider) + " · " + provider.baseUrl.removePrefix("https://").removeSuffix("/"),
                        enabled = provider.enabled,
                        toggleEnabled = provider.type == ProviderType.WEB_SITE,
                        onToggle = { enabled -> manager.setEnabled(provider.id, enabled); providers = manager.all() },
                        onClick = { if (provider.type == ProviderType.UNRESOLVED) status = "Для ${provider.name} нужен подтверждённый адрес сайта." else if (provider.enabled) openUrl(provider.baseUrl) else status = "Сначала включи источник переключателем" }
                    )
                }
            }
        }
    }

    if (manifestDialog) {
        AlertDialog(
            onDismissRequest = { manifestDialog = false; manifestJson = "" },
            title = { Text("Добавить манифест источника") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Вставь JSON-манифест. Разрешены только HTTPS-адреса; приложение не запускает загружаемый код.")
                    OutlinedTextField(value = manifestJson, onValueChange = { manifestJson = it }, modifier = Modifier.fillMaxWidth(), minLines = 5, maxLines = 8, label = { Text("JSON manifest") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching { manager.importManifest(manifestJson) }
                        .onSuccess { providers = manager.all(); status = "Источник ${it.name} добавлен." }
                        .onFailure { status = "Манифест не принят: ${it.message}" }
                    manifestDialog = false; manifestJson = ""
                }, enabled = manifestJson.isNotBlank()) { Text("Добавить") }
            },
            dismissButton = { TextButton(onClick = { manifestDialog = false; manifestJson = "" }) { Text("Отмена") } }
        )
    }

    if (pinDialog) {
        AlertDialog(
            onDismissRequest = { pinDialog = false; newPin = "" },
            title = { Text("Защита взрослого раздела") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Задай PIN из 4–8 цифр. Он хранится в виде SHA-256-хеша с солью.")
                    OutlinedTextField(value = newPin, onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it }, label = { Text("Новый PIN") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching { pinStore.setPin(newPin) }
                        .onSuccess { status = "PIN установлен. При следующем открытии раздел будет запрашивать его." }
                        .onFailure { status = it.message }
                    pinDialog = false; newPin = ""
                }, enabled = newPin.length in 4..8) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { pinDialog = false; newPin = "" }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun SourceTile(title: String, subtitle: String, enabled: Boolean = true, toggleEnabled: Boolean = true, onToggle: (Boolean) -> Unit = {}, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.focusable()
            .background(if (focused) SourcesAccent else SourcesPanel, RoundedCornerShape(13.dp))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF263246), RoundedCornerShape(13.dp))
            .clickable(onClick = onClick).padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f), color = if (focused) Color.Black else Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Switch(checked = enabled, onCheckedChange = onToggle, enabled = toggleEnabled)
        }
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = if (focused) Color(0xFF282828) else SourcesMuted, fontSize = 11.sp, maxLines = 2)
    }
}
