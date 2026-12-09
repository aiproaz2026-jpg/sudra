package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AsbabHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(AsbabData.hasAny()) }
    LaunchedEffect(Unit) {
        AsbabData.load(context)
        ready = AsbabData.hasAny()
    }
    val surahs = if (ready) AsbabData.surahCounts() else emptyList()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "أسباب النزول",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "من كتاب «صحيح أسباب النزول دراسة حديثية» لإبرام العلي، متاح أوفلاين بالكامل",
            fontFamily = CairoFamily,
            fontSize = 12.sp,
            color = TextSoft,
            modifier = Modifier.padding(horizontal = 22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(surahs) { pair ->
                val surah = QuranData.surahByNum[pair.first]
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(pair.first) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = (surah?.name ?: "سورة ${pair.first}") + " · " + pair.second + " آية",
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = "‹", fontFamily = ElMessiriFamily, fontSize = 20.sp, color = Gold)
                    }
                }
            }
        }
    }
}

@Composable
fun AsbabListScreen(surahNum: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(AsbabData.hasAny()) }
    LaunchedEffect(Unit) {
        AsbabData.load(context)
        ready = AsbabData.hasAny()
    }
    val surah = QuranData.surahByNum[surahNum]
    val entries = if (ready) {
        QuranData.surahByNum[surahNum]?.ayahs
            ?.filter { AsbabData.asbabFor(surahNum, it.nInSurah).isNotEmpty() }
            ?.map { it.nInSurah to AsbabData.asbabFor(surahNum, it.nInSurah) }
            ?: emptyList()
    } else emptyList()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = (surah?.name ?: "سورة $surahNum") + " · أسباب النزول",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entries) { entry ->
                val ayahNum = entry.first
                val occasions = entry.second
                Surface(color = NavyCard, shape = RoundedCornerShape(14.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "﴿آية $ayahNum﴾",
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        occasions.forEachIndexed { i, text ->
                            if (occasions.size > 1) {
                                Text(
                                    text = "السبب ${i + 1}:",
                                    fontFamily = CairoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Teal
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            Text(
                                text = text,
                                fontFamily = CairoFamily,
                                fontSize = 14.sp,
                                color = Color.White,
                                lineHeight = 22.sp
                            )
                            if (i < occasions.size - 1) Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
