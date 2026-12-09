@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val hideLevels = listOf("كاملة", "٢٥٪", "٥٠٪", "٧٥٪", "مخفية", "عشوائي")

@Composable
fun MemorizeHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var tick by remember { mutableStateOf(0) }
    val surahs = QuranData.surahs
    val filtered = surahs.filter { query.isBlank() || normalizeAr(it.name).contains(normalizeAr(query)) || it.num.toString() == query.trim() }
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Gold, modifier = Modifier.clickable { onBack() }.padding(6.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("الحفظ", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Gold)
                Text("احفظ القرآن آية آية بإخفاء تدريجي", fontFamily = CairoFamily, fontSize = 11.sp, color = TextSoft)
            }
        }
        Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(arNum(UserStore.memorizedCount()), fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Gold)
                    Text("آية محفوظة", fontFamily = CairoFamily, fontSize = 11.sp, color = TextSoft)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(arNum(UserStore.surahsInMemorization()), fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Teal)
                    Text("سورة قيد الحفظ", fontFamily = CairoFamily, fontSize = 11.sp, color = TextSoft)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث عن سورة…", color = TextSoft, fontFamily = CairoFamily, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextSoft) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = TextSoft.copy(alpha = 0.4f), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filtered) { s ->
                val done = UserStore.memorizedInSurah(s.num)
                Surface(color = if (done > 0) NavyCard.copy(alpha = 1f) else NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(s.num) }) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).background(Gold.copy(alpha = 0.12f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Text(arNum(s.num), fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, color = Gold, fontSize = 14.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${arNum(s.ayahs.size)} آية · ${if (s.meccan) "مكية" else "مدنية"}", color = TextSoft, fontFamily = CairoFamily, fontSize = 11.sp)
                        }
                        if (done > 0) {
                            Surface(color = Teal.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                                Text("${arNum(done)}/${arNum(s.ayahs.size)}", color = Teal, fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemorizeSessionScreen(surahNum: Int, onBack: () -> Unit) {
    val s = QuranData.surahByNum[surahNum]
    if (s == null) {
        LoadingScreen("جاري التحميل…")
        return
    }
    val context = LocalContext.current
    var idx by remember { mutableStateOf(UserStore.sessionPos(surahNum).coerceIn(0, s.ayahs.size - 1)) }
    var level by remember { mutableStateOf(UserStore.memorizeLevel.coerceIn(0, 4)) }
    var peek by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }
    DisposableEffect(Unit) {
        SudraPlayer.onStateChange = { tick++ }
        onDispose { SudraPlayer.onStateChange = null }
    }
    val ay = s.ayahs[idx]
    val words = ay.text.split(" ")
    val hiddenCount = when (level) {
        0 -> 0
        1 -> (words.size * 0.25f).toInt().coerceAtLeast(1)
        2 -> words.size / 2
        3 -> (words.size * 0.75f).toInt().coerceAtLeast(words.size - 1)
        5 -> (words.size * 0.6f).toInt().coerceAtLeast(1)
        else -> words.size
    }
    val hiddenIdx = remember(idx, level) {
        if (level == 5) (0 until words.size).shuffled().take(((words.size * 0.6f).toInt()).coerceAtLeast(1)).toSet()
        else ((words.size - hiddenCount) until words.size).toSet()
    }
    val mem = UserStore.isMemorized(surahNum, ay.nInSurah)
    val doneInSurah = UserStore.memorizedInSurah(surahNum)
    val playing = SudraPlayer.playing() && tick >= 0

    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Gold, modifier = Modifier.clickable { onBack() }.padding(6.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("سورة ${s.name}", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Gold)
                Text("الآية ${arNum(ay.nInSurah)} من ${arNum(s.ayahs.size)} · محفوظ ${arNum(doneInSurah)}", fontFamily = CairoFamily, fontSize = 11.sp, color = TextSoft)
            }
            Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                Text("${arNum(doneInSurah * 100 / s.ayahs.size)}٪", color = Gold, fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
        LinearProgressIndicator(
            progress = { doneInSurah.toFloat() / s.ayahs.size },
            color = Teal, trackColor = NavyCard, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
        )
        Spacer(Modifier.height(16.dp))

        Surface(
            color = if (peek) NavyCard else NavyCard.copy(alpha = 0.9f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable { peek = !peek }
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(
                    text = buildHiddenText(words, if (peek) emptySet() else hiddenIdx),
                    color = Color(0xFFF3EFE6),
                    fontFamily = QuranFamily,
                    fontSize = UserStore.fontSp.sp,
                    lineHeight = (UserStore.fontSp * 2).sp,
                    textAlign = TextAlign.Right
                )
                Spacer(Modifier.height(8.dp))
                Text(if (peek) "اضغط لإخفاء النص" else if (hiddenCount == 0) "اضغط على البطاقة لبدء الإخفاء" else "اضغط لكشف النص كاملًا", color = TextSoft, fontFamily = CairoFamily, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            hideLevels.forEachIndexed { i, label ->
                val on = level == i
                Surface(
                    color = if (on) Gold else NavyCard,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).clickable { level = i; UserStore.memorizeLevel = i; peek = false }
                ) {
                    Text(label, color = if (on) Color.Black else Gold, fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { if (idx > 0) { idx--; UserStore.sessionPos = surahNum * 10000 + idx; peek = false } },
                enabled = idx > 0,
                colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = Color.White, disabledContainerColor = NavyCard.copy(alpha = 0.4f), disabledContentColor = TextSoft),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) { Text("الآية السابقة", fontFamily = CairoFamily, fontSize = 13.sp) }
            Button(
                onClick = { if (idx < s.ayahs.size - 1) { idx++; UserStore.sessionPos = surahNum * 10000 + idx; peek = false } },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) { Text("الآية التالية", fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold),
                modifier = Modifier.weight(1f).clickable {
                    val local = SudraAudioStore.ayahFile(context, "Alafasy_128kbps", surahNum, ay.nInSurah)
                    val url = if (local.exists() && local.length() > 0) local.absolutePath
                        else "https://everyayah.com/data/Alafasy_128kbps/" + String.format("%03d%03d", surahNum, ay.nInSurah) + ".mp3"
                    if (playing) SudraPlayer.stop() else SudraPlayer.play(url)
                    tick++
                }
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp), tint = Gold)
                    Spacer(Modifier.width(6.dp))
                    Text(if (playing) "إيقاف" else "استمع للآية", fontFamily = CairoFamily, fontWeight = FontWeight.Bold, color = Gold, fontSize = 13.sp)
                }
            }
            Surface(
                color = if (mem) Teal else Color.Transparent,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (mem) Teal else Gold),
                modifier = Modifier.weight(1f).clickable { UserStore.setMemorized(surahNum, ay.nInSurah, !mem); tick++ }
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (mem) Icons.Filled.CheckCircle else Icons.Filled.Check, null, modifier = Modifier.size(18.dp), tint = if (mem) Color.White else Gold)
                    Spacer(Modifier.width(6.dp))
                    Text(if (mem) "محفوظة" else "تم الحفظ", fontFamily = CairoFamily, fontWeight = FontWeight.Bold, color = if (mem) Color.White else Gold, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("كيف تحفظ؟", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, color = Gold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("اختر نسبة الإخفاء ثم اقرأ الآية ظاهرة ثلاث مرات، ثم اضغط على البطاقة لكشفها واختبر نفسك. كرر حتى تحفظها واضغط «تم الحفظ»، ثم انتقل للآية التالية. عند المراجعة استخدم نسبة إخفاء أعلى. وضع «عشوائي» بيخفي كلمات متفرقة عشوائيًا كاختبار أقوى للحفظ.", fontFamily = CairoFamily, color = TextSoft, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

private fun buildHiddenText(words: List<String>, hiddenIdx: Set<Int>): String {
    val sb = StringBuilder()
    words.forEachIndexed { i, w ->
        if (i > 0) sb.append(' ')
        sb.append(if (i in hiddenIdx) "ـــ" else w)
    }
    return sb.toString()
}
