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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** فهرس متشابهات القرآن: كل سورة بعدد مواضعها. */
@Composable
fun MutHomeScreen(onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(MutashabihatData.ready()) }
    LaunchedEffect(Unit) {
        QiraatData.load(context) // يضمن تحميل بيانات المصحف أولًا
        MutashabihatData.load(context)
        ready = MutashabihatData.ready()
    }
    val surahs = if (ready) MutashabihatData.surahCounts() else emptyList()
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
                text = "التشابهات",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (ready) {
                Text(
                    text = arNum(MutashabihatData.total()) + " موضع",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = Gold
                )
            }
        }
        if (!ready) {
            LoadingScreen("جارٍ تحميل التشابهات…")
            return@Column
        }
        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    "المواضع المتشابهة لفظيًا في المصحف التي يلتبس عليها الحفّاظ، من عمل القارئ إدريس الأقصى، مع عرض الآية المصدر وآياتها المشابهة نصًا كاملًا.",
                    fontFamily = CairoFamily,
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
                            Text(arNum(s), fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Gold)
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
                            arNum(count) + " موضع",
                            fontFamily = CairoFamily,
                            fontSize = 12.sp,
                            color = TextSoft
                        )
                    }
                }
            }
        }
    }
}

/** مواضع التشابه في سورة واحدة: الآية المصدر وآياتها المشابهة بنصها. */
@Composable
fun MutListScreen(surahNum: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(MutashabihatData.ready() && QuranData.ready) }
    LaunchedEffect(Unit) {
        MutashabihatData.load(context)
        QuranData.load(context)
        ready = MutashabihatData.ready() && QuranData.ready
    }
    val data = if (ready) MutashabihatData.surah(surahNum) else null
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
                text = "التشابهات: " + (QuranData.surahByNum[surahNum]?.name ?: "سورة $surahNum"),
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (data != null) {
                Text(
                    text = arNum(data.items.size) + " موضع",
                    fontFamily = CairoFamily,
                    fontSize = 12.sp,
                    color = Gold
                )
            }
        }
        if (data == null) {
            LoadingScreen("جارٍ التحميل…")
            return@Column
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(data.items) { item ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        // الآية المصدر
                        item.src.forEach { r ->
                            Text(
                                MutashabihatData.label(r),
                                fontFamily = CairoFamily,
                                fontSize = 11.sp,
                                color = Gold
                            )
                            Text(
                                MutashabihatData.ayahText(r.surah, r.ayah, if (r == item.src.first()) item.ctx else 0),
                                fontFamily = QuranFamily,
                                fontSize = 17.sp,
                                color = Color.White,
                                lineHeight = 30.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        // الآيات المشابهة
                        item.muts.forEachIndexed { gi, g ->
                            if (gi > 0) Spacer(Modifier.height(6.dp))
                            g.forEach { r ->
                                Surface(
                                    color = Gold.copy(alpha = 0.07f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                ) {
                                    Column(Modifier.padding(10.dp)) {
                                        Text(
                                            MutashabihatData.label(r),
                                            fontFamily = CairoFamily,
                                            fontSize = 11.sp,
                                            color = Teal
                                        )
                                        Text(
                                            MutashabihatData.ayahText(r.surah, r.ayah, 0),
                                            fontFamily = QuranFamily,
                                            fontSize = 16.sp,
                                            color = TextSoft,
                                            lineHeight = 28.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (item.ctx != 0) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (item.ctx == 1) "السياق يشمل الآية السابقة" else "السياق يشمل الآية التالية",
                                fontFamily = CairoFamily,
                                fontSize = 10.sp,
                                color = TextSoft
                            )
                        }
                    }
                }
            }
        }
    }
}
