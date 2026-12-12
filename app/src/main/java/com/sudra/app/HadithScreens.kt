@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HadithCollectionsScreen(onOpen: (String) -> Unit, onOpenSearch: () -> Unit, onBack: () -> Unit) {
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
                text = "الأحاديث",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "بحث",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onOpenSearch() }
                    .padding(6.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            items(HadithData.collections) { c ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .background(NavyCard, RoundedCornerShape(16.dp))
                        .clickable { onOpen(c.key) }
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = c.title,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = c.count.toString() + " حديث",
                            fontFamily = ElMessiriFamily,
                            fontSize = 12.sp,
                            color = TextSoft
                        )
                    }
                    Text(
                        text = "‹",
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Gold
                    )
                }
            }
        }
    }
}

@Composable
fun HadithListScreen(collectionKey: String, initialHadith: Int = 0, onBack: () -> Unit) {
    val context = LocalContext.current
    var hadiths by remember { mutableStateOf<List<String>?>(null) }
    var filter by remember { mutableStateOf("") }
    var showEn by remember { mutableStateOf(false) }
    var transLang by remember { mutableStateOf("en") }
    var showSecs by remember { mutableStateOf(false) }
    var secs by remember { mutableStateOf<List<Triple<String, Int, Int>>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    LaunchedEffect(collectionKey) {
        hadiths = HadithData.loadCollection(context, collectionKey)
        secs = HadithData.loadSections(context, collectionKey)
        HadithData.loadGrades(context, collectionKey)
    }
    LaunchedEffect(collectionKey, showEn, transLang) {
        if (showEn) HadithData.loadTranslations(context, collectionKey, transLang)
    }
    LaunchedEffect(hadiths, initialHadith) {
        val l = hadiths
        if (l != null && initialHadith in 1..l.size) listState.scrollToItem(initialHadith - 1)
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
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = HadithData.titleFor(collectionKey),
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (secs.isNotEmpty()) {
                Text(
                    text = "الأبواب",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextSoft,
                    modifier = Modifier.clickable { showSecs = true }.padding(8.dp)
                )
            }
            Text(
                text = if (showEn) "إخفاء الترجمة" else "ترجمة",
                fontFamily = uiFont(),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Gold,
                modifier = Modifier.clickable { showEn = !showEn }.padding(8.dp)
            )
        }
        val langs = HadithData.transLangsFor[collectionKey] ?: emptyList()
        if (showEn && langs.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp)
            ) {
                langs.forEach { lg ->
                    val selected = lg == transLang
                    Text(
                        text = HadithData.translationLangs[lg] ?: lg,
                        fontFamily = uiFont(),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = if (selected) Gold else TextSoft,
                        modifier = Modifier
                            .padding(4.dp)
                            .background(if (selected) Gold.copy(alpha = 0.2f) else NavyCard, RoundedCornerShape(10.dp))
                            .clickable { transLang = lg }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
        val list = hadiths
        if (showSecs && list != null) {
            ModalBottomSheet(
                onDismissRequest = { showSecs = false },
                containerColor = NavyCard
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .heightIn(max = 480.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(secs.size) { gi ->
                        val g = secs[gi]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    scope.launch { listState.scrollToItem(g.second) }
                                    showSecs = false
                                }
                        ) {
                            Text(
                                text = g.first,
                                fontFamily = uiFont(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = (g.third - g.second + 1).toString() + " حديث",
                                fontFamily = uiFont(),
                                fontSize = 12.sp,
                                color = Gold
                            )
                        }
                    }
                }
            }
        }
        if (list == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Gold)
            }
        } else {
            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textStyle = TextStyle(fontFamily = uiFont(), fontSize = 15.sp, color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)
                ),
                placeholder = { Text(text = "فلترة داخل الكتاب…", fontFamily = uiFont(), color = TextSoft) },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            val shown = if (normalizeAr(filter).length >= 2) list.filter { normalizeAr(it).contains(normalizeAr(filter)) } else list
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                itemsIndexed(shown) { i, t ->
                    val number = list.indexOf(t) + 1
                    val highlight = initialHadith == number
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .background(if (highlight) Gold.copy(alpha = 0.18f) else NavyCard, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "حديث " + number,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        val secName = HadithData.secNameFor(collectionKey, number - 1)
                        if (secName.isNotEmpty()) {
                            Text(
                                text = "«" + secName + "»",
                                fontFamily = uiFont(),
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = t,
                            fontFamily = uiFont(),
                            fontSize = 16.sp,
                            lineHeight = 30.sp,
                            color = Color.White
                        )
                        val grades = HadithData.gradesFor(collectionKey, number - 1)
                        if (grades.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                grades.take(3).forEachIndexed { gi, g ->
                                    val gv = g[1]
                                    val gcol = if (gv.contains("ضعيف") || gv.contains("موضوع") || gv.contains("منكر") || gv.contains("باطل") || gv.contains("شاذ") || gv.contains("معول"))
                                        Color(0xFFD66A5C)
                                    else if (gv.contains("حسن") || gv.contains("لغيره") || gv.contains("موقف") || gv.contains("مقطوع") || gv.contains("مرسل") || gv.contains("شاهد") || gv.contains("سنده"))
                                        Color(0xFFD9A94E)
                                    else
                                        Color(0xFF6FCF97)
                                    Text(
                                        text = gv + " · " + g[0],
                                        fontFamily = uiFont(),
                                        fontSize = 11.sp,
                                        color = gcol,
                                        modifier = Modifier
                                            .background(gcol.copy(alpha = 0.12f), RoundedCornerShape(50))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                    if (gi < (grades.size - 1).coerceAtMost(2)) Spacer(modifier = Modifier.width(6.dp))
                                }
                                if (grades.size > 3) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+" + (grades.size - 3),
                                        fontFamily = uiFont(),
                                        fontSize = 11.sp,
                                        color = TextSoft
                                    )
                                }
                            }
                        }
                        if (showEn) {
                            val en = HadithData.transFor(collectionKey, number - 1, transLang)
                            if (en.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = en,
                                    fontFamily = uiFont(),
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp,
                                    color = TextSoft
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Text(
                                text = "نسخ",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = TextSoft,
                                modifier = Modifier
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("hadith", t))
                                        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(4.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = "مشاركة",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = TextSoft,
                                modifier = Modifier
                                    .clickable {
                                        val send = Intent(Intent.ACTION_SEND)
                                        send.type = "text/plain"
                                        send.putExtra(Intent.EXTRA_TEXT, t + "\n[" + HadithData.titleFor(collectionKey) + ": حديث " + number + "]")
                                        context.startActivity(Intent.createChooser(send, "مشاركة الحديث"))
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HadithSearchScreen(onOpen: (String, Int) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<HadithHit>>(emptyList()) }
    LaunchedEffect(query) {
        val q = query
        if (normalizeAr(q).length < 2) {
            searching = false
            results = emptyList()
            return@LaunchedEffect
        }
        searching = true
        delay(400)
        if (query == q) {
            val found = HadithData.searchAll(context, q, 150)
            if (query == q) {
                results = found
                searching = false
            }
        }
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
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "البحث في الأحاديث",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            textStyle = TextStyle(fontFamily = uiFont(), fontSize = 17.sp, color = Color.White),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold,
                unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)
            ),
            placeholder = { Text(text = "اكتب كلمة من الحديث…", fontFamily = uiFont(), color = TextSoft) },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (searching) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(color = Gold, modifier = Modifier.height(18.dp).width(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "جارٍ البحث في كل الكتب…",
                    fontFamily = ElMessiriFamily,
                    fontSize = 13.sp,
                    color = TextSoft
                )
            }
        } else if (results.isEmpty() && normalizeAr(query).length >= 2) {
            Text(
                text = "مفيش نتايج مطابقة",
                fontFamily = ElMessiriFamily,
                fontSize = 14.sp,
                color = TextSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            items(results) { h ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpen(h.collectionKey, h.number) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = h.collectionTitle + " · حديث " + h.number,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Gold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = h.text,
                        fontFamily = uiFont(),
                        fontSize = 15.sp,
                        lineHeight = 27.sp,
                        color = Color.White,
                        maxLines = 4
                    )
                }
            }
        }
    }
}
