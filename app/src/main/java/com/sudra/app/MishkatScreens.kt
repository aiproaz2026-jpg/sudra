package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun mishkatColor(hex: String): Color =
    try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Gold }

/** مشكاة القرآن: فهرس موضوعات القرآن مع بحث وتصفية بالعائلات السبع. */
@Composable
fun MishkatHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(MishkatData.ready()) }
    var query by remember { mutableStateOf("") }
    var famFilter by remember { mutableStateOf(-1) }
    LaunchedEffect(Unit) {
        QuranData.load(context)
        MishkatData.load(context)
        ready = MishkatData.ready()
    }
    val all = if (ready) MishkatData.topics() else emptyList()
    val q = normalizeAr(query)
    val shown = all.filterIndexed { i, t ->
        (famFilter == -1 || t.fam == famFilter) &&
            (q.length < 2 || normalizeAr(t.title).contains(q))
    }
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
                text = "مشكاة القرآن",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (ready) {
                Text(
                    text = arNum(all.size) + " موضوع",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = Gold
                )
            }
        }
        if (!ready) {
            LoadingScreen("جارٍ تحميل مشكاة القرآن…")
            return@Column
        }
        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    "التقسيم الموضوعي لآيات القرآن الكريم من كتاب التفسير الموضوعي للحافظ المتقن: ١١٤٩ موضوعًا في ٧ عائلات و٢١ تصنيفًا تغطي آيات القرآن كلها. ابحث في الموضوعات وافتح آياتها في المصحف.",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = TextSoft,
                    lineHeight = 19.sp
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            textStyle = TextStyle(fontFamily = CairoFamily, fontSize = 15.sp, color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold,
                unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)
            ),
            placeholder = { Text(text = "ابحث في الموضوعات…", fontFamily = CairoFamily, color = TextSoft) },
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val fams = MishkatData.families()
            val chipBg = Gold.copy(alpha = 0.18f)
            Surface(
                color = if (famFilter == -1) chipBg else NavyCard,
                shape = RoundedCornerShape(50),
                modifier = Modifier.clickable { famFilter = -1 }
            ) {
                Text(
                    "الكل",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = if (famFilter == -1) Gold else TextSoft,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            fams.forEachIndexed { fi, f ->
                Surface(
                    color = if (famFilter == fi) chipBg else NavyCard,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.clickable { famFilter = if (famFilter == fi) -1 else fi }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp, end = 14.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        Box(
                            Modifier
                                .width(10.dp)
                                .height(10.dp)
                                .background(mishkatColor(f.color), CircleShape)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            f.name,
                            fontFamily = CairoFamily,
                            fontSize = 12.sp,
                            color = if (famFilter == fi) Gold else TextSoft
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(shown) { t ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpen(all.indexOf(t)) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .width(12.dp)
                                .height(12.dp)
                                .background(mishkatColor(MishkatData.families()[t.fam].color), CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                t.title,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 2
                            )
                            Text(
                                arNum(MishkatData.ayahCount(t)) + " آية في " + arNum(t.ranges.size) + " موضع",
                                fontFamily = CairoFamily,
                                fontSize = 11.sp,
                                color = TextSoft
                            )
                        }
                    }
                }
            }
        }
    }
}

/** موضوع واحد من مشكاة القرآن: مواضع آياته بنصها، وفتح كل موضع في المصحف. */
@Composable
fun MishkatTopicScreen(idx: Int, onOpenAyah: (Int, Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(MishkatData.ready() && QuranData.ready) }
    LaunchedEffect(Unit) {
        MishkatData.load(context)
        QuranData.load(context)
        ready = MishkatData.ready() && QuranData.ready
    }
    val t = MishkatData.topic(idx)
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
                text = t?.title ?: "مشكاة القرآن",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (t != null) {
                Text(
                    text = arNum(MishkatData.ayahCount(t)) + " آية",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = Gold
                )
            }
        }
        if (!ready || t == null) {
            LoadingScreen("جارٍ التحميل…")
            return@Column
        }
        val fam = MishkatData.famOf(t.fam)
        val cat = fam?.cats?.getOrNull(t.cat)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (fam != null) {
                Surface(color = mishkatColor(fam.color).copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(
                        fam.name,
                        fontFamily = CairoFamily,
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            if (cat != null) {
                Surface(color = mishkatColor(cat.second).copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                    Text(
                        cat.first,
                        fontFamily = CairoFamily,
                        fontSize = 11.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(t.ranges) { r ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenAyah(r[0], r[1]) }
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            MishkatData.label(r[0], r[1], r[2]),
                            fontFamily = CairoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            (r[1]..r[2]).joinToString(" ") { MishkatData.ayahText(r[0], it) },
                            fontFamily = QuranFamily,
                            fontSize = 17.sp,
                            color = Color.White,
                            lineHeight = 30.sp,
                            textAlign = TextAlign.Right
                        )
                    }
                }
            }
        }
    }
}
