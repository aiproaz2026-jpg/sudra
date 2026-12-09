package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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

private val tafsirBookNames = listOf(
    "الميسر", "الجلالين", "ابن كثير", "الطبري", "السعدي", "البغوي", "القرطبي", "التحرير والتنوير"
)

@Composable
private fun LibCard(title: String, sub: String, onClick: () -> Unit) {
    Surface(
        color = NavyCard,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() }
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                Text(sub, fontFamily = CairoFamily, fontSize = 11.sp, color = TextSoft, maxLines = 1)
            }
            Text("‹", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Gold)
        }
    }
}

@Composable
private fun LibHeader(title: String) {
    Text(
        title,
        fontFamily = ElMessiriFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = Gold,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

/** مكتبة الكتب: تفاسير القرآن والأحاديث وعلوم القرآن في مكان واحد. */
@Composable
fun LibraryScreen(
    onOpenTafsir: (Int) -> Unit,
    onOpenHadith: () -> Unit,
    onOpenStories: () -> Unit,
    onOpenMishkat: () -> Unit,
    onOpenQiraat: () -> Unit,
    onOpenMut: () -> Unit,
    onOpenAsbab: () -> Unit,
    onOpenSajda: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Gold,
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "مكتبة الكتب",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 30.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item { LibHeader("تفاسير القرآن") }
            items(tafsirBookNames.size) { i ->
                LibCard(tafsirBookNames[i], "قراءة التفسير سورة سورة", { onOpenTafsir(i) })
            }
            item { LibHeader("الأحاديث والقصص") }
            item { LibCard("كتب الأحاديث", "١٠ مجموعات: الصحاح الستة والموطأ والأربعون والقدسية", onOpenHadith) }
            item { LibCard("القصص", "قصص القرآن والأنبياء والسيرة", onOpenStories) }
            item { LibHeader("علوم القرآن") }
            item { LibCard("مشكاة القرآن", "١١٤٩ موضوعًا من التقسيم الموضوعي", onOpenMishkat) }
            item { LibCard("القراءات العشر", "فرش القراء من النشر: ٢٢٧٠ موضعًا", onOpenQiraat) }
            item { LibCard("التشابهات", "مواضع التشابه اللفظي: ١٣٤٨ موضعًا", onOpenMut) }
            item { LibCard("أسباب النزول", "سبب نزول كل آية", onOpenAsbab) }
            item { LibCard("مواضع السجدة", "آيات السجدة في القرآن", onOpenSajda) }
        }
    }
}

/** قراءة كتاب تفسير كامل: سورة سورة، نص الآية وتحته تفسيرها. */
@Composable
fun TafsirBookScreen(bookIdx: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    var surah by remember { mutableStateOf(1) }
    var ready by remember { mutableStateOf(QuranData.ready) }
    var picker by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        QuranData.load(context)
        if (bookIdx >= 2) TafsirsData.load(context, TafsirsData.books[bookIdx - 2].second)
        ready = QuranData.ready && (bookIdx < 2 || TafsirsData.isReady(TafsirsData.books[bookIdx - 2].second))
    }
    val bookName = tafsirBookNames[bookIdx.coerceIn(0, tafsirBookNames.size - 1)]
    val s = if (ready) QuranData.surahByNum[surah] else null
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "‹",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Gold,
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "تفسير $bookName",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (surah > 1) surah -= 1 }) { Icon(Icons.Filled.ChevronRight, null, tint = Gold) }
            Box(Modifier.weight(1f).clickable { picker = true }, contentAlignment = Alignment.Center) {
                if (s != null) OrnamentPill("سورة ${s.name}", Color.White, Gold)
            }
            IconButton(onClick = { if (surah < 114) surah += 1 }) { Icon(Icons.Filled.ChevronLeft, null, tint = Gold) }
        }
        if (!ready || s == null) {
            LoadingScreen("جارٍ التحميل…")
        } else if (picker) {
            Surface(color = Navy, modifier = Modifier.fillMaxSize()) {
                LazyColumn(contentPadding = PaddingValues(vertical = 10.dp)) {
                    items(QuranData.surahs.size) { i ->
                        val su = QuranData.surahs[i]
                        Surface(
                            color = if (su.number == surah) NavyCard else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { surah = su.number; picker = false }
                        ) {
                            Row(
                                Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(arNum(su.number), fontFamily = CairoFamily, fontSize = 12.sp, color = Gold, modifier = Modifier.width(34.dp))
                                Text(su.name, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        } else {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                if (s.meccan) "مكية" else "مدنية",
                "${arNum(s.ayahs.size)} آية"
            ).forEach { chip ->
                Surface(color = NavyCard, shape = RoundedCornerShape(50)) {
                    Text(chip, color = TextSoft, fontFamily = CairoFamily, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(s.ayahs.size) { idx ->
                val ay = s.ayahs[idx]
                val tafsir = when (bookIdx) {
                    0 -> QuranData.muyassar[surah - 1].getOrNull(idx) ?: ""
                    1 -> QuranData.jalalayn[surah - 1].getOrNull(idx) ?: ""
                    else -> TafsirsData.get(TafsirsData.books[bookIdx - 2].second, surah, idx)
                }
                Surface(color = NavyCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .width(30.dp)
                                    .height(30.dp)
                                    .background(Gold.copy(alpha = 0.14f), androidx.compose.foundation.shape.CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(arNum(ay.nInSurah), fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Gold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                ay.text,
                                fontFamily = QuranFamily,
                                fontSize = 18.sp,
                                color = Color.White,
                                lineHeight = 30.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (tafsir.isNotBlank()) {
                            Text(tafsir, fontFamily = CairoFamily, fontSize = 13.sp, color = TextSoft, lineHeight = 21.sp)
                        } else {
                            Text("غير متوفر في النسخة المضمّنة", fontFamily = CairoFamily, fontSize = 12.sp, color = TextSoft.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
        }
    }
}
