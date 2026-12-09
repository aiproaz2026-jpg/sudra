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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SajdaItem(val surah: Int, val surahName: String, val ayah: Int, val page: Int, val juz: Int)

fun sajdaList(): List<SajdaItem> {
    val out = ArrayList<SajdaItem>(20)
    for (s in QuranData.surahs) {
        for (a in s.ayahs) {
            if (a.sajda) out.add(SajdaItem(s.num, s.name, a.nInSurah, a.page, a.juz))
        }
    }
    return out
}

@Composable
fun SajdaScreen(onOpen: (Int, Int) -> Unit, onBack: () -> Unit) {
    val items = sajdaList()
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
                text = "مواضع السجدة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "ساجد القرآن الكريم الموصى بها (١٥ موضعًا) — اضغط لقراءة الآية",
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
            items(items) { it ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(it.surah, it.ayah) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = it.surahName + " · آية " + it.ayah,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = "الجزء " + it.juz + " · صفحة " + it.page,
                                fontFamily = CairoFamily,
                                fontSize = 12.sp,
                                color = TextSoft
                            )
                        }
                        Text(text = "۩", fontFamily = ElMessiriFamily, fontSize = 22.sp, color = Gold)
                    }
                }
            }
        }
    }
}
