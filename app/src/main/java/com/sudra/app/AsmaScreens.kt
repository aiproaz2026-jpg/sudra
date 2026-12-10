package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** أسماء الله الحسنى: شبكة الأسماء التسعة والتسعين + شاشة تفصيل لكل اسم بشرحه ودليله. */
@Composable
fun AsmaScreen(onBack: () -> Unit) {
    var selected by remember { mutableStateOf<AsmaData.Name?>(null) }
    val n = selected
    if (n == null) AsmaGrid(onBack = onBack, onOpen = { selected = it })
    else AsmaDetail(
        name = n,
        onBack = { selected = null },
        onMove = { delta ->
            val idx = (AsmaData.all.indexOfFirst { it.id == n.id } + delta).let {
                ((it % 99) + 99) % 99
            }
            selected = AsmaData.all[idx]
        }
    )
}

@Composable
private fun AsmaGrid(onBack: () -> Unit, onOpen: (AsmaData.Name) -> Unit) {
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
                text = "أسماء الله الحسنى",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = arNum(99) + " اسمًا",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = Gold
            )
        }
        Text(
            text = "«وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا» — من أحصاها دخل الجنة",
            fontFamily = uiFont(),
            fontSize = 12.sp,
            color = TextSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 10.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(bottom = 16.dp)
        ) {
            items(AsmaData.all, key = { it.id }) { n ->
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpen(n) }
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(Gold.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(arNum(n.id), color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = n.name,
                            fontFamily = RuqaaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = n.meaning,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = TextSoft,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AsmaDetail(name: AsmaData.Name, onBack: () -> Unit, onMove: (Int) -> Unit) {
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
                text = "أسماء الله الحسنى",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextSoft,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = arNum(name.id) + " / " + arNum(99),
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = Gold
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .size(96.dp)
                    .background(Gold.copy(alpha = 0.12f), CircleShape)
                    .border(2.dp, Gold.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.name,
                    fontFamily = RuqaaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Gold,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = name.meaning,
                fontFamily = uiFont(),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "الشرح",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = name.detail,
                fontFamily = uiFont(),
                fontSize = 14.sp,
                color = TextSoft,
                lineHeight = 24.sp,
                modifier = Modifier.fillMaxWidth()
            )
            if (name.dalil != null) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "دليله",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Gold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            text = name.dalil,
                            fontFamily = ElMessiriFamily,
                            fontSize = 17.sp,
                            color = Color.White,
                            lineHeight = 32.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = name.dalilRef ?: "",
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = Gold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable { onMove(-1) }
                ) {
                    Text(
                        text = "‹ السابق",
                        fontFamily = uiFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                Surface(
                    color = NavyCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable { onMove(1) }
                ) {
                    Text(
                        text = "التالي ›",
                        fontFamily = uiFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
