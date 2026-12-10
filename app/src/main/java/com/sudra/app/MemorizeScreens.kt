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
fun MemorizeHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit, onQuiz: (Int) -> Unit = {}) {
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
                Text("احفظ القرآن آية آية بإخفاء تدريجي", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
            }
        }
        Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(arNum(UserStore.memorizedCount()), fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Gold)
                    Text("آية محفوظة", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(arNum(UserStore.surahsInMemorization()), fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Teal)
                    Text("سورة قيد الحفظ", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        MemPlanCard(onOpen = onOpen)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث عن سورة…", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp) },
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
                            Text("${arNum(s.ayahs.size)} آية · ${if (s.meccan) "مكية" else "مدنية"}", color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp)
                        }
                        if (done > 0) {
                            Surface(color = Teal.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                                Text("${arNum(done)}/${arNum(s.ayahs.size)}", color = Teal, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50), modifier = Modifier.clickable { onQuiz(s.num) }) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                                Icon(Icons.Filled.Quiz, null, tint = Gold, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("اختبار", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                Text("الآية ${arNum(ay.nInSurah)} من ${arNum(s.ayahs.size)} · محفوظ ${arNum(doneInSurah)}", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
            }
            Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                Text("${arNum(doneInSurah * 100 / s.ayahs.size)}٪", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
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
                    fontFamily = ayahFont(),
                    fontSize = UserStore.fontSp.sp,
                    lineHeight = (UserStore.fontSp * 2).sp,
                    textAlign = TextAlign.Right
                )
                Spacer(Modifier.height(8.dp))
                Text(if (peek) "اضغط لإخفاء النص" else if (hiddenCount == 0) "اضغط على البطاقة لبدء الإخفاء" else "اضغط لكشف النص كاملًا", color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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
                    Text(label, color = if (on) Color.Black else Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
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
            ) { Text("الآية السابقة", fontFamily = uiFont(), fontSize = 13.sp) }
            Button(
                onClick = { if (idx < s.ayahs.size - 1) { idx++; UserStore.sessionPos = surahNum * 10000 + idx; peek = false } },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) { Text("الآية التالية", fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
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
                    Text(if (playing) "إيقاف" else "استمع للآية", fontFamily = uiFont(), fontWeight = FontWeight.Bold, color = Gold, fontSize = 13.sp)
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
                    Text(if (mem) "محفوظة" else "تم الحفظ", fontFamily = uiFont(), fontWeight = FontWeight.Bold, color = if (mem) Color.White else Gold, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text("كيف تحفظ؟", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, color = Gold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("اختر نسبة الإخفاء ثم اقرأ الآية ظاهرة ثلاث مرات، ثم اضغط على البطاقة لكشفها واختبر نفسك. كرر حتى تحفظها واضغط «تم الحفظ»، ثم انتقل للآية التالية. عند المراجعة استخدم نسبة إخفاء أعلى. وضع «عشوائي» بيخفي كلمات متفرقة عشوائيًا كاختبار أقوى للحفظ.", fontFamily = uiFont(), color = TextSoft, fontSize = 11.sp, lineHeight = 16.sp)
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


@Composable
fun MemorizeQuizScreen(surahNum: Int, onBack: () -> Unit) {
    val s = QuranData.surahByNum[surahNum]
    if (s == null) {
        LoadingScreen("جاري التحميل…")
        return
    }
    data class Q(val ayahNo: Int, val prompt: String, val body: String, val opts: List<String>, val correct: Int)
    val questions = remember(surahNum) {
        val ayat = s.ayahs
        val pool = ayat.indices.toList()
        val picks = if (pool.size <= 8) pool else pool.shuffled().take(8).sorted()
        picks.map { i ->
            val ay = ayat[i]
            if (i % 2 == 0) {
                // أكمل الآية: الآية الحالية بآخر كلماتها مختفية
                val words = ay.text.split(" ")
                if (words.size < 3) return@map null
                val tail = ((words.size * 0.35f).toInt()).coerceIn(1, words.size - 1)
                val shown = words.take(words.size - tail).joinToString(" ") + " " + "ـــ ".repeat(tail)
                val correct = words.takeLast(tail).joinToString(" ")
                // مشتتات: نهايات آيات أخرى من نفس السورة
                val ends = ayat.mapNotNull { a ->
                    if (a.nInSurah == ay.nInSurah) null
                    else {
                        val w = a.text.split(" ")
                        val t = ((w.size * 0.35f).toInt()).coerceIn(1, w.size - 1)
                        if (w.size <= t) null else w.takeLast(t).joinToString(" ")
                    }
                }.filter { it != correct }.distinct()
                val distract = ends.shuffled().take(3)
                if (distract.size < 3) return@map null
                val opts = (distract + correct).shuffled()
                Q(ay.nInSurah, "أكمل الآية", shown, opts, opts.indexOf(correct))
            } else {
                // ما الآية التي تليها؟
                if (i + 1 >= ayat.size) return@map null
                val correct = ayat[i + 1].text
                val distract = ayat.filter { it.nInSurah != ay.nInSurah && it.nInSurah != ayat[i + 1].nInSurah }
                    .map { it.text }.distinct().shuffled().take(3)
                if (distract.size < 3) return@map null
                val opts = (distract + correct).shuffled()
                Q(ay.nInSurah, "ما الآية التي تليها؟", ay.text, opts, opts.indexOf(correct))
            }
        }.filterNotNull()
    }
    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
            Text("‹", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Gold, modifier = Modifier.clickable { onBack() }.padding(6.dp))
            Text("الأسئلة غير متاحة لهذه السورة", color = TextSoft, fontFamily = uiFont(), fontSize = 14.sp, modifier = Modifier.padding(24.dp))
        }
        return
    }
    var qIdx by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf(-1) }
    var score by remember { mutableStateOf(0) }
    var wrong by remember { mutableStateOf(setOf<Int>()) }
    var finished by remember { mutableStateOf(false) }
    val q = questions[qIdx]

    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Gold, modifier = Modifier.clickable { onBack() }.padding(6.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("اختبار سورة ${s.name}", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Gold)
                Text(if (finished) "النتيجة" else "سؤال ${arNum(qIdx + 1)} من ${arNum(questions.size)} · نتيجتك ${arNum(score)}", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
            }
        }
        LinearProgressIndicator(progress = { (if (finished) questions.size else qIdx).toFloat() / questions.size }, color = Gold, trackColor = NavyCard, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp))
        Spacer(Modifier.height(16.dp))
        if (finished) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                Surface(color = NavyCard, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${arNum(score)}/${arNum(questions.size)}", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = Gold)
                        Text(if (score == questions.size) "ما شاء الله، علامة كاملة!" else if (score * 2 >= questions.size) "نتيجة جيدة، راجع مواضع الخطأ" else "تحتاج مراجعة، جرّب وضع الإخفاء أولًا", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                    }
                }
                if (wrong.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text("مواضع تحتاج مراجعة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, color = Gold, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    wrong.sorted().forEach { n ->
                        val ay = s.ayahs.getOrNull(n - 1) ?: return@forEach
                        Surface(color = NavyCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Text("الآية ${arNum(n)}", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(ay.text, color = Color(0xFFF3EFE6), fontFamily = ayahFont(), fontSize = 13.sp, lineHeight = 22.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { qIdx = 0; picked = -1; score = 0; wrong = setOf(); finished = false }, colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = Color.White), shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                        Text("إعادة الاختبار", fontFamily = uiFont(), fontSize = 13.sp)
                    }
                    Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black), shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                        Text("تم", fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        } else {
            Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                        Text(q.prompt + " · الآية " + arNum(q.ayahNo), color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(q.body, color = Color(0xFFF3EFE6), fontFamily = ayahFont(), fontSize = UserStore.fontSp.sp, lineHeight = (UserStore.fontSp * 1.9).sp, textAlign = TextAlign.Right)
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                q.opts.forEachIndexed { i, opt ->
                    val isCorrect = i == q.correct
                    val chosen = picked == i
                    val bg = when {
                        picked == -1 -> NavyCard
                        isCorrect -> Teal.copy(alpha = 0.25f)
                        chosen -> Color(0xFFB3452F).copy(alpha = 0.25f)
                        else -> NavyCard.copy(alpha = 0.6f)
                    }
                    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable(picked == -1) {
                        picked = i
                        if (isCorrect) score++ else wrong = wrong + q.ayahNo
                    }) {
                        Text(opt, color = Color(0xFFF3EFE6), fontFamily = ayahFont(), fontSize = 13.sp, lineHeight = 21.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth().padding(14.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { if (qIdx + 1 >= questions.size) finished = true else { qIdx++; picked = -1 } },
                    enabled = picked != -1,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black, disabledContainerColor = NavyCard, disabledContentColor = TextSoft),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (qIdx + 1 >= questions.size) "عرض النتيجة" else "السؤال التالي", fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

/** بطاقة خطة الحفظ اليومية: اختيار سورة وعدد آيات يومي، تتبع الورد، ووسم الآيات محفوظة تلقائيًا. */
@Composable
private fun MemPlanCard(onOpen: (Int) -> Unit) {
    var tick by remember { mutableStateOf(0) }
    var showCreate by remember { mutableStateOf(false) }
    val surahNum = remember(tick) { UserStore.memPlanSurah() }
    val daily = remember(tick) { UserStore.memPlanDaily() }
    val done = remember(tick) { UserStore.memPlanDone() }
    val sur = QuranData.surahByNum[surahNum]
    val total = sur?.ayahs?.size ?: 0
    Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            if (surahNum == 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Flag, null, tint = Gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ابدأ خطة حفظ", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text("اختر سورة وعدد آياتك اليومية ونتابِع معك", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
                    }
                    Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50), modifier = Modifier.clickable { showCreate = true }) {
                        Text("خطة", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    }
                }
            } else {
                val finished = done >= total
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Flag, null, tint = Gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("خطة الحفظ", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextSoft, modifier = Modifier.weight(1f))
                    Text("إلغاء", color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp, modifier = Modifier.clickable { UserStore.clearMemPlan(); tick++ }.padding(4.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "سورة ${sur?.name ?: ""}",
                    fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White,
                    modifier = Modifier.clickable { onOpen(surahNum) }
                )
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF22344E), RoundedCornerShape(4.dp))) {
                    Box(Modifier.fillMaxWidth((if (total > 0) done else 0) / total.coerceAtLeast(1).toFloat()).height(8.dp).background(Gold, RoundedCornerShape(4.dp)))
                }
                Spacer(Modifier.height(6.dp))
                if (finished) {
                    Text("بارك الله فيك، أكملت خطة السورة ✓", fontFamily = uiFont(), fontSize = 12.sp, color = Teal)
                    Spacer(Modifier.height(8.dp))
                    Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50), modifier = Modifier.clickable { showCreate = true }) {
                        Text("خطة جديدة", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    }
                } else {
                    val from = done + 1
                    val to = (done + daily).coerceAtMost(total)
                    Text("ورد اليوم: الآيات ${arNum(from)}–${arNum(to)} من ${arNum(total)}", fontFamily = uiFont(), fontSize = 12.sp, color = TextSoft)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50), modifier = Modifier.clickable {
                            val start = UserStore.memPlanDone()
                            if (UserStore.advanceMemPlan()) {
                                val end = UserStore.memPlanDone()
                                for (a in (start + 1)..end) UserStore.setMemorized(surahNum, a, true)
                            }
                            tick++
                        }) {
                            Text("تم ورد اليوم ✓", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                        }
                        Surface(color = Teal.copy(alpha = 0.15f), shape = RoundedCornerShape(50), modifier = Modifier.clickable { onOpen(surahNum) }) {
                            Text("فتح السورة", color = Teal, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                        }
                    }
                    Text("حُفظ ${arNum(done)} من ${arNum(total)}", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
    if (showCreate) MemPlanCreateDialog(
        onCreate = { sn, d -> UserStore.setMemPlan(sn, d); tick++; showCreate = false },
        onDismiss = { showCreate = false }
    )
}

@Composable
private fun MemPlanCreateDialog(onCreate: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf<QuranData.Surah?>(null) }
    var daily by remember { mutableStateOf(3) }
    val matches = QuranData.surahs.filter { normalizeAr(it.name).contains(normalizeAr(query)) || it.num.toString() == query.trim() }.take(6)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCard,
        titleContentColor = Gold,
        textContentColor = Color.White,
        title = { Text("خطة حفظ جديدة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column {
                if (picked == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("ابحث عن سورة…", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = TextSoft.copy(alpha = 0.4f), focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    matches.forEach { s ->
                        Row(Modifier.fillMaxWidth().clickable { picked = s }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(arNum(s.num), color = Gold, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(34.dp))
                            Text(s.name, color = Color.White, fontFamily = ElMessiriFamily, fontSize = 14.sp)
                        }
                    }
                } else {
                    Text("سورة ${picked!!.name} · ${arNum(picked!!.ayahs.size)} آية", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Text("كم آية في اليوم؟", fontFamily = uiFont(), fontSize = 13.sp, color = TextSoft)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "١", 2 to "٢", 3 to "٣", 5 to "٥", 10 to "١٠").forEach { (n, label) ->
                            FilterChip(
                                selected = daily == n,
                                onClick = { daily = n },
                                label = { Text(label, fontFamily = uiFont(), fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold, selectedLabelColor = Color.Black,
                                    containerColor = Navy, labelColor = TextSoft
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (picked != null) TextButton(onClick = { onCreate(picked!!.num, daily) }) {
                Text("ابدأ", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSoft, fontFamily = uiFont()) }
        }
    )
}
