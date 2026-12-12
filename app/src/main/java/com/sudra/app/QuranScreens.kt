@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

data class ReadingTheme(val name: String, val bg: Color, val text: Color, val accent: Color)

val readingThemes = listOf(
    ReadingTheme("غروب", Navy, Color.White, Gold),
    ReadingTheme("ليل", Color(0xFF0A0A0F), Color(0xFFE8E6E3), Color(0xFFD9B44A)),
    ReadingTheme("كريمي", Color(0xFFF5EDDC), Color(0xFF3B2F1B), Color(0xFF9A6A1F)),
    ReadingTheme("فاتح", Color(0xFFFAFAFA), Color(0xFF1B1B1B), Color(0xFFB08A2E))
)


@Composable
fun AyahMedallion(n: Int, color: Color, numberSize: androidx.compose.ui.unit.TextUnit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val path = Path()
            for (i in 0 until 16) {
                val rad = if (i % 2 == 0) r else r * 0.62f
                val ang = Math.PI * i / 8.0
                val x = cx + rad * cos(ang).toFloat()
                val y = cy + rad * sin(ang).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color.copy(alpha = 0.14f))
            drawPath(path, color = color, style = Stroke(width = 1.dp.toPx()))
        }
        Text(
            text = n.toString(),
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = numberSize,
            color = color
        )
    }
}

sealed class Screen {
    object Home : Screen()
    object QuranList : Screen()
    object Search : Screen()
    object Favorites : Screen()
    data class Reader(val surah: Int, val ayah: Int) : Screen()
    object HadithCollections : Screen()
    data class HadithList(val collectionKey: String, val hadithNo: Int = 0) : Screen()
    object HadithSearch : Screen()
    object Stories : Screen()
    data class StoryReader(val storyId: Int) : Screen()
    object PrayerTimes : Screen()
    object PrayerMonth : Screen()
    object Qibla : Screen()
    object Tasbih : Screen()
    object AdhkarHome : Screen()
    object Ramadan : Screen()
    object AsbabHome : Screen()
    object AsbabStudy : Screen()
    object QiraatHome : Screen()
    object MutHome : Screen()
    object Asma : Screen()
    object Topics : Screen()
    data class TopicDetail(val idx: Int) : Screen()
    object Duas : Screen()
    data class DuaDetail(val id: Int) : Screen()
    object Mishkat : Screen()
    data class MishkatTopic(val idx: Int) : Screen()
    object Library : Screen()
    data class TafsirBook(val bookIdx: Int) : Screen()
    object Sajda : Screen()
    object ReadingLog : Screen()
    object Wird : Screen()
    object Khatma : Screen()
    object MemorizeHome : Screen()
    data class MemorizeSession(val surah: Int) : Screen()
    data class MemorizeQuiz(val surah: Int) : Screen()
    data class AsbabList(val surah: Int) : Screen()
    data class QiraatList(val surah: Int) : Screen()
    data class QiraatAyah(val surah: Int, val ayah: Int) : Screen()
    data class MutList(val surah: Int) : Screen()
    data class AdhkarList(val key: String) : Screen()
    object Quiz : Screen()
    object Ruqya : Screen()
    data class RuqyaSection(val idx: Int) : Screen()
    object RuqyaDuas : Screen()
    object RuqyaMethod : Screen()
    object About : Screen()
}

