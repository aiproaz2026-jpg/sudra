@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TafsirTab() {
    var surah by remember { mutableStateOf(if (UserStore.lastSurah in 1..114) UserStore.lastSurah else 1) }
    var tabIndex by remember { mutableStateOf(0) }
    var tafIdx by remember { mutableStateOf(0) }
    val tafsirContext = LocalContext.current
    LaunchedEffect(tafIdx) {
        if (tafIdx >= 2) TafsirsData.load(tafsirContext, TafsirsData.books[tafIdx - 2].second)
    }
    LaunchedEffect(tabIndex) {
        if (tabIndex == 3) {
            AsbabData.load(tafsirContext)
            MishkatData.load(tafsirContext)
            MutashabihatData.load(tafsirContext)
            TadabburData.load(tafsirContext)
        }
        if (tabIndex == 2) {
            GharibData.load(tafsirContext)
            IrabData.load(tafsirContext)
            IrabJadwalData.load(tafsirContext)
        }
    }
    var expanded by remember { mutableStateOf<Int?>(null) }
    var irabSrc by remember { mutableStateOf(0) }
    var picker by remember { mutableStateOf(false) }
    val s = QuranData.surahByNum[surah]
    if (s == null) { LoadingScreen("جاري التحميل…"); return }
    val first = s.ayahs.first()
    val jStart = QuranData.surahs.filter { it.ayahs.first().juz == first.juz }.minOf { it.ayahs.first().nInQuran }
    val jEnd = QuranData.surahs.filter { it.ayahs.first().juz == first.juz }.maxOf { it.ayahs.last().nInQuran }
    val frac = (first.nInQuran - jStart).toFloat() / (jEnd - jStart + 1).toFloat()
    val hizb = ((first.juz - 1) * 8) + (frac * 8).toInt() + 1
    val rub = ((hizb - 1) % 4) + 1
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Text("الكتب", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Gold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (surah > 1) surah -= 1 }) { Icon(Icons.Filled.ChevronRight, null, tint = Gold) }
            Box(Modifier.weight(1f).clickable { picker = true }, contentAlignment = Alignment.Center) {
                OrnamentPill("سورة ${s.name}", Color.White, Gold)
            }
            IconButton(onClick = { if (surah < 114) surah += 1 }) { Icon(Icons.Filled.ChevronLeft, null, tint = Gold) }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "آية ${arNum(first.nInSurah)}", "جزء ${arNum(first.juz)}", "حزب ${arNum(hizb)}",
                "ربع ${arNum(rub)}", "صفحة ${arNum(first.page)}", if (s.meccan) "مكية" else "مدنية"
            ).forEach { chip ->
                Surface(color = NavyCard, shape = RoundedCornerShape(50)) {
                    Text(chip, color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("تقاسير", "علوم", "لغويات", "تدبرات").forEachIndexed { i, label ->
                FilterChip(
                    selected = tabIndex == i,
                    onClick = { tabIndex = i },
                    label = { Text(label, fontFamily = uiFont(), fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold, selectedLabelColor = Color.Black,
                        containerColor = NavyCard, labelColor = TextSoft
                    )
                )
            }
        }
        when (tabIndex) {
            0 -> {
                Spacer(Modifier.height(10.dp))
                Row(Modifier.padding(horizontal = 14.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("الميسر", "الجلالين") + TafsirsData.books.map { it.first }).forEachIndexed { i, label ->
                        FilterChip(
                            selected = tafIdx == i,
                            onClick = { tafIdx = i },
                            label = { Text(label, fontFamily = uiFont(), fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Teal, selectedLabelColor = Color.Black,
                                containerColor = NavyCard, labelColor = TextSoft
                            )
                        )
                    }
                }
                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    items(s.ayahs.size) { idx ->
                        val ay = s.ayahs[idx]
                        val tafsir = when (tafIdx) {
                            0 -> QuranData.muyassar[surah - 1].getOrNull(idx) ?: ""
                            1 -> QuranData.jalalayn[surah - 1].getOrNull(idx) ?: ""
                            else -> TafsirsData.get(TafsirsData.books[tafIdx - 2].second, surah, idx)
                        }
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { expanded = if (expanded == idx) null else idx }
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    ay.text + " ﴿${arNum(ay.nInSurah)}﴾",
                                    color = Color(0xFFEAE2D0), fontFamily = ayahFont(), fontSize = 17.sp, lineHeight = 32.sp, textAlign = TextAlign.Right
                                )
                                if (expanded == idx) {
                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = Gold.copy(alpha = 0.3f), thickness = 1.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        if (tafsir.isBlank()) "لا يوجد تفسير محفوظ لهذه الآية بعد" else tafsir,
                                        color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
                    val sajdas = s.ayahs.count { it.sajda }
                    val juzs = s.ayahs.map { it.juz }.distinct()
                    listOf(
                        "عدد الآيات" to arNum(s.ayahs.size),
                        "النوع" to (if (s.meccan) "مكية" else "مدنية"),
                        "ترتيب النزول" to arNum(NuzulData.of(s.num)),
                        "الجزء" to juzs.joinToString("، ") { arNum(it) },
                        "أول صفحة" to arNum(s.ayahs.first().page),
                        "آيات السجدة" to arNum(sajdas)
                    ).forEach { (label, value) ->
                        Surface(color = NavyCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(value, color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Left)
                            }
                        }
                    }
                }
            }
            2 -> {
                val words = GharibData.ayahWords(surah, 0)
                if (words.isEmpty()) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.AutoStories, null, tint = Gold.copy(alpha = 0.5f), modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("جاري تحميل المعجم…", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        items(s.ayahs.size) { idx ->
                            val ay = s.ayahs[idx]
                            val ws = GharibData.ayahWords(surah, idx)
                            Surface(
                                color = NavyCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(
                                        ay.text + " ﴿${arNum(ay.nInSurah)}﴾",
                                        color = Color(0xFFEAE2D0), fontFamily = ayahFont(), fontSize = 17.sp, lineHeight = 32.sp, textAlign = TextAlign.Right
                                    )
                                    val ir = if (irabSrc == 0) IrabData.ayahIrab(surah, idx) else IrabJadwalData.ayahIrab(surah, idx)
                                    if (ir.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("الإعراب الميّسر", "الجداول (إعراب وبلاغة)").forEachIndexed { i, lbl ->
                                                Text(
                                                    lbl,
                                                    color = if (irabSrc == i) Color.Black else TextSoft,
                                                    fontFamily = uiFont(),
                                                    fontSize = 11.sp,
                                                    modifier = Modifier
                                                        .clickable { irabSrc = i }
                                                        .background(if (irabSrc == i) Teal else Navy, RoundedCornerShape(50))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            if (irabSrc == 0) "الإعراب الميّسر" else "الجداول في إعراب القرآن",
                                            color = Teal, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(ir, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                    }
                                    if (ws.isNotEmpty()) {
                                        Spacer(Modifier.height(10.dp))
                                        Text("غريب الآية", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Spacer(Modifier.height(4.dp))
                                        ws.forEach { w ->
                                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                                Text(
                                                    w.w,
                                                    color = Teal, fontFamily = ayahFont(), fontWeight = FontWeight.Bold, fontSize = 15.sp,
                                                    modifier = Modifier.padding(end = 8.dp)
                                                )
                                                Text(
                                                    w.t,
                                                    color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp,
                                                    modifier = Modifier.weight(1f)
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
            else -> {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    val muy = QuranData.muyassar[surah - 1]
                    items(s.ayahs.size) { idx ->
                        val ay = s.ayahs[idx]
                        val asbab = AsbabData.asbabFor(surah, ay.nInSurah)
                        val topic = MishkatData.topicOf(surah, ay.nInSurah)
                        val mutItems = MutashabihatData.itemsFor(surah, ay.nInSurah)
                        Surface(
                            color = NavyCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    ay.text + " ﴿${arNum(ay.nInSurah)}﴾",
                                    color = Color(0xFFEAE2D0), fontFamily = ayahFont(), fontSize = 17.sp, lineHeight = 32.sp, textAlign = TextAlign.Right
                                )
                                if (topic != null) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("موضوع الآية (مشكاة القرآن)", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(topic.title, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                }
                                if (asbab.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("سبب النزول", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    asbab.forEach { seg ->
                                        Text(seg, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                    }
                                }
                                if (mutItems.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("مواضع التشابه اللفظي", color = Teal, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    mutItems.forEach { m ->
                                        m.muts.forEach { g ->
                                            Text(g.joinToString(" · ") { MutashabihatData.label(it) }, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                        }
                                    }
                                }
                                val tadTxt = TadabburData.ayahTadabbur(surah, idx)
                                if (tadTxt.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("وقفات التدبر (ابن عاشور)", color = Teal, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(tadTxt, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                }
                                val muyTxt = muy.getOrNull(idx) ?: ""
                                if (muyTxt.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("معنى الآية (الميسر)", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(muyTxt, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 21.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false },
            containerColor = NavyCard,
            title = { Text("اختر السورة", fontFamily = ElMessiriFamily, color = Gold) },
            text = {
                LazyColumn(Modifier.height(420.dp)) {
                    items(QuranData.surahs.size) { i ->
                        val sur = QuranData.surahs[i]
                        Text(
                            "${arNum(sur.num)} · سورة ${sur.name}",
                            color = Color.White, fontFamily = uiFont(), fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth().clickable { surah = sur.num; picker = false }.padding(vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("إغلاق", color = TextSoft) } }
        )
    }
}
