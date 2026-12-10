package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** فهرس القراءات العشر: كل سورة بعدد مواضع الخلاف فيها. */
@Composable
fun QiraatHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(QiraatData.ready()) }
    LaunchedEffect(Unit) {
        QiraatData.load(context)
        ready = QiraatData.ready()
    }
    val surahs = if (ready) QiraatData.surahCounts() else emptyList()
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
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "القراءات العشر",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (ready) {
                Text(
                    text = "${arNum(QiraatData.total())} موضع",
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    color = Gold
                )
            }
        }
        if (!ready) {
            LoadingScreen("جارٍ تحميل القراءات العشر…")
            return@Column
        }
        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    "مواضع اختلاف فرش القراء في كلمات المصحف، من كتاب «النشر في القراءات العشر» لابن الجزري (تحقيق الذهبي)، مع مصدر كل موضع وحالته من التحقق.",
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    color = TextSoft,
                    lineHeight = 19.sp
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(surahs) { (s, count) ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpen(s) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .width(34.dp)
                                .height(34.dp)
                                .background(Gold.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(arNum(s), fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Gold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                QuranData.surahByNum[s]?.name ?: "سورة $s",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            "${arNum(count)} موضع",
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = TextSoft
                        )
                    }
                }
            }
        }
    }
}

/** مواضع الخلاف في سورة واحدة: الكلمة، وجه كل قراءة، ومن يقرؤها. */
@Composable
fun QiraatListScreen(surahNum: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(QiraatData.ready()) }
    LaunchedEffect(Unit) {
        QiraatData.load(context)
        ready = QiraatData.ready()
    }
    val data = if (ready) QiraatData.surah(surahNum) else null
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
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = QuranData.surahByNum[surahNum]?.name ?: "سورة $surahNum",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    text = data?.source ?: "",
                    fontFamily = uiFont(),
                    fontSize = 11.sp,
                    color = TextSoft
                )
            }
            Text(
                text = "${arNum(data?.items?.size ?: 0)} موضع",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = Gold
            )
        }
        if (!ready) {
            LoadingScreen("جارٍ تحميل القراءات…")
            return@Column
        }
        val items = data?.items ?: emptyList()
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items) { item ->
                QiraatItemCard(item)
            }
        }
    }
}

private val variantColors = listOf(Teal, Gold, Color(0xFF7FB2F5), Color(0xFFE29BB5))

@Composable
private fun QiraatItemCard(item: QiraatItem) {
    Surface(
        color = NavyCard,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .width(30.dp)
                        .height(30.dp)
                        .background(Gold.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(arNum(item.ayah), fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Gold)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    item.word,
                    fontFamily = ayahFont(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Color.White
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "النشر",
                    fontFamily = uiFont(),
                    fontSize = 11.sp,
                    color = TextSoft
                )
            }
            if (item.context.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    item.context,
                    fontFamily = ayahFont(),
                    fontSize = 14.sp,
                    color = TextSoft,
                    lineHeight = 24.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            item.variants.forEachIndexed { idx, v ->
                val color = variantColors[idx % variantColors.size]
                Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Text(
                        v.text,
                        fontFamily = ayahFont(),
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        color = color,
                        lineHeight = 28.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            v.who,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = TextSoft,
                            modifier = Modifier.weight(1f)
                        )
                        if (v.desc.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                v.desc,
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Gold.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
            if (item.chk.isNotBlank() || item.ref.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    listOf(item.ref, item.chk).filter { it.isNotBlank() }.joinToString(" · "),
                    fontFamily = uiFont(),
                    fontSize = 10.sp,
                    color = TextSoft.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/** مقارنة نص آية واحدة بين الروايات المضمّنة، مع تظليل الكلمات المخالفة لحفص بالذهبي. */
@Composable
fun QiraatAyahScreen(surahNum: Int, ayahNum: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val surah = QuranData.surahByNum[surahNum]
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
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "مقارنة القراءات",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                if (surah != null) {
                    Text(
                        text = surah.name + " · آية " + arNum(ayahNum),
                        fontFamily = uiFont(),
                        fontSize = 12.sp,
                        color = Gold
                    )
                }
            }
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = "نص الآية كما في كل رواية مضمّنة في التطبيق. الكلمات المختلفة عن حفص مظللة بالذهبي. فرش القراء العشرين كاملة في «القراءات العشر» من المكتبة.",
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = TextSoft,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
            items(QiraatTextData.riwayat.filter { it.key != "hafs" }) { r ->
                var loaded by remember(r.key) { mutableStateOf(QiraatTextData.isReady(r.key)) }
                LaunchedEffect(r.key) {
                    if (!QiraatTextData.isReady(r.key)) QiraatTextData.load(context, r.key)
                    loaded = QiraatTextData.isReady(r.key)
                }
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            text = r.name,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Gold
                        )
                        Text(
                            text = r.src,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = TextSoft
                        )
                        Spacer(Modifier.height(6.dp))
                        if (loaded) {
                            val txt = QiraatTextData.ayahText(r.key, surahNum, ayahNum) ?: ""
                            val diff = QiraatTextData.diffAgainstHafs(r.key, surahNum, ayahNum)
                            val ann = buildAnnotatedString {
                                val words = txt.split(' ')
                                words.forEachIndexed { i, w ->
                                    if (i > 0) append(' ')
                                    if (diff != null && i < words.size && diff.contains(i)) {
                                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Gold))
                                        append(w)
                                        pop()
                                    } else {
                                        append(w)
                                    }
                                }
                            }
                            Text(
                                text = ann,
                                fontFamily = ayahFont(),
                                fontSize = 20.sp,
                                lineHeight = 36.sp,
                                color = Color.White,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = "جارٍ تحميل الرواية…",
                                fontFamily = uiFont(),
                                fontSize = 12.sp,
                                color = TextSoft
                            )
                        }
                    }
                }
            }
        }
    }
}
