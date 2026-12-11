@file:OptIn(ExperimentalMaterial3Api::class)
package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler

@Composable
fun DuasHomeScreen(
    onOpen: (Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = selectedCategory != null) { selectedCategory = null }
    val list = if (selectedCategory == null) DuaData.duas else DuaData.byCategory(selectedCategory!!)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "رجوع",
                fontFamily = uiFont(),
                fontSize = 14.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(end = 12.dp)
            )
            Text(
                text = if (selectedCategory == null) "الأدعية القرآنية" else selectedCategory!!,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Gold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "أدعية من القرآن الكريم والسنة النبوية بنصها الأصلي، ${DuaData.duas.size} دعاءً",
            fontFamily = uiFont(),
            fontSize = 12.sp,
            color = TextSoft
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DuaData.categories.forEach { cat ->
                val active = selectedCategory == cat
                Text(
                    text = cat,
                    fontFamily = uiFont(),
                    fontSize = 13.sp,
                    color = if (active) Color(0xFF0C1A2E) else TextSoft,
                    modifier = Modifier
                        .background(
                            if (active) Gold else NavyCard,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategory = if (active) null else cat }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id }) { dua ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .clickable { onOpen(dua.id) }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AyahMedallion(n = dua.id, color = Gold, numberSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dua.title,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dua.ref,
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Color(0xFF7A8AA5),
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = dua.text,
                        fontFamily = uiFont(),
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        color = TextSoft,
                        maxLines = 2
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun DuaScreen(
    duaId: Int,
    onBack: () -> Unit
) {
    val dua = DuaData.byId(duaId)
    BackHandler { onBack() }
    if (dua == null) {
        Text("الدعاء غير موجود", color = Color.White)
        return
    }
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "رجوع",
                    fontFamily = uiFont(),
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(end = 12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "✦", fontSize = 14.sp, color = Gold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dua.title,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    color = Gold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(1.dp)
                        .background(Gold.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = dua.ref,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    color = Color(0xFF7A8AA5),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = dua.note,
                fontFamily = uiFont(),
                fontSize = 13.sp,
                lineHeight = 21.sp,
                color = Color(0xFF9AA8BF),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dua.text,
                    fontFamily = ayahFont(),
                    fontSize = 22.sp,
                    lineHeight = 42.sp,
                    color = Color(0xFFEFE6CF),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Gold.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(dua.text + "  (" + dua.ref + ")"))
                        copied = true
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (copied) "تم النسخ ✓" else "نسخ الدعاء",
                    fontFamily = uiFont(),
                    fontSize = 14.sp,
                    color = Gold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "✦ تم الدعاء ✦",
                    fontFamily = ElMessiriFamily,
                    fontSize = 13.sp,
                    color = Gold.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