@Composable
fun RootNav() {
    val stack = remember { mutableStateListOf<Screen>(Screen.Home) }
    val current = stack.last()
    BackHandler(enabled = stack.size > 1) { stack.removeAt(stack.size - 1) }
    when (current) {
        Screen.Home -> HomeScreen(
            onOpenQuran = { stack.add(Screen.QuranList) },
            onOpenHadith = { stack.add(Screen.HadithCollections) },
            onOpenStories = { stack.add(Screen.Stories) },
            onOpenRamadan = { stack.add(Screen.Ramadan) }
        )
        Screen.Stories -> StoriesScreen(
            onOpen = { id -> stack.add(Screen.StoryReader(id)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.StoryReader -> StoryScreen(
            storyId = current.storyId,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.QuranList -> SurahListScreen(
            onOpen = { s, a -> stack.add(Screen.Reader(s, a)) },
            onOpenSearch = { stack.add(Screen.Search) },
            onOpenFavorites = { stack.add(Screen.Favorites) },
            onOpenWird = { stack.add(Screen.Wird) },
            onOpenReadingLog = { stack.add(Screen.ReadingLog) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Search -> SearchScreen(
            onOpen = { s, a -> stack.add(Screen.Reader(s, a)) },
            onBack = { stack.removeAt(stack.size - 1) },
            onOpenStory = { id -> stack.add(Screen.StoryReader(id)) }
        )
        Screen.Favorites -> FavoritesScreen(
            onOpen = { s, a -> stack.add(Screen.Reader(s, a)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.Reader -> SurahReaderScreen(
            surahNum = current.surah,
            initialAyah = current.ayah,
            onBack = { stack.removeAt(stack.size - 1) },
            onOpenWird = { stack.add(Screen.Wird) },
            onOpenSurah = { su, ay -> stack.add(Screen.Reader(su, ay)) },
            onOpenQiraat = { su, ay -> stack.add(Screen.QiraatAyah(su, ay)) }
        )
        Screen.HadithCollections -> HadithCollectionsScreen(
            onOpen = { key -> stack.add(Screen.HadithList(key)) },
            onOpenSearch = { stack.add(Screen.HadithSearch) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.HadithList -> HadithListScreen(
            collectionKey = current.collectionKey,
            initialHadith = current.hadithNo,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.HadithSearch -> HadithSearchScreen(
            onOpen = { key, no -> stack.add(Screen.HadithList(key, no)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.AdhkarHome -> AdhkarHomeScreen(
            onOpen = { key -> stack.add(Screen.AdhkarList(key)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.AdhkarList -> AdhkarListScreen(
            key = current.key,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Ramadan -> RamadanScreen(
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.ReadingLog -> ReadingLogScreen(
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Wird -> WirdHomeScreen(
            onOpen = { su, ay -> stack.add(Screen.Reader(su, ay)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.AsbabHome -> AsbabHomeScreen(
            onOpen = { surah -> stack.add(Screen.AsbabList(surah)) },
            onOpenStudy = { stack.add(Screen.AsbabStudy) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.AsbabStudy -> AsbabStudyScreen(
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Sajda -> SajdaScreen(
            onOpen = { su, ay -> stack.add(Screen.Reader(su, ay)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.AsbabList -> AsbabListScreen(
            surahNum = current.surah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.QiraatHome -> QiraatHomeScreen(
            onOpen = { s -> stack.add(Screen.QiraatList(s)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.QiraatAyah -> QiraatAyahScreen(
            surahNum = current.surah,
            ayahNum = current.ayah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.MutHome -> MutHomeScreen(
            onOpen = { s -> stack.add(Screen.MutList(s)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.MutList -> MutListScreen(
            surahNum = current.surah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Mishkat -> MishkatHomeScreen(
            onOpen = { i -> stack.add(Screen.MishkatTopic(i)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.MishkatTopic -> MishkatTopicScreen(
            idx = current.idx,
            onOpenAyah = { s, a -> stack.add(Screen.Reader(s, a)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        Screen.Library -> LibraryScreen(
            onOpenTafsir = { i -> stack.add(Screen.TafsirBook(i)) },
            onOpenHadith = { stack.add(Screen.HadithCollections) },
            onOpenStories = { stack.add(Screen.Stories) },
            onOpenMishkat = { stack.add(Screen.Mishkat) },
            onOpenQiraat = { stack.add(Screen.QiraatHome) },
            onOpenMut = { stack.add(Screen.MutHome) },
            onOpenAsbab = { stack.add(Screen.AsbabHome) },
            onOpenSajda = { stack.add(Screen.Sajda) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.TafsirBook -> TafsirBookScreen(
            bookIdx = current.bookIdx,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.QiraatList -> QiraatListScreen(
            surahNum = current.surah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
                Screen.MemorizeHome -> MemorizeHomeScreen(
            onOpen = { su -> stack.add(Screen.MemorizeSession(su)) },
            onQuiz = { su -> stack.add(Screen.MemorizeQuiz(su)) },
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.MemorizeSession -> MemorizeSessionScreen(
            surahNum = current.surah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        is Screen.MemorizeQuiz -> MemorizeQuizScreen(
            surahNum = current.surah,
            onBack = { stack.removeAt(stack.size - 1) }
        )
        else -> {}
    }
}

fun normalizeAr(s: String): String {
    val sb = StringBuilder(s.length)
    for (ch in s) {
        val o = ch.code
        if (ch == '﻿' || ch == '‍' || ch == '‌') continue
        if (o == 0x640) continue
        if (o in 0x610..0x61A || o in 0x64B..0x65F || o == 0x670 || o in 0x6D6..0x6ED) continue
        sb.append(
            when (o) {
                0x671, 0x622, 0x623, 0x625 -> 'ا'
                0x649 -> 'ي'
                else -> ch
            }
        )
    }
    return sb.toString()
}

@Composable
fun LoadingScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(Navy),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Gold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                fontFamily = ElMessiriFamily,
                fontSize = 15.sp,
                color = TextSoft
            )
        }
    }
}

@Composable
fun Badge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = color
        )
    }
}

@Composable
fun SurahListScreen(
    onOpen: (Int, Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenWird: () -> Unit = {},
    onOpenReadingLog: () -> Unit = {},
    onBack: () -> Unit
) {
    if (!QuranData.ready) {
        LoadingScreen("جارٍ تحميل المصحف…")
        return
    }
    val lastSurah = remember { UserStore.lastSurah }
    val lastAyah = remember { UserStore.lastAyah }
    var byNuzul by remember { mutableStateOf(false) }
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
                text = "القرآن الكريم",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "★",
                fontFamily = ElMessiriFamily,
                fontSize = 20.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onOpenFavorites() }
                    .padding(6.dp)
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
            Text(
                text = "وردي",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onOpenWird() }
                    .padding(6.dp)
            )
            Text(
                text = "سجل",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onOpenReadingLog() }
                    .padding(6.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to "ترتيب المصحف", true to "ترتيب النزول").forEach { (sel, label) ->
                Text(
                    text = label,
                    fontFamily = ElMessiriFamily,
                    fontWeight = if (byNuzul == sel) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = if (byNuzul == sel) Color.White else TextSoft,
                    modifier = Modifier
                        .background(
                            if (byNuzul == sel) Gold.copy(alpha = 0.25f) else NavyCard,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { byNuzul = sel }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (lastSurah in 1..114) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .background(Gold.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .clickable { onOpen(lastSurah, lastAyah.coerceAtLeast(1)) }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "متابعة القراءة",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "سورة " + surahDisplayName(lastSurah) + " · آية " + lastAyah.coerceAtLeast(1),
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
            itemsIndexed(
                if (byNuzul) QuranData.surahs.sortedBy { NuzulData.of(it.num) } else QuranData.surahs
            ) { _, s ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpen(s.num, 1) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Navy.copy(alpha = 0f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = s.num.toString(),
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Teal
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.name,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = s.ayahs.size.toString() + " آية · صفحة " + s.ayahs.first().page +
                                (if (byNuzul) " · نزول " + NuzulData.of(s.num) else ""),
                            fontFamily = ElMessiriFamily,
                            fontSize = 11.sp,
                            color = TextSoft
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Badge(
                        text = if (s.meccan) "مكية" else "مدنية",
                        color = if (s.meccan) Gold else Teal
                    )
                }
            }
        }
    }
}

fun surahDisplayName(num: Int): String {
    val s = QuranData.surahByNum[num] ?: return ""
    return s.name
}

private fun buildSlots(surah: Surah, flow: Boolean): List<Pair<Int, Int>> {
    val list = ArrayList<Pair<Int, Int>>()
    list.add(0 to 0)
    if (surah.num != 1 && surah.num != 9) list.add(1 to 0)
    if (flow) {
        list.add(4 to 0)
        return list
    }
    var prevJuz = 0
    for (i in surah.ayahs.indices) {
        val a = surah.ayahs[i]
        if (a.juz != prevJuz && a.nInSurah != 1) list.add(2 to a.juz)
        prevJuz = a.juz
        list.add(3 to i)
    }
    return list
}

/** لون عائلة مشكاة من نصه الست عشري. */
fun mushafFamColor(hex: String): Color =
    try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Gold }

@Composable
fun SurahReaderScreen(surahNum: Int, initialAyah: Int, onBack: () -> Unit, onOpenWird: () -> Unit = {}, onOpenSurah: (Int, Int) -> Unit = { _, _ -> }, onOpenQiraat: (Int, Int) -> Unit = { _, _ -> }) {
    val surah = QuranData.surahByNum[surahNum]
    if (surah == null) {
        LoadingScreen("جارٍ تحميل المصحف…")
        return
    }
    var fontSp by remember { mutableStateOf(UserStore.fontSp) }
    var themeIdx by remember { mutableStateOf(UserStore.themeIndex) }
    var memMode by remember { mutableStateOf(false) }
    var coloring by remember { mutableStateOf(UserStore.mushafColoring) }
    var tajweed by remember { mutableStateOf(UserStore.tajweedOn) }
    var night by remember { mutableStateOf(UserStore.mushafNight) }
    var readMode by remember { mutableStateOf(UserStore.readMode) }
    var lineH by remember { mutableStateOf(UserStore.lineH) }
    var settingsOpen by remember { mutableStateOf(false) }
    var indexOpen by remember { mutableStateOf(false) }
    var fileOpen by remember { mutableStateOf(false) }
    val revealed = remember(surah) { mutableStateListOf<Int>() }
    val th = readingThemes[if (night) 1 else themeIdx.coerceIn(0, readingThemes.size - 1)]
    var curIdx by remember { mutableStateOf((initialAyah - 1).coerceAtLeast(0)) }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val slots = remember(surah, readMode, memMode) { buildSlots(surah, readMode == "flow" && !memMode) }
    val medMap = remember(surah, fontSp) {
        HashMap<String, InlineTextContent>().also { m ->
            surah.ayahs.forEach { a ->
                m["med" + a.nInSurah] = InlineTextContent(
                    Placeholder(1.5.sp, 1.5.sp, PlaceholderVerticalAlign.TextCenter)
                ) { AyahMedallion(a.nInSurah, Gold, (fontSp * 0.52f).sp) }
            }
        }
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val readerCtx = LocalContext.current
    LaunchedEffect(coloring) { if (coloring) MishkatData.load(readerCtx) }
    LaunchedEffect(tajweed) {
        if (tajweed && !TajweedData.ready()) TajweedData.load(readerCtx)
    }

    LaunchedEffect(SudraPlayer.currentSurah, SudraPlayer.currentAyah) {
        if (SudraPlayer.currentSurah == surah.num && SudraPlayer.currentAyah >= 1) {
            val idx = slots.indexOfFirst { it.first == 3 && it.second == SudraPlayer.currentAyah - 1 }
            if (idx >= 0) listState.animateScrollToItem(idx)
        }
    }

    LaunchedEffect(surah) {
        if (initialAyah > 1) {
            val target = slots.indexOfFirst { it.first == 3 && it.second >= initialAyah - 1 }
            if (target > 0) listState.scrollToItem(target)
        }
    }
    LaunchedEffect(surah) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { i ->
                val s = slots.getOrNull(i)
                if (s != null && s.first == 3) {
                    curIdx = s.second
                    surah.ayahs.getOrNull(s.second)?.let { UserStore.recordAyahRead(surah.num, it.nInSurah) }
                }
            }
    }
    DisposableEffect(surah) {
        onDispose {
            UserStore.lastSurah = surah.num
            UserStore.lastAyah = surah.ayahs.getOrNull(curIdx)?.nInSurah ?: 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(th.bg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.name,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = if (surah.meccan) "مكية" else "مدنية",
                    fontFamily = ElMessiriFamily,
                    fontSize = 11.sp,
                    color = TextSoft
                )
            }
            Row {
                TextButton(
                    onClick = {
                        memMode = !memMode
                        revealed.clear()
                    }
                ) { Text(text = if (memMode) "إظهار" else "الحفظ", fontFamily = ElMessiriFamily, color = if (memMode) th.accent else TextSoft) }
                TextButton(
                    onClick = {
                        coloring = !coloring
                        UserStore.mushafColoring = coloring
                    }
                ) { Text(text = "التلوين", fontFamily = ElMessiriFamily, color = if (coloring) th.accent else TextSoft) }
                TextButton(
                    onClick = {
                        tajweed = !tajweed
                        UserStore.tajweedOn = tajweed
                    }
                ) { Text(text = "تجويد", fontFamily = ElMessiriFamily, color = if (tajweed) th.accent else TextSoft) }
                TextButton(
                    onClick = { settingsOpen = true }
                ) { Text(text = "الإعدادات", fontFamily = ElMessiriFamily, color = TextSoft) }
                TextButton(
                    onClick = {
                        fontSp = (fontSp - 2).coerceAtLeast(16)
                        UserStore.fontSp = fontSp
                    }
                ) { Text(text = "أ-", fontFamily = ElMessiriFamily, color = TextSoft) }
                TextButton(
                    onClick = {
                        fontSp = (fontSp + 2).coerceIn(16, 44)
                        UserStore.fontSp = fontSp
                    }
                ) { Text(text = "أ+", fontFamily = ElMessiriFamily, color = TextSoft) }
            }
        }
        if (tajweed && TajweedData.ready()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TajweedData.legend.forEach { (rule, name) ->
                    Surface(color = th.accent.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(TajweedData.colorFor(rule) ?: th.accent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(text = name, fontFamily = ElMessiriFamily, fontSize = 10.sp, color = th.text)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (coloring && MishkatData.ready()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MishkatData.families().forEach { f ->
                    Surface(color = th.accent.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(mushafFamColor(f.color), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(text = f.name, fontFamily = ElMessiriFamily, fontSize = 10.sp, color = th.text)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val cur = surah.ayahs.getOrNull(curIdx.coerceIn(0, surah.ayahs.size - 1))
            Surface(
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.7f)),
                color = Gold.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "سورة " + surah.name,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (cur != null) {
                val hqN = QuranData.hq(surah.num, cur.nInSurah)
                val hizb = if (hqN > 0) ((hqN - 1) / 4) + 1 else 0
                val quarter = if (hqN > 0) ((hqN - 1) % 4) + 1 else 0
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "الجزء " + arNum(cur.juz) + " · الحزب " + arNum(hizb) + " · الربع " + arNum(quarter),
                        fontFamily = uiFont(),
                        fontSize = 11.sp,
                        color = TextSoft
                    )
                    Text(
                        text = "صفحة " + arNum(cur.page) + " · " + if (surah.meccan) "مكية" else "مدنية",
                        fontFamily = uiFont(),
                        fontSize = 11.sp,
                        color = TextSoft
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("الفهرس", "وردي", "ملفائي", "الإعدادات").forEachIndexed { i, label ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Gold.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable {
                                when (i) {
                                    0 -> indexOpen = true
                                    1 -> onOpenWird()
                                    2 -> fileOpen = true
                                    else -> settingsOpen = true
                                }
                            }
                            .padding(vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            itemsIndexed(slots) { _, slot ->
                when (slot.first) {
                    0 -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Gold.copy(alpha = 0.07f), RoundedCornerShape(22.dp))
                                .border(1.dp, Gold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "✦", fontFamily = ElMessiriFamily, fontSize = 15.sp, color = Gold.copy(alpha = 0.85f))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "سورة " + surah.name,
                                        fontFamily = ElMessiriFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = Gold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = "✦", fontFamily = ElMessiriFamily, fontSize = 15.sp, color = Gold.copy(alpha = 0.85f))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.3f)))
                                    Text(
                                        text = (if (surah.meccan) "مكية" else "مدنية") + " · " + arNum(surah.ayahs.size) + " آية",
                                        fontFamily = uiFont(),
                                        fontSize = 12.sp,
                                        color = Teal,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.3f)))
                                }
                            }
                        }
                    }

                    1 -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp)) {
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                            Text(text = "✦", fontFamily = ElMessiriFamily, fontSize = 12.sp, color = Gold.copy(alpha = 0.85f), modifier = Modifier.padding(horizontal = 8.dp))
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                        }
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Gold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp)) {
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                            Text(text = "✦", fontFamily = ElMessiriFamily, fontSize = 12.sp, color = Gold.copy(alpha = 0.85f), modifier = Modifier.padding(horizontal = 8.dp))
                            Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                        }
                    }

                    2 -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الجزء " + slot.second,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = Teal
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(Teal.copy(alpha = 0.25f))
                        )
                    }
                    4 -> {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(
                                text = buildAnnotatedString {
                                    surah.ayahs.forEachIndexed { ai, a ->
                                        val twText = if (tajweed && TajweedData.ready()) TajweedData.text(surah.num, a.nInSurah) else null
                                        if (twText != null) {
                                            val base = length
                                            append(twText)
                                            append(" ")
                                            val segs = TajweedData.segments(surah.num, a.nInSurah)
                                            segs.forEach { sg ->
                                                val st = base + sg.start.coerceIn(0, twText.length)
                                                val en = base + sg.end.coerceIn(0, twText.length)
                                                if (en > st) TajweedData.colorFor(sg.rule)?.let {
                                                    addStyle(SpanStyle(color = it), st, en)
                                                }
                                            }
                                        } else {
                                            append(a.text)
                                            append(" ")
                                        }
                                        append("  ")
                                        appendInlineContent("med" + a.nInSurah, "﴿" + a.nInSurah + "﴾")
                                    }
                                },
                                fontFamily = uiFont(),
                                fontSize = fontSp.sp,
                                lineHeight = (fontSp * lineH).sp,
                                textAlign = TextAlign.Justify,
                                color = th.text
                            )
                        }
                    }
                    else -> {
                        val a = surah.ayahs[slot.second]
                        val playingHere = SudraPlayer.currentSurah == surah.num && SudraPlayer.currentAyah == a.nInSurah
                        val ayahFam = if (coloring) MishkatData.topicOf(surah.num, a.nInSurah)?.let { MishkatData.famOf(it.fam) } else null
                        val ayahFamColor = ayahFam?.let { mushafFamColor(it.color) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        playingHere -> Gold.copy(alpha = 0.18f)
                                        ayahFamColor != null -> ayahFamColor.copy(alpha = 0.12f)
                                        else -> Color.Transparent
                                    },
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (memMode && !revealed.contains(a.nInSurah)) {
                                        revealed.add(a.nInSurah)
                                    } else {
                                        selected = Pair(surah.num, a.nInSurah)
                                    }
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            if (memMode && !revealed.contains(a.nInSurah)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "﴿" + a.nInSurah + "﴾",
                                        fontFamily = ElMessiriFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (fontSp * 0.72f).sp,
                                        color = th.accent
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "اضغط لكشف الآية",
                                        fontFamily = ElMessiriFamily,
                                        fontSize = (fontSp * 0.55f).sp,
                                        color = th.text.copy(alpha = 0.45f)
                                    )
                                }
                            } else {
                                val twText = if (tajweed && TajweedData.ready()) TajweedData.text(surah.num, a.nInSurah) else null
                                Text(
                                    text = buildAnnotatedString {
                                        if (twText != null) {
                                            append(twText)
                                            val segs = TajweedData.segments(surah.num, a.nInSurah)
                                            segs.forEach { sg ->
                                                val st = sg.start.coerceIn(0, twText.length)
                                                val en = sg.end.coerceIn(0, twText.length)
                                                if (en > st) TajweedData.colorFor(sg.rule)?.let {
                                                    addStyle(SpanStyle(color = it), st, en)
                                                }
                                            }
                                        } else append(a.text)
                                        append("  ")
                                        appendInlineContent("med" + a.nInSurah, "﴿" + a.nInSurah + "﴾")
                                    },
                                    fontFamily = uiFont(),
                                    fontSize = fontSp.sp,
                                    lineHeight = (fontSp * lineH).sp,
                                    textAlign = TextAlign.Justify,
                                    color = th.text
                                )
                            }
                            if (a.sajda) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "۩ سجدة",
                                    fontFamily = ElMessiriFamily,
                                    fontSize = 12.sp,
                                    color = th.accent
                                )
                            }
                        }
                    }
                }
            }
            item {
                val fpg = surah.ayahs.getOrNull(curIdx.coerceIn(0, surah.ayahs.size - 1))?.page ?: 1
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                        Text(
                            text = "✦",
                            fontFamily = ElMessiriFamily,
                            fontSize = 13.sp,
                            color = Gold.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Box(modifier = Modifier.weight(1f).height(1.dp).background(Gold.copy(alpha = 0.35f)))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.6f)),
                        color = Gold.copy(alpha = 0.07f)
                    ) {
                        Text(
                            text = "✦ صفحة " + arNum(fpg) + " من " + arNum(604) + " ✦",
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = Gold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
    val sel = selected
    if (sel != null) {
        TafsirSheet(surahNum = sel.first, ayahNum = sel.second, onQiraat = { onOpenQiraat(sel.first, sel.second) }, onDismiss = { selected = null })
    }
    if (settingsOpen) {
        var scrollV by remember { mutableStateOf(UserStore.mushafVertical) }
        ModalBottomSheet(onDismissRequest = { settingsOpen = false }, containerColor = NavyCard) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "إعدادات القراءة",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Gold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "الوضع الليلي",
                        fontFamily = ElMessiriFamily,
                        fontSize = 15.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = night,
                        onCheckedChange = {
                            night = it
                            UserStore.mushafNight = it
                            if (it) UserStore.themeLight = themeIdx
                            else {
                                themeIdx = UserStore.themeLight.coerceIn(0, readingThemes.size - 1)
                                UserStore.themeIndex = themeIdx
                            }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = Gold)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "لون الخلفية", fontFamily = ElMessiriFamily, fontSize = 14.sp, color = TextSoft)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    readingThemes.forEachIndexed { i, t ->
                        val chosen = !night && themeIdx == i
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(t.bg, CircleShape)
                                .border(
                                    width = if (chosen) 2.dp else 1.dp,
                                    color = if (chosen) Gold else TextSoft.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    themeIdx = i
                                    UserStore.themeIndex = i
                                    night = false
                                    UserStore.mushafNight = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (chosen) Text(text = "✓", color = Gold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "نمط القراءة", fontFamily = ElMessiriFamily, fontSize = 14.sp, color = TextSoft)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = readMode == "ayah",
                        onClick = { readMode = "ayah"; UserStore.readMode = "ayah" },
                        label = { Text("آية آية", fontFamily = uiFont(), fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                    FilterChip(
                        selected = readMode == "flow",
                        onClick = { readMode = "flow"; UserStore.readMode = "flow" },
                        label = { Text("متصل", fontFamily = uiFont(), fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "التمرير", fontFamily = ElMessiriFamily, fontSize = 14.sp, color = TextSoft)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = scrollV,
                        onClick = { scrollV = true; UserStore.mushafVertical = true },
                        label = { Text("رأسي", fontFamily = uiFont(), fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                    FilterChip(
                        selected = !scrollV,
                        onClick = { scrollV = false; UserStore.mushafVertical = false },
                        label = { Text("أفقي", fontFamily = uiFont(), fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "تباعد الأسطر: " + arNum(lineH.toInt()) + if (((lineH * 10).toInt() % 10) != 0) "٫" + arNum((lineH * 10).toInt() % 10) else "",
                    fontFamily = ElMessiriFamily,
                    fontSize = 14.sp,
                    color = TextSoft
                )
                Slider(
                    value = lineH,
                    onValueChange = {
                        lineH = (it * 10).toInt() / 10f
                        UserStore.lineH = lineH
                    },
                    valueRange = 1.7f..2.6f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold)
                )
            }
        }
    }
    if (indexOpen) {
        ModalBottomSheet(onDismissRequest = { indexOpen = false }, containerColor = NavyCard) {
            SurahIndexSheet(
                onPick = { sn ->
                    indexOpen = false
                    if (sn == surah.num) scope.launch { listState.scrollToItem(0) } else onOpenSurah(sn, 1)
                }
            )
        }
    }
    if (fileOpen) {
        ModalBottomSheet(onDismissRequest = { fileOpen = false }, containerColor = NavyCard) {
            MyFileSheet(
                onJump = { fs, fa ->
                    fileOpen = false
                    if (fs == surah.num) {
                        val target = slots.indexOfFirst { it.first == 3 && it.second >= fa - 1 }
                        if (target >= 0) scope.launch { listState.animateScrollToItem(target) }
                        curIdx = (fa - 1).coerceAtLeast(0)
                    } else onOpenSurah(fs, fa)
                }
            )
        }
    }
}

@Composable
fun TafsirSheet(surahNum: Int, ayahNum: Int, onQiraat: () -> Unit = {}, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val surah = QuranData.surahByNum[surahNum]
    if (surah == null) return
    val idx = ayahNum - 1
    val ayah = surah.ayahs.getOrNull(idx) ?: return
    var tab by remember { mutableStateOf(0) }
    var fav by remember { mutableStateOf(UserStore.isFavorite(surahNum, ayahNum)) }
    var note by remember { mutableStateOf(UserStore.getNote(surahNum, ayahNum)) }
    var noteSaved by remember { mutableStateOf(false) }
    val tafsirText = QuranData.tafsirFor(tab, surahNum, ayahNum)
    var transText by remember { mutableStateOf("") }
    var transBook by remember { mutableStateOf(0) }
    var catTick by remember { mutableStateOf(0) }
    LaunchedEffect(tab, transBook) {
        if (tab == 2) {
            val bk = TranslationsData.books[transBook.coerceIn(0, TranslationsData.books.size - 1)]
            if (!TranslationsData.isReady(bk.key)) TranslationsData.load(context, bk.key)
            transText = TranslationsData.get(bk.key, surahNum, idx)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = NavyCard) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = surah.name + " · آية " + ayahNum,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Teal
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = ayah.text,
                fontFamily = uiFont(),
                fontSize = 20.sp,
                lineHeight = 38.sp,
                color = Color.White,
                textAlign = TextAlign.Justify
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bookmarkCats.forEach { cat ->
                    key(catTick) {
                        val on = UserStore.bookmarkCat(surahNum, ayahNum) == cat
                        Surface(
                            color = if (on) catColors[cat] ?: Gold else Navy,
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, catColors[cat] ?: Gold),
                            modifier = Modifier.weight(1f).clickable {
                                UserStore.setBookmarkCat(surahNum, ayahNum, if (on) "" else cat)
                                catTick++
                                Toast.makeText(context, "حفظت في «" + cat + "»", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text(
                                text = cat,
                                color = if (on) Color.White else (catColors[cat] ?: Gold),
                                fontFamily = uiFont(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "استماع",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Teal,
                    modifier = Modifier
                        .clickable {
                            SudraPlayer.currentSurah = surahNum
                            SudraPlayer.currentAyah = ayahNum
                            val url = SudraReciters.ayahUrl(SudraReciters.reciterIdx(), surahNum, ayahNum, SudraReciters.globalNo(surahNum, ayahNum))
                            SudraPlayer.play(url) { SudraPlayer.currentAyah = 0 }
                            Toast.makeText(context, "جاري تشغيل تلاوة الآية", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "نسخ",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Teal,
                    modifier = Modifier
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("ayah", ayah.text))
                            Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onQiraat) {
                    Text(
                        text = "القراءات العشر",
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Medium,
                        color = Teal
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { tab = 0 }) {
                    Text(
                        text = "التفسير الميسر",
                        fontFamily = ElMessiriFamily,
                        fontWeight = if (tab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == 0) Gold else TextSoft
                    )
                }
                TextButton(onClick = { tab = 1 }) {
                    Text(
                        text = "الجلالين",
                        fontFamily = ElMessiriFamily,
                        fontWeight = if (tab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == 1) Gold else TextSoft
                    )
                }
            
                TextButton(onClick = { tab = 2 }) {
                    Text(
                        text = "ترجمة",
                        fontFamily = ElMessiriFamily,
                        fontWeight = if (tab == 2) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == 2) Gold else TextSoft
                    )
                }
            }
            if (tab == 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TranslationsData.books.forEachIndexed { bi, b ->
                        Text(
                            text = b.label,
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = if (bi == transBook) Navy else Color(0xFFE6EDF5),
                            fontWeight = if (bi == transBook) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .background(if (bi == transBook) Gold else Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                                .clickable { transBook = bi }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = transText.ifEmpty { "جاري تحميل الترجمة…" },
                    fontFamily = uiFont(),
                    fontSize = 16.sp,
                    lineHeight = 30.sp,
                    color = Color(0xFFE6EDF5),
                    textAlign = TextAlign.Start
                )
            } else {
                Text(
                    text = tafsirText,
                    fontFamily = uiFont(),
                    fontSize = 16.sp,
                    lineHeight = 30.sp,
                    color = Color(0xFFE6EDF5),
                    textAlign = TextAlign.Justify
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (fav) "★ مفضلة" else "☆ أضف للمفضلة",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable { fav = UserStore.toggleFavorite(surahNum, ayahNum) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "مشاركة",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Teal,
                    modifier = Modifier
                        .clickable {
                            val label = when (tab) { 0 -> "التفسير الميسر"; 1 -> "تفسير الجلالين"; else -> TranslationsData.books[transBook.coerceIn(0, TranslationsData.books.size - 1)].label }
                            val body = ayah.text +
                                " (سورة " + surah.name + "، آية " + ayahNum + ")" +
                                "\n" + label + ":\n" + (if (tab == 2) transText else tafsirText)
                            val send = Intent(Intent.ACTION_SEND)
                            send.type = "text/plain"
                            send.putExtra(Intent.EXTRA_TEXT, body)
                            context.startActivity(Intent.createChooser(send, "مشاركة الآية"))
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ملاحظتك على الآية",
                fontFamily = ElMessiriFamily,
                fontSize = 13.sp,
                color = TextSoft
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it; noteSaved = false },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontFamily = uiFont(), fontSize = 15.sp, color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)
                ),
                placeholder = { Text(text = "اكتب ملاحظة…", fontFamily = uiFont(), color = TextSoft) },
                minLines = 1
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (noteSaved) "حفظت ✓" else "حفظ الملاحظة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = if (noteSaved) Teal else Gold,
                modifier = Modifier
                    .clickable {
                        UserStore.setNote(surahNum, ayahNum, note)
                        noteSaved = true
                    }
                    .padding(vertical = 6.dp)
            )
        }
    }
}

data class TafsirHit(val surah: Int, val ayah: Int, val src: String, val text: String)

@Composable
fun SearchScreen(onOpen: (Int, Int) -> Unit, onBack: () -> Unit, onOpenHadith: (String, Int) -> Unit = { _, _ -> }, onOpenStory: (Int) -> Unit = { _ -> }) {
    if (!QuranData.ready) {
        LoadingScreen("جارٍ تحميل المصحف…")
        return
    }
    var query by remember { mutableStateOf("") }
    var searchTab by remember { mutableStateOf(0) }
    var semanticMode by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var hadithResults by remember { mutableStateOf<List<HadithHit>>(emptyList()) }
    val tafsirResults = remember(query, searchTab) {
        val nq = normalizeAr(query)
        if (searchTab != 2 || nq.length < 2) return@remember emptyList<TafsirHit>()
        val out = ArrayList<TafsirHit>()
        for (s in QuranData.surahs) {
            for (idx in s.ayahs.indices) {
                val m = QuranData.muyassar[s.num - 1].getOrNull(idx) ?: ""
                if (m.isNotBlank() && normalizeAr(m).contains(nq)) out.add(TafsirHit(s.num, idx + 1, "الميسر", m))
                val j = QuranData.jalalayn[s.num - 1].getOrNull(idx) ?: ""
                if (j.isNotBlank() && normalizeAr(j).contains(nq)) out.add(TafsirHit(s.num, idx + 1, "الجلالين", j))
                if (out.size >= 150) return@remember out
            }
        }
        out
    }
    val storyResults = remember(query, searchTab) {
        val nq = normalizeAr(query)
        if (searchTab != 3 || nq.length < 2) return@remember emptyList<Story>()
        StoriesData.stories.filter { st ->
            normalizeAr(st.title).contains(nq) || st.paragraphs.any { normalizeAr(it).contains(nq) }
        }
    }
    var hadithSearching by remember { mutableStateOf(false) }
    LaunchedEffect(query, searchTab) {
        if (searchTab == 1 && normalizeAr(query).length >= 2) {
            hadithSearching = true
            hadithResults = HadithData.searchAll(ctx, query, 80)
            hadithSearching = false
        } else {
            hadithResults = emptyList()
            hadithSearching = false
        }
    }
    val normTexts = remember {
        QuranData.surahs.flatMap { s -> s.ayahs.map { normalizeAr(it.text) } }
    }
    val results = remember(query, semanticMode) {
        val nq = normalizeAr(query)
        if (nq.length < 2) return@remember emptyList<Pair<Int, Int>>()
        if (semanticMode) {
            SemanticSearch.rank(query, normTexts).map { SemanticSearch.indexToPos(it.first) }
        } else {
            val out = ArrayList<Pair<Int, Int>>()
            for (i in normTexts.indices) {
                if (normTexts[i].contains(nq)) {
                    out.add(SemanticSearch.indexToPos(i))
                    if (out.size >= 200) break
                }
            }
            out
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
                text = "البحث",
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
            placeholder = { Text(text = "اكتب كلمة من الآية…", fontFamily = uiFont(), color = TextSoft) },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(selected = searchTab == 0, onClick = { searchTab = 0 }, label = { Text("القرآن", fontFamily = uiFont(), fontSize = 12.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            FilterChip(selected = searchTab == 2, onClick = { searchTab = 2 }, label = { Text("التفاسير", fontFamily = uiFont(), fontSize = 12.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            FilterChip(selected = searchTab == 1, onClick = { searchTab = 1 }, label = { Text("الأحاديث", fontFamily = uiFont(), fontSize = 12.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            FilterChip(selected = searchTab == 3, onClick = { searchTab = 3 }, label = { Text("القصص", fontFamily = uiFont(), fontSize = 12.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = semanticMode,
                onClick = { semanticMode = !semanticMode },
                label = { Text("بحث دلالي", fontFamily = uiFont(), fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal, selectedLabelColor = Color.Black)
            )
            if (semanticMode && searchTab == 0 && SemanticSearch.tokens(normalizeAr(query)).isNotEmpty()) {
                val ex = SemanticSearch.expandAll(query).take(12)
                if (ex.size > SemanticSearch.tokens(normalizeAr(query)).size) {
                    Text(
                        text = "بما يشمل: " + ex.joinToString("، "),
                        fontFamily = uiFont(),
                        fontSize = 11.sp,
                        color = TextSoft,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (searchTab == 0 && results.isEmpty() && normalizeAr(query).length >= 2) {
            Text(
                text = "مفيش نتايج مطابقة",
                fontFamily = ElMessiriFamily,
                fontSize = 14.sp,
                color = TextSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }
        if (searchTab == 2 && tafsirResults.isEmpty() && normalizeAr(query).length >= 2) {
            Text(
                text = "مفيش نتايج في التفاسير",
                fontFamily = ElMessiriFamily,
                fontSize = 14.sp,
                color = TextSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }
        if (searchTab == 3 && storyResults.isEmpty() && normalizeAr(query).length >= 2) {
            Text(
                text = "مفيش نتايج في القصص",
                fontFamily = ElMessiriFamily,
                fontSize = 14.sp,
                color = TextSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }
        if (searchTab == 1) {
            if (hadithSearching) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp)) {
                    CircularProgressIndicator(color = Gold, modifier = Modifier.size(22.dp))
                }
            } else if (hadithResults.isEmpty() && normalizeAr(query).length >= 2) {
                Text(
                    text = "مفيش نتايج في الأحاديث",
                    fontFamily = ElMessiriFamily,
                    fontSize = 14.sp,
                    color = TextSoft,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                itemsIndexed(hadithResults) { _, h ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .background(NavyCard, RoundedCornerShape(14.dp))
                            .clickable { onOpenHadith(h.collectionKey, h.number) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column {
                            Text(
                                text = HadithData.titleFor(h.collectionKey) + " · حديث " + h.number,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = h.text,
                                fontFamily = uiFont(),
                                fontSize = 14.sp,
                                lineHeight = 25.sp,
                                color = Color.White,
                                maxLines = 3
                            )
                        }
                    }
                }
            }
        } else if (searchTab == 2) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            itemsIndexed(tafsirResults) { _, t ->
                val s = QuranData.surahByNum[t.surah] ?: return@itemsIndexed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpen(t.surah, t.ayah) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = s.name + " · آية " + arNum(t.ayah) + " · " + t.src,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = t.text,
                            fontFamily = uiFont(),
                            fontSize = 14.sp,
                            lineHeight = 25.sp,
                            color = Color.White,
                            maxLines = 3
                        )
                    }
                }
            }
        }
        } else if (searchTab == 3) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            itemsIndexed(storyResults) { _, st ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpenStory(st.id) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = st.title,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = st.category,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = TextSoft
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = st.paragraphs.firstOrNull() ?: "",
                            fontFamily = uiFont(),
                            fontSize = 14.sp,
                            lineHeight = 25.sp,
                            color = Color.White,
                            maxLines = 3
                        )
                    }
                }
            }
        }
        } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            itemsIndexed(results) { _, r ->
                val s = QuranData.surahByNum[r.first] ?: return@itemsIndexed
                val a = s.ayahs.getOrNull(r.second - 1) ?: return@itemsIndexed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpen(s.num, a.nInSurah) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = s.name + " · آية " + a.nInSurah,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = a.text,
                            fontFamily = uiFont(),
                            fontSize = 15.sp,
                            lineHeight = 27.sp,
                            color = Color.White,
                            maxLines = 3
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun FavoritesScreen(onOpen: (Int, Int) -> Unit, onBack: () -> Unit) {
    if (!QuranData.ready) {
        LoadingScreen("جارٍ تحميل المصحف…")
        return
    }
    val favs: List<Pair<Int, Int>> = remember { UserStore.favorites().mapNotNull { k ->
        val parts = k.split(":")
        if (parts.size == 2) {
            val s = parts[0].toIntOrNull()
            val a = parts[1].toIntOrNull()
            if (s != null && a != null) Pair(s, a) else null
        } else null
    }.sortedWith(compareBy({ it.first }, { it.second })) }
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
                text = "المفضلة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        if (favs.isEmpty()) {
            Text(
                text = "لسه مفيش آيات في المفضلة. افتح أي آية واضغط ☆ أضف للمفضلة.",
                fontFamily = ElMessiriFamily,
                fontSize = 14.sp,
                color = TextSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            itemsIndexed(favs) { _, f ->
                val s = QuranData.surahByNum[f.first] ?: return@itemsIndexed
                val a = s.ayahs.getOrNull(f.second - 1) ?: return@itemsIndexed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .clickable { onOpen(s.num, a.nInSurah) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column {
                        Text(
                            text = s.name + " · آية " + a.nInSurah,
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = a.text,
                            fontFamily = uiFont(),
                            fontSize = 15.sp,
                            lineHeight = 27.sp,
                            color = Color.White,
                            maxLines = 3
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SurahIndexSheet(onPick: (Int) -> Unit) {
    var q by remember { mutableStateOf("") }
    val list = (1..114).mapNotNull { QuranData.surahByNum[it] }
    val filtered = list.filter {
        q.isBlank() ||
            it.name.contains(q.trim()) ||
            normalizeAr(it.name).contains(normalizeAr(q.trim())) ||
            it.ename.lowercase().contains(q.trim().lowercase())
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "الفهرس",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = Gold
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            placeholder = { Text(text = "ابحث عن سورة…", fontFamily = ElMessiriFamily, fontSize = 13.sp, color = TextSoft) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold.copy(alpha = 0.6f),
                unfocusedBorderColor = Gold.copy(alpha = 0.25f),
                cursorColor = Gold
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
            itemsIndexed(filtered) { _, su ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(su.num) }
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = arNum(su.num),
                        fontFamily = uiFont(),
                        fontSize = 12.sp,
                        color = Gold,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "سورة " + su.name,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Badge(
                        text = (if (su.meccan) "مكية" else "مدنية") + " · " + arNum(su.ayahs.size) + " آية",
                        color = Teal
                    )
                }
            }
        }
    }
}

@Composable
fun MyFileSheet(onJump: (Int, Int) -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var catFilter by remember { mutableStateOf("الكل") }
    var tick by remember { mutableStateOf(0) }
    val bookmarks = remember(tick) {
        UserStore.favorites().mapNotNull { k ->
            val p = k.split(":")
            val su = p.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val ay = p.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            Triple(su, ay, UserStore.bookmarkCat(su, ay))
        }.sortedWith(compareBy({ it.first }, { it.second }))
    }
    val notes = remember(tick) { UserStore.allNotes() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "ملفائي",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = Gold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("الفواصل", "الملاحظات", "التقارير").forEachIndexed { i, label ->
                FilterChip(
                    selected = tab == i,
                    onClick = { tab = i },
                    label = { Text(text = label, fontFamily = ElMessiriFamily, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Gold,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        when (tab) {
            0 -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("الكل") + bookmarkCats).forEach { c ->
                        FilterChip(
                            selected = catFilter == c,
                            onClick = { catFilter = c },
                            label = { Text(text = c, fontFamily = ElMessiriFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColors[c] ?: Gold,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val shown = if (catFilter == "الكل") bookmarks else bookmarks.filter { it.third == catFilter }
                if (shown.isEmpty()) {
                    Text(
                        text = "لا فاصل محفوظة بعد. احفظ فاصلة من شيت خدمات الآية بضغطة واحدة.",
                        fontFamily = ElMessiriFamily,
                        fontSize = 13.sp,
                        color = TextSoft,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        itemsIndexed(shown) { _, b ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJump(b.first, b.second) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة " + surahDisplayName(b.first) + " · آية " + arNum(b.second),
                                        fontFamily = ElMessiriFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                    if (b.third.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .background((catColors[b.third] ?: Teal).copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = b.third,
                                                fontFamily = ElMessiriFamily,
                                                fontSize = 11.sp,
                                                color = catColors[b.third] ?: Teal
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "✕",
                                    fontFamily = ElMessiriFamily,
                                    fontSize = 15.sp,
                                    color = TextSoft,
                                    modifier = Modifier
                                        .clickable { UserStore.toggleFavorite(b.first, b.second); tick++ }
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                if (notes.isEmpty()) {
                    Text(
                        text = "لا ملاحظات بعد. افتح أيّة واختر «ملاحظة» من شيت خدمات الآية.",
                        fontFamily = ElMessiriFamily,
                        fontSize = 13.sp,
                        color = TextSoft,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        itemsIndexed(notes) { _, nt ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJump(nt.first, nt.second) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "سورة " + surahDisplayName(nt.first) + " · آية " + arNum(nt.second),
                                    fontFamily = ElMessiriFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Gold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = nt.third,
                                    fontFamily = uiFont(),
                                    fontSize = 13.sp,
                                    color = TextSoft,
                                    maxLines = 3
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                val stats = listOf(
                    "آيات اليوم" to arNum(UserStore.readingToday()),
                    "إجمالي القراءة" to arNum(UserStore.readingTotalAyat()),
                    "السلسلة" to arNum(UserStore.readingStreak()) + " يوم",
                    "المحفوظ" to arNum(UserStore.memorizedCount()) + " آية",
                    "الفواصل" to arNum(bookmarks.size),
                    "الملاحظات" to arNum(notes.size)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stats.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (label, v) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Gold.copy(alpha = 0.06f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = v,
                                            fontFamily = ElMessiriFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Gold
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = label,
                                            fontFamily = ElMessiriFamily,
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
        }
    }
}
