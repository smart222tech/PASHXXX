package com.smart222tech.pasha18tv

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder

private data class AdultSource(val name: String, val url: String, val category: String)

class AdultSourcesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFF6B45), background = Color(0xFF080B12), surface = Color(0xFF151C29))) {
                AdultSourcesScreen(
                    openSource = { url -> startActivity(Intent(this, TvBrowserActivity::class.java).putExtra(TvBrowserActivity.EXTRA_START_URL, url)) },
                    globalSearch = { query ->
                        val domains = adultSources.joinToString(" OR ") { "site:" + Uri.parse(it.url).host }
                        val fullQuery = "($domains) " + query.trim()
                        val searchUrl = "https://duckduckgo.com/?q=" + URLEncoder.encode(fullQuery, "UTF-8")
                        startActivity(Intent(this, TvBrowserActivity::class.java).putExtra(TvBrowserActivity.EXTRA_START_URL, searchUrl))
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}

private val adultSources = listOf(
    AdultSource("Pornhub", "https://www.pornhub.com/", "Видео"),
    AdultSource("XVideos", "https://www.xvideos.com/", "Видео"),
    AdultSource("xHamster", "https://www.xhamster.com/", "Видео"),
    AdultSource("XNXX", "https://www.xnxx.com/", "Видео"),
    AdultSource("RedTube", "https://www.redtube.com/", "Видео"),
    AdultSource("YouPorn", "https://www.youporn.com/", "Видео"),
    AdultSource("Tube8", "https://www.tube8.com/", "Видео"),
    AdultSource("SpankBang", "https://www.spankbang.com/", "Видео"),
    AdultSource("Eporner", "https://www.eporner.com/", "Видео"),
    AdultSource("TnaFlix", "https://www.tnaflix.com/", "Видео"),
    AdultSource("Porn.com", "https://www.porn.com/", "Видео"),
    AdultSource("PornTrex", "https://www.porntrex.com/", "Видео"),
    AdultSource("Motherless", "https://www.motherless.com/", "Видео"),
    AdultSource("OnlyFans", "https://www.onlyfans.com/", "Авторы"),
    AdultSource("Fansly", "https://fansly.com/", "Авторы"),
    AdultSource("ManyVids", "https://www.manyvids.com/", "Авторы"),
    AdultSource("Chaturbate", "https://chaturbate.com/", "Live"),
    AdultSource("Stripchat", "https://stripchat.com/", "Live"),
    AdultSource("LiveJasmin", "https://www.livejasmin.com/", "Live"),
    AdultSource("BongaCams", "https://www.bongacams.com/", "Live"),
    AdultSource("CamSoda", "https://www.camsoda.com/", "Live")
)

@Composable
private fun AdultSourcesScreen(
    openSource: (String) -> Unit,
    globalSearch: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }
    val categories = listOf("Все", "Видео", "Авторы", "Live")
    val filtered = adultSources.filter {
        (selectedCategory == "Все" || it.category == selectedCategory) &&
            (query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) || it.category.contains(query.trim(), ignoreCase = true))
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF080B12)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                TextButton(onClick = onBack) { Text("‹ Назад", color = Color.White, fontSize = 17.sp) }
                Column {
                    Text("ИСТОЧНИКИ 18+", color = Color(0xFFFF6B45), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("PASHXXX", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.weight(1f))
                Text("${adultSources.size} сайтов", color = Color(0xFF98A4B7))
            }
            Spacer(Modifier.height(12.dp))
            Text("Глобальный поиск по всем 21 источникам", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 18.sp),
                    modifier = Modifier.weight(1f).background(Color(0xFF151C29), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF38465B), RoundedCornerShape(12.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("Введи запрос для поиска на всех сайтах…", color = Color(0xFF98A4B7), fontSize = 16.sp)
                        inner()
                    }
                )
                Button(onClick = { if (query.isNotBlank()) globalSearch(query) }, enabled = query.isNotBlank()) {
                    Text("ИСКАТЬ ВЕЗДЕ")
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(category) })
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Каталог сайтов · выбери источник, чтобы открыть его в TV-браузере", color = Color(0xFF98A4B7), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 190.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(filtered, key = { it.name }) { source ->
                    var focused by remember { mutableStateOf(false) }
                    Column(
                        Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.focusable()
                            .background(if (focused) Color(0xFFFF6B45) else Color(0xFF151C29), RoundedCornerShape(14.dp))
                            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF263246), RoundedCornerShape(14.dp))
                            .clickable { openSource(source.url) }.padding(16.dp)
                    ) {
                        Text(source.name, color = if (focused) Color.Black else Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(source.category, color = if (focused) Color(0xFF282828) else Color(0xFF98A4B7), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
