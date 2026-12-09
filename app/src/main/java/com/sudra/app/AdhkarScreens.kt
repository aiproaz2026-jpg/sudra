package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun AdhkarHomeScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var stats by remember { mutableStateOf<Map<String, Pair<Int, Int>>>(emptyMap()) }
    LaunchedEffect(Unit) {
        val m = HashMap<String, Pair<Int, Int>>()
        for (s in AdhkarData.sections) {
            val list = AdhkarData.loadSection(context, s.key)
            m[s.key] = Pair(list.count { AdhkarData.doneCount(context, s.key, it.id) >= it.count }, list.size)
        }
        stats = m
    }
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextSoft)
            }
            Text("الأذكار", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Gold)
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(AdhkarData.sections) { s ->
                val st = stats[s.key]
                Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(s.key) }) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).background(Gold.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Spa, contentDescription = s.title, tint = Gold, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.title, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(s.sub, color = TextSoft, fontFamily = CairoFamily, fontSize = 11.sp)
                            }
                            Text(st?.let { "${it.first}/${it.second}" } ?: "", color = Gold, fontFamily = CairoFamily, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdhkarListScreen(key: String, onBack: () -> Unit) {
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<Dhikr>>(emptyList()) }
    var version by remember { mutableStateOf(0) }
    LaunchedEffect(key) {
        items = AdhkarData.loadSection(context, key)
    }
    val doneNow = items.count { AdhkarData.doneCount(context, key, it.id) >= it.count }
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextSoft)
            }
            Column(Modifier.weight(1f)) {
                Text(AdhkarData.sections.firstOrNull { it.key == key }?.title ?: "الأذكار", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Gold)
                Text("$doneNow / ${items.size} أُتمّت", color = TextSoft, fontFamily = CairoFamily, fontSize = 12.sp)
            }
            IconButton(onClick = {
                AdhkarData.resetSection(context, key)
                version++
            }) {
                Icon(Icons.Filled.Refresh, contentDescription = "إعادة", tint = TextSoft)
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().height(6.dp).background(NavyCard, RoundedCornerShape(3.dp)))
            if (items.isNotEmpty() && doneNow > 0) {
                Box(Modifier.fillMaxWidth(doneNow.toFloat() / items.size).height(6.dp).background(Gold, RoundedCornerShape(3.dp)))
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { d ->
                val got = AdhkarData.doneCount(context, key, d.id)
                val isDone = got >= d.count
                Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(d.text, color = if (isDone) Color.White else Color.White, fontFamily = CairoFamily, fontSize = 17.sp, lineHeight = 30.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (d.count == 1) "مرة واحدة" else "تُقال ${d.count} مرات", color = TextSoft, fontFamily = CairoFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            if (isDone) {
                                Text("تم ✓", color = Gold, fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            } else {
                                Surface(color = Gold.copy(alpha = 0.14f), shape = CircleShape, modifier = Modifier.clickable {
                                    AdhkarData.increment(context, key, d.id, d.count)
                                    version++
                                }) {
                                    Text(
                                        "$got / ${d.count}",
                                        color = Gold, fontFamily = CairoFamily, fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
