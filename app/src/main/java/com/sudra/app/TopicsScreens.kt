package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** مواضع القرآن: فهرس موضوعي يجمع آيات كل موضوع من المصحف المضمن، بفتح الآية في القارئ. */
@Composable
fun TopicsScreen(onOpenDetail: (Int) -> Unit, onBack: () -> Unit) {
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
                text = "مواضع القرآن",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = arNum(TopicsData.refCount) + " آية · " + arNum(TopicsData.all.size) + " موضوعًا",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = Gold
            )
        }
        Text(
            text = "اختر موضوعًا لقراءة آياته من المصحف",
            fontFamily = uiFont(),
            fontSize = 12.sp,
            color = TextSoft,
            modifier = Modifier.padding(horizontal = 22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(bottom = 16.dp)
        ) {
            items(TopicsData.all, key = { it.title }) { t ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDetail(t.title.hashCode()) }
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            text = t.title,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Gold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = t.sub,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = TextSoft,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = arNum(t.refs.size) + " آية",
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Gold.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopicDetailScreen(topicIdx: Int, onOpen: (Int, Int) -> Unit, onBack: () -> Unit) {
    val topic = TopicsData.all.getOrNull(topicIdx)
    if (topic == null) { onBack(); return }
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
                    text = topic.title,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = Color.White
                )
                Text(
                    text = topic.sub,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    color = TextSoft
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(topic.refs, key = { "${it.surah}:${it.ayah}" }) { r ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(r.surah, r.ayah) }
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(26.dp).background(Gold.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = arNum(r.surah),
                                    fontFamily = uiFont(),
                                    fontSize = 11.sp,
                                    color = Gold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = QuranData.surahByNum[r.surah]?.name?.replace("سُورَةُ ", "")?.replace("سُورَةِ ", "") ?: "",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Gold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = arNum(r.ayah) + if (r.span > 1) " - " + arNum(r.ayah + r.span - 1) else "",
                                fontFamily = uiFont(),
                                fontSize = 12.sp,
                                color = TextSoft
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ayahTextFor(r.surah, r.ayah, r.span),
                            fontFamily = ElMessiriFamily,
                            fontSize = 16.sp,
                            color = Color.White,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private fun ayahTextFor(surah: Int, ayah: Int, span: Int): String {
    val s = QuranData.surahByNum[surah] ?: return ""
    val from = ayah.coerceAtLeast(1)
    val to = (ayah + span - 1).coerceAtMost(s.ayahs.size)
    return s.ayahs.filter { it.nInSurah in from..to }.joinToString(" ") { it.text }
}
