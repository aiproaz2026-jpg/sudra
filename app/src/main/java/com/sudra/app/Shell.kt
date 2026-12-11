@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.sudra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

val mushafBgs = listOf(
    Color(0xFFF7EFE0), Color(0xFFFDFBF4), Color(0xFFF1E4CB), Color(0xFFEFE7D8)
)
val bookmarkCats = listOf("قراءة", "مراجعة", "حفظ", "تدبر")
val catColors = mapOf(
    "قراءة" to Color(0xFF3D7BFF),
    "مراجعة" to Color(0xFF2ED0BE),
    "حفظ" to Color(0xFFE05252),
    "تدبر" to Color(0xFFE4B23E)
)

fun arNum(n: Int): String {
    val d = "٠١٢٣٤٥٦٧٨٩"
    return n.toString().map { d[it - '0'] }.joinToString("")
}

data class PageAyah(val surah: Int, val ayah: Int, val text: String, val juz: Int, val sajda: Boolean)

object MushafIndex {
    var pages: Map<Int, List<PageAyah>> = emptyMap()
    var startPage: Map<Int, Int> = emptyMap()
    var built = false
        private set

    fun build() {
        if (built) return
        val m = HashMap<Int, MutableList<PageAyah>>()
        val sp = HashMap<Int, Int>()
        for (s in QuranData.surahs) {
            for (a in s.ayahs) {
                m.getOrPut(a.page) { ArrayList() }.add(PageAyah(s.num, a.nInSurah, a.text, a.juz, a.sajda))
            }
            s.ayahs.firstOrNull()?.let { sp[s.num] = it.page }
        }
        pages = m
        startPage = sp
        built = true
    }

    fun maxPage(): Int = pages.keys.maxOrNull() ?: 604
}

@Composable
fun SudraShell() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val stack = remember { mutableStateListOf<Screen>() }
        var tab by remember { mutableStateOf(0) }
        var showSettings by remember { mutableStateOf(false) }
        var showMine by remember { mutableStateOf(false) }
        BackHandler(enabled = stack.isNotEmpty()) { stack.removeAt(stack.size - 1) }
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                if (stack.isEmpty()) {
                    NavigationBar(containerColor = NavyCard, tonalElevation = 0.dp) {
                        val labels = listOf("المصحف", "البحث", "التلاوة", "الكتب", "المزيد")
                        val icons = listOf(Icons.Filled.MenuBook, Icons.Filled.Search, Icons.Filled.Headphones, Icons.Filled.LibraryBooks, Icons.Filled.MoreHoriz)
                        labels.forEachIndexed { i, label ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(icons[i], contentDescription = label, tint = if (tab == i) Gold else TextSoft) },
                                label = { Text(label, fontFamily = uiFont(), fontSize = 11.sp, color = if (tab == i) Gold else TextSoft) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = Navy)
                            )
                        }
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                if (stack.isEmpty()) {
                    when (tab) {
                        0 -> MushafTab(
                            onOpenSettings = { showSettings = true },
                            onOpenMine = { showMine = true },
                            onOpenReader = { s, a -> stack.add(Screen.Reader(s, a)) },
                            onOpenList = { stack.add(Screen.QuranList) },
                            onOpenWird = { stack.add(Screen.Wird) }
                        )
                        1 -> SearchScreen(onOpen = { s, a -> stack.add(Screen.Reader(s, a)) }, onBack = { tab = 0 }, onOpenHadith = { key, no -> stack.add(Screen.HadithList(key, no)) }, onOpenStory = { id -> stack.add(Screen.StoryReader(id)) })
                        2 -> RecitationTab(onOpenMushaf = { tab = 0 })
                        3 -> TafsirTab()
                        else -> MoreTab(
                            onOpenHadith = { stack.add(Screen.HadithCollections) },
                            onOpenStories = { stack.add(Screen.Stories) },
                            onOpenFav = { stack.add(Screen.Favorites) },
                            onSettings = { showSettings = true },
                            onOpenPrayer = { stack.add(Screen.PrayerTimes) },
                            onOpenTasbih = { stack.add(Screen.Tasbih) },
                            onOpenAdhkar = { stack.add(Screen.AdhkarHome) },
                            onOpenRamadan = { stack.add(Screen.Ramadan) },
                            onOpenAsbab = { stack.add(Screen.AsbabHome) },
                            onOpenSajda = { stack.add(Screen.Sajda) },
                            onOpenMemorize = { stack.add(Screen.MemorizeHome) },
                            onOpenKhatma = { stack.add(Screen.Khatma) },
                            onOpenQiraat = { stack.add(Screen.QiraatHome) },
                            onOpenMut = { stack.add(Screen.MutHome) },
                            onOpenMishkat = { stack.add(Screen.Mishkat) },
                            onOpenLibrary = { stack.add(Screen.Library) },
                            onOpenAsma = { stack.add(Screen.Asma) },
                            onOpenTopics = { stack.add(Screen.Topics) },
                            onOpenDuas = { stack.add(Screen.Duas) },
                            onOpenRuqya = { stack.add(Screen.Ruqya) },
                            onOpenQuiz = { stack.add(Screen.Quiz) },
                            onOpenWird = { stack.add(Screen.Wird) },
                            onOpenReadingLog = { stack.add(Screen.ReadingLog) },
                            onOpenAbout = { stack.add(Screen.About) },
                            onOpenMine = { showMine = true }
                        )
                    }
                } else {
                    when (val cur = stack.last()) {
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
                            onOpenHadith = { key, no -> stack.add(Screen.HadithList(key, no)) }
                        )
                        Screen.Favorites -> FavoritesScreen(
                            onOpen = { s, a -> stack.add(Screen.Reader(s, a)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.Reader -> SurahReaderScreen(
                            surahNum = cur.surah,
                            initialAyah = cur.ayah,
                            onBack = { stack.removeAt(stack.size - 1) },
                            onOpenQiraat = { su, ay -> stack.add(Screen.QiraatAyah(su, ay)) }
                        )
                        Screen.HadithCollections -> HadithCollectionsScreen(
                            onOpen = { key -> stack.add(Screen.HadithList(key)) },
                            onOpenSearch = { stack.add(Screen.HadithSearch) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.HadithList -> HadithListScreen(
                            collectionKey = cur.collectionKey,
                            initialHadith = cur.hadithNo,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.HadithSearch -> HadithSearchScreen(
                            onOpen = { key, no -> stack.add(Screen.HadithList(key, no)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Stories -> StoriesScreen(
                            onOpen = { id -> stack.add(Screen.StoryReader(id)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.StoryReader -> StoryScreen(
                            storyId = cur.storyId,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.PrayerTimes -> PrayerTimesScreen(
                            onOpenQibla = { stack.add(Screen.Qibla) },
                            onOpenMonth = { stack.add(Screen.PrayerMonth) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.PrayerMonth -> PrayerMonthScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Qibla -> QiblaScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Tasbih -> TasbihScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.AdhkarHome -> AdhkarHomeScreen(
                            onOpen = { key -> stack.add(Screen.AdhkarList(key)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.AdhkarList -> AdhkarListScreen(
                            key = cur.key,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Ramadan -> RamadanScreen(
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
                        is Screen.AsbabList -> AsbabListScreen(
                            surahNum = cur.surah,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.QiraatHome -> QiraatHomeScreen(
                            onOpen = { s -> stack.add(Screen.QiraatList(s)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Asma -> AsmaScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Topics -> TopicsScreen(
                            onOpenDetail = { i -> stack.add(Screen.TopicDetail(i)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.TopicDetail -> TopicDetailScreen(
                            topicIdx = cur.idx,
                            onOpen = { s, a -> stack.add(Screen.Reader(s, a)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.QiraatAyah -> QiraatAyahScreen(
                            surahNum = cur.surah,
                            ayahNum = cur.ayah,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.MutHome -> MutHomeScreen(
                            onOpen = { su -> stack.add(Screen.MutList(su)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.MutList -> MutListScreen(
                            surahNum = cur.surah,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Mishkat -> MishkatHomeScreen(
                            onOpen = { i -> stack.add(Screen.MishkatTopic(i)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.MishkatTopic -> MishkatTopicScreen(
                            idx = cur.idx,
                            onOpenAyah = { su, ay -> stack.add(Screen.Reader(su, ay)) },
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
                            bookIdx = cur.bookIdx,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.QiraatList -> QiraatListScreen(
                            surahNum = cur.surah,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.ReadingLog -> ReadingLogScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Khatma -> KhatmaHomeScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Wird -> WirdHomeScreen(
                            onOpen = { su, ay -> stack.add(Screen.Reader(su, ay)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.About -> AboutScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Sajda -> SajdaScreen(
                            onOpen = { su, ay -> stack.add(Screen.Reader(su, ay)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Duas -> DuasHomeScreen(
                            onOpen = { id -> stack.add(Screen.DuaDetail(id)) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.DuaDetail -> DuaScreen(
                            duaId = cur.id,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Ruqya -> RuqyaHomeScreen(
                            onOpenSection = { idx -> stack.add(Screen.RuqyaSection(idx)) },
                            onOpenDuas = { stack.add(Screen.RuqyaDuas) },
                            onOpenMethod = { stack.add(Screen.RuqyaMethod) },
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        is Screen.RuqyaSection -> RuqyaSectionScreen(
                            idx = cur.idx,
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.RuqyaDuas -> RuqyaDuasScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.RuqyaMethod -> RuqyaMethodScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        Screen.Quiz -> QuizScreen(
                            onBack = { stack.removeAt(stack.size - 1) }
                        )
                        else -> {}
                    }
                }
                if (showSettings) MushafSettingsSheet(onClose = { showSettings = false })
                if (showMine) MineSheet(onClose = { showMine = false }, onOpenAyah = { s, a ->
                    showMine = false
                    stack.add(Screen.Reader(s, a))
                })
            }
        }
    }
}

@Composable
fun OrnamentPill(text: String, fg: Color, orn: Color, small: Boolean = false) {
    Row(
        Modifier
            .border(1.dp, orn.copy(alpha = 0.55f), RoundedCornerShape(50))
            .background(orn.copy(alpha = 0.07f), RoundedCornerShape(50))
            .padding(horizontal = if (small) 10.dp else 16.dp, vertical = if (small) 4.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("۞", color = orn, fontSize = if (small) 11.sp else 14.sp)
        Spacer(Modifier.width(7.dp))
        Text(text, color = fg, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = if (small) 11.sp else 14.sp)
        Spacer(Modifier.width(7.dp))
        Text("۞", color = orn, fontSize = if (small) 11.sp else 14.sp)
    }
}

@Composable
fun MushafTab(
    onOpenSettings: () -> Unit,
    onOpenMine: () -> Unit,
    onOpenReader: (Int, Int) -> Unit,
    onOpenList: () -> Unit,
    onOpenWird: () -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { MushafIndex.build() }
    if (!MushafIndex.built) { LoadingScreen("جاري تجهيز المصحف…"); return }
    var servicesAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var transAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var tafsirAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showIndex by remember { mutableStateOf(false) }
    var night by remember { mutableStateOf(UserStore.mushafNight) }
    val bg = if (night) Color(0xFF0E1B2E) else mushafBgs[UserStore.mushafBg.coerceIn(0, 3)]
    val fg = if (night) Color(0xFFEAE2D0) else Color(0xFF2B2116)
    val orn = if (night) Gold else Color(0xFF2E7D5B)
    val pagerState = rememberPagerState(initialPage = (UserStore.lastPage - 1).coerceIn(0, MushafIndex.maxPage() - 1), pageCount = { MushafIndex.maxPage() })
    val scope = rememberCoroutineScope()
    LaunchedEffect(pagerState.currentPage) {
        if (!UserStore.mushafVertical) UserStore.lastPage = pagerState.currentPage + 1
    }
    Column(Modifier.fillMaxSize().background(bg)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBtnCircle(Icons.Filled.List, "الفهرس", orn, fg) { showIndex = true }
            IconBtnCircle(Icons.Filled.Flag, "وردي", orn, fg) { onOpenWird() }
            IconBtnCircle(Icons.Filled.Bookmarks, "ملفائي", orn, fg) { onOpenMine() }
            IconBtnCircle(Icons.Filled.Settings, "الإعدادات", orn, fg) { onOpenSettings() }
        }
        val curPage = if (UserStore.mushafVertical) UserStore.lastPage else pagerState.currentPage + 1
        val pageAyat = MushafIndex.pages[curPage] ?: emptyList()
        val surahsHere = pageAyat.map { it.surah }.distinct()
        val firstSurahName = QuranData.surahByNum[surahsHere.firstOrNull() ?: 1]?.name ?: ""
        val label = if (surahsHere.size > 1) "سورة $firstSurahName · ${surahsHere.size} سور" else "سورة $firstSurahName"
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrnamentPill(label, fg, orn, small = true)
            val fa = pageAyat.firstOrNull()
            val faMeta = fa?.let { QuranData.surahByNum[it.surah]?.ayahs?.getOrNull(it.ayah - 1) }
            var info = "الجزء ${arNum(fa?.juz ?: 1)} · صفحة ${arNum(curPage)}"
            if (faMeta != null) {
                val jStart = QuranData.surahs.filter { it.ayahs.first().juz == faMeta.juz }.minOf { it.ayahs.first().nInQuran }
                val jEnd = QuranData.surahs.filter { it.ayahs.first().juz == faMeta.juz }.maxOf { it.ayahs.last().nInQuran }
                val frac = (faMeta.nInQuran - jStart).toFloat() / (jEnd - jStart + 1).toFloat()
                val hizb = ((faMeta.juz - 1) * 8) + (frac * 8).toInt() + 1
                val rub = ((hizb - 1) % 4) + 1
                info = "الجزء ${arNum(faMeta.juz)} · الحزب ${arNum(hizb)} · الربع ${arNum(rub)} · صفحة ${arNum(curPage)}"
            }
            Text(info, color = if (night) TextSoft else Color(0xFF6B5B3E), fontFamily = uiFont(), fontSize = 10.sp, maxLines = 1)
        }
        if (UserStore.mushafVertical) {
            LazyColumn(Modifier.weight(1f)) {
                items((1..MushafIndex.maxPage()).toList()) { p ->
                    PageBlock(p, fg, orn, UserStore.mushafByAyah, UserStore.fontSp) { s, a -> servicesAyah = s to a }
                    HorizontalDivider(color = orn.copy(alpha = 0.25f), thickness = 1.dp)
                }
            }
        } else {
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { p ->
                Column {
                    PageBlock(p + 1, fg, orn, UserStore.mushafByAyah, UserStore.fontSp) { s, a -> servicesAyah = s to a }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.Center) {
            OrnamentPill("صفحة ${arNum(curPage)}", fg, orn, small = true)
        }
    }
    if (showIndex) {
        ModalBottomSheet(onDismissRequest = { showIndex = false }, containerColor = NavyCard) {
            Text("الفهرس", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Gold, modifier = Modifier.padding(horizontal = 20.dp))
            LazyColumn(Modifier.padding(bottom = 24.dp)) {
                items(QuranData.surahs) { s ->
                    val p = MushafIndex.startPage[s.num] ?: 1
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            showIndex = false
                            if (!UserStore.mushafVertical) {
                                UserStore.lastPage = p
                                scope.launch { pagerState.scrollToPage(p - 1) }
                            }
                        }.padding(horizontal = 20.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${arNum(s.num)}", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp))
                        Text("سورة ${s.name}", color = Color.White, fontFamily = ElMessiriFamily, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("صفحة ${arNum(p)}", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                    }
                }
            }
        }
    }
    servicesAyah?.let { (s, a) ->
        AyahServicesSheet(s, a, onClose = { servicesAyah = null }, onShowTafsir = {
            servicesAyah = null
            tafsirAyah = s to a
        }, onShowTranslation = {
            servicesAyah = null
            transAyah = s to a
        }, onOpenReader = onOpenReader)
    }
    transAyah?.let { (s, a) ->
        AyahTranslationSheet(s, a, onClose = { transAyah = null })
    }
    tafsirAyah?.let { (s, a) ->
        AyahTafsirSheet(s, a, onClose = { tafsirAyah = null })
    }
}

@Composable
fun IconBtnCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, orn: Color, fg: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .border(1.dp, orn.copy(alpha = 0.45f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = fg, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun SurahBanner(num: Int, fg: Color, orn: Color) {
    val s = QuranData.surahByNum[num] ?: return
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("۞", color = orn, fontFamily = QuranFamily, fontSize = 15.sp)
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.dp, orn.copy(alpha = 0.55f)),
            color = orn.copy(alpha = 0.08f)
        ) {
            Text(
                "سورة ${s.name} · ${if (s.meccan) "مكية" else "مدنية"}",
                color = fg,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text("۞", color = orn, fontFamily = QuranFamily, fontSize = 15.sp)
    }
}

@Composable
fun PageBlock(page: Int, fg: Color, orn: Color, byAyah: Boolean, sizeSp: Int, onTapAyah: (Int, Int) -> Unit) {
    val ayat = MushafIndex.pages[page] ?: return
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        if (byAyah) {
            ayat.forEach { ay ->
                Surface(
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, orn.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onTapAyah(ay.surah, ay.ayah) }
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).background(orn.copy(alpha = 0.14f), CircleShape).border(1.dp, orn.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text(arNum(ay.ayah), color = orn, fontFamily = uiFont(), fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(10.dp))
                        Text(ay.text, color = fg, fontFamily = ayahFont(), fontSize = sizeSp.sp, lineHeight = (sizeSp * 1.7).sp)
                    }
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                var lastS = 0
                ayat.forEach { ay ->
                    if (ay.surah != lastS) {
                        lastS = ay.surah
                        val s = QuranData.surahByNum[lastS]
                        if (s != null && s.ayahs.first().nInSurah == ay.ayah) {
                            SurahBanner(lastS, fg, orn)
                            if (lastS != 1 && lastS != 9) {
                                Text(
                                    "۞ بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۞",
                                    color = orn, fontFamily = ayahFont(), fontSize = (sizeSp * 0.9).sp,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Row(
                        Modifier.clickable { onTapAyah(ay.surah, ay.ayah) }.padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(ay.text, color = fg, fontFamily = ayahFont(), fontSize = sizeSp.sp, lineHeight = (sizeSp * 2).sp, textAlign = TextAlign.Right)
                        Spacer(Modifier.width(3.dp))
                        Text("﴿${arNum(ay.ayah)}﴾", color = orn, fontFamily = ayahFont(), fontSize = (sizeSp * 0.72).sp)
                        Spacer(Modifier.width(5.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AyahServicesSheet(surah: Int, ayah: Int, onClose: () -> Unit, onShowTafsir: () -> Unit, onShowTranslation: () -> Unit = {}, onOpenReader: (Int, Int) -> Unit) {
    val context = LocalContext.current
    val s = QuranData.surahByNum[surah] ?: return
    val ay = s.ayahs.getOrNull(ayah - 1) ?: return
    var noteOpen by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf(UserStore.getNote(surah, ayah)) }
    var catTick by remember { mutableStateOf(0) }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = NavyCard) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("خدمات الآية", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(4.dp))
            Text("سورة ${s.name} · الآية ${arNum(ayah)}", fontFamily = uiFont(), fontSize = 13.sp, color = TextSoft, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(12.dp))
            Surface(color = Navy, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpenReader(surah, ayah) }) {
                Text(ay.text + " ﴿${arNum(ayah)}﴾", color = Color(0xFFEAE2D0), fontFamily = ayahFont(), fontSize = 19.sp, lineHeight = 36.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(14.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                bookmarkCats.forEach { cat ->
                    val on = UserStore.bookmarkCat(surah, ayah) == cat
                    Surface(
                        color = if (on) catColors[cat] ?: Gold else Navy,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, catColors[cat] ?: Gold),
                        modifier = Modifier.weight(1f).clickable {
                            UserStore.setBookmarkCat(surah, ayah, if (on) "" else cat)
                            catTick++
                        }
                    ) {
                        Text(cat, color = if (on) Color.White else (catColors[cat] ?: Gold), fontFamily = uiFont(), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val actions = listOf(
                Triple("استماع الآية", Icons.Filled.PlayArrow) {
                    SudraPlayer.currentSurah = surah
                    SudraPlayer.currentAyah = ayah
                    val folder = SudraReciters.all[UserStore.reciter.coerceIn(0, SudraReciters.all.size - 1)].folder
                    val url = SudraReciters.ayahUrl(SudraReciters.reciterIdx(), surah, ayah, SudraReciters.globalNo(surah, ayah))
                    SudraPlayer.play(url) { SudraPlayer.currentAyah = 0 }
                    Toast.makeText(context, "جاري تشغيل تلاوة الآية", Toast.LENGTH_SHORT).show()
                },
                Triple("استماع السورة", Icons.Filled.QueueMusic) {
                    SudraSurahPlayer.start(surah, ayah)
                    Toast.makeText(context, "جاري تشغيل السورة من الآية ${arNum(ayah)}", Toast.LENGTH_SHORT).show()
                },
                Triple("تفسير الآية", Icons.Filled.MenuBook) { onShowTafsir() },
                Triple("نسخ الآية", Icons.Filled.ContentCopy) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("ayah", ay.text))
                    Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                },
                Triple("مشاركة الآية", Icons.Filled.Share) {
                    val send = Intent(Intent.ACTION_SEND)
                    send.type = "text/plain"
                    send.putExtra(Intent.EXTRA_TEXT, "﴿${ay.text}﴾\n[سورة ${s.name}: ${ayah}]")
                    context.startActivity(Intent.createChooser(send, "مشاركة الآية"))
                },
                Triple("ملاحظة", Icons.Filled.Edit) { noteText = UserStore.getNote(surah, ayah); noteOpen = true },
                Triple("ترجمة الآية", Icons.Filled.Translate) { onShowTranslation() },
                Triple("صورة الآية", Icons.Filled.Image) {
                    Toast.makeText(context, "جاري تجهيز صورة الآية…", Toast.LENGTH_SHORT).show()
                    Thread {
                        try {
                            val f = AyahImageCard.render(context, ay.text, s.name, ayah)
                            val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
                            val send = Intent(Intent.ACTION_SEND)
                            send.type = "image/png"
                            send.putExtra(Intent.EXTRA_STREAM, uri)
                            send.putExtra(Intent.EXTRA_TEXT, "﴿${ay.text}﴾\n[سورة ${s.name}: ${ayah}]")
                            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            context.startActivity(Intent.createChooser(send, "مشاركة صورة الآية"))
                        } catch (_: Exception) {
                            Toast.makeText(context, "تعذر تجهيز الصورة", Toast.LENGTH_SHORT).show()
                        }
                    }.start()
                }
            )
            actions.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (label, icon, action) ->
                        Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).clickable { action() }) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = label, tint = Gold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(5.dp))
                                Text(label, color = Color.White, fontFamily = uiFont(), fontSize = 11.sp)
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    if (noteOpen) {
        AlertDialog(
            onDismissRequest = { noteOpen = false },
            containerColor = NavyCard,
            title = { Text("ملاحظة على الآية", fontFamily = ElMessiriFamily, color = Gold) },
            text = {
                OutlinedTextField(value = noteText, onValueChange = { noteText = it }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = TextSoft, focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            },
            confirmButton = {
                TextButton(onClick = { UserStore.setNote(surah, ayah, noteText); noteOpen = false }) { Text("حفظ", color = Gold, fontFamily = uiFont()) }
            },
            dismissButton = {
                TextButton(onClick = { noteOpen = false }) { Text("إلغاء", color = TextSoft, fontFamily = uiFont()) }
            }
        )
    }
}

@Composable
fun MushafSettingsSheet(onClose: () -> Unit) {
    var night by remember { mutableStateOf(UserStore.mushafNight) }
    var bgIdx by remember { mutableStateOf(UserStore.mushafBg) }
    var byAyah by remember { mutableStateOf(UserStore.mushafByAyah) }
    var vertical by remember { mutableStateOf(UserStore.mushafVertical) }
    var fontSp by remember { mutableStateOf(UserStore.fontSp) }
    var ayahNotif by remember { mutableStateOf(UserStore.dailyAyahOn) }
    var tSel by remember { mutableStateOf(UserStore.dailyAyahHour * 60 + UserStore.dailyAyahMinute) }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = NavyCard) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 30.dp)) {
            Text("إعدادات المصحف", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("الوضع الليلي", color = Color.White, fontFamily = uiFont(), fontSize = 15.sp, modifier = Modifier.weight(1f))
                Switch(checked = night, onCheckedChange = { night = it; UserStore.mushafNight = it }, colors = SwitchDefaults.colors(checkedTrackColor = Gold))
            }
            Spacer(Modifier.height(12.dp))
            Text("لون الخلفية", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                mushafBgs.forEachIndexed { i, c ->
                    Box(
                        Modifier
                            .size(44.dp)
                            .border(if (bgIdx == i && !night) 2.dp else 1.dp, if (bgIdx == i && !night) Gold else TextSoft, CircleShape)
                            .background(c, CircleShape)
                            .clickable { bgIdx = i; UserStore.mushafBg = i; night = false; UserStore.mushafNight = false }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("وضع القراءة", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = !byAyah, onClick = { byAyah = false; UserStore.mushafByAyah = false }, label = { Text("بالمصفحة", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                FilterChip(selected = byAyah, onClick = { byAyah = true; UserStore.mushafByAyah = true }, label = { Text("بالآية", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            }
            Spacer(Modifier.height(14.dp))
            Text("تمرير الصفحة", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = !vertical, onClick = { vertical = false; UserStore.mushafVertical = false }, label = { Text("أفقي", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                FilterChip(selected = vertical, onClick = { vertical = true; UserStore.mushafVertical = true }, label = { Text("رأسي", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            }
            Spacer(Modifier.height(14.dp))
            Spacer(Modifier.height(14.dp))
            Text("خط المصحف", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            var fontIdx by remember { mutableStateOf(UserStore.fontChoice) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("أميري" to 0, "رقعة" to 1, "كوفي" to 2, "كايرو" to 3).forEach { (lbl, v) ->
                    FilterChip(selected = fontIdx == v, onClick = { fontIdx = v; UserStore.fontChoice = v }, label = { Text(lbl, fontFamily = uiFont(), fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("خط الواجهة العامة", color = TextSoft, fontFamily = CairoFamily, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            var uiFontIdx by remember { mutableStateOf(UserStore.uiFontChoice) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("كايرو" to 0, "رقعة" to 1, "كوفي" to 2).forEach { (lbl, v) ->
                    FilterChip(selected = uiFontIdx == v, onClick = { uiFontIdx = v; UserStore.uiFontChoice = v }, label = { Text(lbl, fontFamily = CairoFamily, fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                }
            }
            Text("حجم الخط", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (fontSp > 14) { fontSp -= 2; UserStore.fontSp = fontSp } }) { Icon(Icons.Filled.RemoveCircleOutline, null, tint = Gold) }
                Text("${arNum(fontSp)}", color = Color.White, fontFamily = uiFont(), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                IconButton(onClick = { if (fontSp < 36) { fontSp += 2; UserStore.fontSp = fontSp } }) { Icon(Icons.Filled.AddCircleOutline, null, tint = Gold) }
            }
            Spacer(Modifier.height(14.dp))
            val ctx = LocalContext.current
            val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (!granted) Toast.makeText(ctx, "اسمح بالإشعارات من إعدادات النظام ليصلك إشعار الآية", Toast.LENGTH_SHORT).show()
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("إشعار آية يومية", color = Color.White, fontFamily = uiFont(), fontSize = 15.sp)
                    Text("آية جديدة كل يوم في وقت تختاره", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                }
                Switch(checked = ayahNotif, onCheckedChange = { on ->
                    ayahNotif = on; UserStore.dailyAyahOn = on
                    if (on && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    DailyAyahReminder.reschedule(ctx)
                }, colors = SwitchDefaults.colors(checkedTrackColor = Gold))
            }
            if (ayahNotif) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5 to 0, 6 to 30, 8 to 0, 9 to 30).forEach { (h, m) ->
                        val label = "${arNum(h)}:${if (m == 0) "٠٠" else arNum(m)} ص"
                        FilterChip(selected = tSel == h * 60 + m, onClick = { tSel = h * 60 + m; UserStore.dailyAyahHour = h; UserStore.dailyAyahMinute = m; DailyAyahReminder.reschedule(ctx) }, label = { Text(label, fontFamily = uiFont(), fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            var hadithNotif by remember { mutableStateOf(UserStore.hadithAlerts) }
            var hSel by remember { mutableStateOf(UserStore.hadithHour * 60 + UserStore.hadithMinute) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("إشعار حديث يومي", color = Color.White, fontFamily = uiFont(), fontSize = 15.sp)
                    Text("حديث شريف كل يوم في وقت تختاره", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                }
                Switch(checked = hadithNotif, onCheckedChange = { on ->
                    hadithNotif = on; UserStore.hadithAlerts = on
                    if (on && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    DailyHadithReminder.reschedule(ctx)
                }, colors = SwitchDefaults.colors(checkedTrackColor = Gold))
            }
            if (hadithNotif) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5 to 0, 6 to 30, 8 to 0, 9 to 30).forEach { (h, m) ->
                        val label = "${arNum(h)}:${if (m == 0) "٠٠" else arNum(m)} ص"
                        FilterChip(selected = hSel == h * 60 + m, onClick = { hSel = h * 60 + m; UserStore.hadithHour = h; UserStore.hadithMinute = m; DailyHadithReminder.reschedule(ctx) }, label = { Text(label, fontFamily = uiFont(), fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("نسخ احتياطي للبيانات", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            BackupRow(onImported = { onClose() })
        }
    }
}

@Composable
fun MineSheet(onClose: () -> Unit, onOpenAyah: (Int, Int) -> Unit) {
    val context = LocalContext.current
    var tabIndex by remember { mutableStateOf(0) }
    var filter by remember { mutableStateOf("الكل") }
    var tick by remember { mutableStateOf(0) }
    val bookmarks = remember(tick) {
        UserStore.favorites().mapNotNull { key ->
            val parts = key.split(":")
            val s = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val a = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            Triple(s, a, UserStore.bookmarkCat(s, a))
        }.sortedBy { it.first * 1000 + it.second }
    }
    val notes = remember(tick) {
        (1..114).flatMap { s ->
            val sur = QuranData.surahByNum[s] ?: return@flatMap emptyList()
            (1..sur.ayahs.size).mapNotNull { a ->
                val t = UserStore.getNote(s, a)
                if (t.isNotBlank()) Triple(s, a, t) else null
            }
        }
    }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = NavyCard) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 30.dp)) {
            Text("ملفائي", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = tabIndex == 0, onClick = { tabIndex = 0 }, label = { Text("الفواصل", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                FilterChip(selected = tabIndex == 1, onClick = { tabIndex = 1 }, label = { Text("الملاحظات", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                FilterChip(selected = tabIndex == 2, onClick = { tabIndex = 2 }, label = { Text("التقارير", fontFamily = uiFont()) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
            }
            Spacer(Modifier.height(10.dp))
            if (tabIndex == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("الكل") + bookmarkCats).forEach { cat ->
                        FilterChip(selected = filter == cat, onClick = { filter = cat }, label = { Text(cat, fontFamily = uiFont(), fontSize = 11.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black))
                    }
                }
                Spacer(Modifier.height(8.dp))
                val shown = bookmarks.filter { filter == "الكل" || it.third == filter }
                if (shown.isEmpty()) EmptyMine("لا توجد فواصل بعد · اضغط على أي آية في المصحف")
                LazyColumn(Modifier.height(320.dp)) {
                    items(shown) { (s, a, cat) ->
                        val sur = QuranData.surahByNum[s]
                        val txt = sur?.ayahs?.getOrNull(a - 1)?.text?.take(60) ?: ""
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpenAyah(s, a) }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(10.dp).background(catColors[cat] ?: TextSoft, CircleShape))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("سورة ${sur?.name} · الآية ${arNum(a)}" + (if (cat.isNotBlank()) " · $cat" else ""), color = Color.White, fontFamily = uiFont(), fontSize = 13.sp)
                                Text(txt, color = TextSoft, fontFamily = ayahFont(), fontSize = 14.sp, maxLines = 1)
                            }
                        }
                    }
                }
            } else if (tabIndex == 1) {
                if (notes.isEmpty()) EmptyMine("لا توجد ملاحظات بعد")
                LazyColumn(Modifier.height(320.dp)) {
                    items(notes) { (s, a, t) ->
                        val sur = QuranData.surahByNum[s]
                        Column(Modifier.fillMaxWidth().clickable { onOpenAyah(s, a) }.padding(vertical = 8.dp)) {
                            Text("سورة ${sur?.name} · الآية ${arNum(a)}", color = Gold, fontFamily = uiFont(), fontSize = 12.sp)
                            Text(t, color = Color.White, fontFamily = uiFont(), fontSize = 13.sp, maxLines = 2)
                        }
                        HorizontalDivider(color = Navy, thickness = 1.dp)
                    }
                }
            } else {
                val fmtKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                val cal7 = java.util.Calendar.getInstance()
                val dayAr = java.text.SimpleDateFormat("EEE", java.util.Locale("ar"))
                val last7 = (0..6).reversed().map { i ->
                    val c = (cal7.clone() as java.util.Calendar)
                    c.add(java.util.Calendar.DAY_OF_YEAR, -i)
                    val key = fmtKey.format(c.time)
                    Triple(key, UserStore.readingDayCount(key), dayAr.format(fmtKey.parse(key)!!))
                }
                val maxDay = (last7.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                val best = last7.maxOfOrNull { it.second } ?: 0
                Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("آخر ٧ أيام", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            last7.forEach { (_, count, dow) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    if (count > 0) {
                                        Text(arNum(count), color = Gold, fontFamily = uiFont(), fontSize = 9.sp)
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(((72f * count / maxDay).coerceAtLeast(4f)).dp)
                                            .background(if (count > 0) Gold else Color(0xFF22344E), RoundedCornerShape(6.dp))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(dow, color = TextSoft, fontFamily = uiFont(), fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
                val statRows = listOf(
                    "آيات اليوم" to "${arNum(UserStore.readingToday())} آية",
                    "السلسلة المتتالية" to "${arNum(UserStore.readingStreak())} يوم",
                    "إجمالي الآيات المقروءة" to "${arNum(UserStore.readingTotalAyat())} آية",
                    "الفواصل المحفوظة" to arNum(UserStore.favorites().size),
                    "الملاحظات" to arNum(notes.size),
                    "الحفظ" to "${arNum(UserStore.memorizedCount())} آية في ${arNum(UserStore.surahsInMemorization())} سورة",
                    "أعلى قراءة في آخر ٧ أيام" to "${arNum(best)} آية"
                )
                Column {
                    statRows.forEach { (label, value) ->
                        Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(value, color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
                // تقدم الختمة
                val kj = UserStore.khatmaJuz()
                Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تقدم الختمة", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text(arNum(kj.size) + " / " + arNum(30) + " جزءًا", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF22344E), RoundedCornerShape(4.dp))) {
                            Box(Modifier.fillMaxWidth(kj.size / 30f).height(8.dp).background(Gold, RoundedCornerShape(4.dp)))
                        }
                        if (UserStore.khatmaCount() > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text("ختمات مكتملة: " + arNum(UserStore.khatmaCount()), color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp)
                        }
                    }
                }
                // إحصاءات الشهر
                val fmt30 = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                val cal30 = java.util.Calendar.getInstance()
                cal30.add(java.util.Calendar.DAY_OF_YEAR, -29)
                var total30 = 0
                var active30 = 0
                for (i in 0 until 30) {
                    val key = fmt30.format(cal30.time)
                    val c = UserStore.readingDayCount(key)
                    total30 += c
                    if (c > 0) active30++
                    cal30.add(java.util.Calendar.DAY_OF_YEAR, 1)
                }
                val avg30 = total30 / 30
                val monthRows = listOf(
                    "آيات آخر ٣٠ يومًا" to "${arNum(total30)} آية",
                    "أيام القراءة في الشهر" to "${arNum(active30)} يوم",
                    "متوسط اليوم" to "${arNum(avg30)} آية"
                )
                Column {
                    monthRows.forEach { (label, value) ->
                        Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Text(value, color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
                // توزيع الحفظ على السور
                val memBySurah = (1..114).map { sn -> sn to UserStore.memorizedInSurah(sn) }.filter { it.second > 0 }.sortedByDescending { it.second }.take(3)
                if (memBySurah.isNotEmpty()) {
                    Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("أكثر سورك حفظًا", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            memBySurah.forEach { (sn, cnt) ->
                                val sur = QuranData.surahByNum[sn]
                                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("سورة ${sur?.name ?: ""}", color = Color.White, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Text(arNum(cnt) + " آية", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                FilterChip(
                    selected = false,
                    onClick = {
                        try {
                            val sb = StringBuilder()
                            sb.append("تقرير سُدرة\n")
                            sb.append("آيات اليوم: " + UserStore.readingToday() + "\n")
                            sb.append("السلسلة المتتالية: " + UserStore.readingStreak() + " يوم\n")
                            sb.append("إجمالي الآيات المقروءة: " + UserStore.readingTotalAyat() + "\n")
                            sb.append("آيات آخر ٣٠ يومًا: " + total30 + "\n")
                            sb.append("متوسط اليوم: " + avg30 + " آية\n")
                            sb.append("الفواصل: " + UserStore.favorites().size + "\n")
                            sb.append("الملاحظات: " + notes.size + "\n")
                            sb.append("الآيات المحفوظة: " + UserStore.memorizedCount() + "\n")
                            sb.append("تقدم الختمة: " + kj.size + "/30 جزءًا\n")
                            val done = UserStore.khatmaCount()
                            if (done > 0) sb.append("ختمات مكتملة: " + done + "\n")
                            val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, sb.toString())
                            context.startActivity(Intent.createChooser(intent, "مشاركة التقرير"))
                        } catch (_: Exception) {
                            Toast.makeText(context, "فشل المشاركة", Toast.LENGTH_SHORT).show()
                        }
                    },
                    label = { Text("مشاركة التقرير", fontFamily = uiFont(), fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(containerColor = NavyCard, labelColor = Color(0xFF9DB1C9)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyMine(text: String) {
    Text(text, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp))
}

@Composable
fun MoreTab(onOpenHadith: () -> Unit, onOpenStories: () -> Unit, onOpenFav: () -> Unit, onSettings: () -> Unit, onOpenPrayer: () -> Unit, onOpenTasbih: () -> Unit, onOpenAdhkar: () -> Unit, onOpenRamadan: () -> Unit = {}, onOpenAsbab: () -> Unit = {}, onOpenSajda: () -> Unit = {}, onOpenMemorize: () -> Unit = {},
    onOpenKhatma: () -> Unit = {}, onOpenQiraat: () -> Unit = {}, onOpenMut: () -> Unit = {}, onOpenMishkat: () -> Unit = {}, onOpenLibrary: () -> Unit = {}, onOpenAsma: () -> Unit = {}, onOpenTopics: () -> Unit = {}, onOpenDuas: () -> Unit = {}, onOpenMine: () -> Unit = {}, onOpenWird: () -> Unit = {}, onOpenReadingLog: () -> Unit = {}, onOpenAbout: () -> Unit = {}, onOpenRuqya: () -> Unit = {}, onOpenQuiz: () -> Unit = {}) {
    val context = LocalContext.current
    data class More(val title: String, val sub: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val action: () -> Unit, val soon: Boolean)
    val items = listOf(
        More("الأحاديث", "10 مجموعات صحيحة", Icons.Filled.Article, onOpenHadith, false),
        More("القصص", "قصص القرآن والأنبياء والسيرة", Icons.Filled.AutoStories, onOpenStories, false),
        More("المفضلة", "آياتك المحفوظة", Icons.Filled.Star, onOpenFav, false),
        More("ملفائي", "فواصلك وملاحظاتك وتقاريرك", Icons.Filled.Folder, onOpenMine, false),
        More("مواقيت الصلاة", "المواقيت والقبلة", Icons.Filled.AccessTime, onOpenPrayer, false),
        More("السبحة", "مسبحة إلكترونية", Icons.Filled.Grain, onOpenTasbih, false),
        More("الأذكار", "الصباح والمساء والنوم", Icons.Filled.Spa, onOpenAdhkar, false),
        More("رمضان", "التاريخ الهجري والإمساك والإفطار", Icons.Filled.Event, onOpenRamadan, false),
        More("أسباب النزول", "سبب نزول كل آية", Icons.Filled.History, onOpenAsbab, false),
        More("الحفظ", "وضع الحفظ والمراجعة", Icons.Filled.FitnessCenter, onOpenMemorize, false),
        More("الوردي اليومي", "خطتك اليومية من القرآن والأذكار", Icons.Filled.TaskAlt, onOpenWird, false),
        More("سجل القراءة", "تقدمك وآياتك وسلسلة أيامك", Icons.Filled.Timeline, onOpenReadingLog, false),
        More("ختمة القرآن", "تتبع ختمتك للأجزاء الثلاثين", Icons.Filled.Flag, onOpenKhatma, false),
        More("مواضع السجدة", "آيات السجدة في القرآن", Icons.Filled.Place, onOpenSajda, false),
        More("القراءات العشر", "فرش القراء من النشر", Icons.Filled.RecordVoiceOver, onOpenQiraat, false),
        More("التشابهات", "مواضع التشابه في الآيات", Icons.Filled.CompareArrows, onOpenMut, false),
        More("مشكاة القرآن", "موضوعات القرآن وتقسيمها", Icons.Filled.Lightbulb, onOpenMishkat, false),
        More("مواضع القرآن", "${arNum(TopicsData.refCount)} آية في ${arNum(TopicsData.all.size)} موضوعًا", Icons.Filled.Category, onOpenTopics, false),
        More("مكتبة الكتب", "كل الكتب والمحتوى في مكان واحد", Icons.Filled.MenuBook, onOpenLibrary, false),
        More("أسماء الله الحسنى", "٩٩ اسمًا ومعانيها", Icons.Filled.AutoAwesome, onOpenAsma, false),
        More("الأدعية القرآنية", "٦٤ دعاءً من آيات القرآن", Icons.Filled.Favorite, onOpenDuas, false),
        More("الرقية الشرعية", "آيات الشفاء والأدعية المأثورة", Icons.Filled.Healing, onOpenRuqya, false),
        More("تحدي القرآن", "اختبر معرفتك بآيات وسور القرآن", Icons.Filled.EmojiEvents, onOpenQuiz, false),
        More("الإعدادات", "المصحف والخط والوضع", Icons.Filled.Settings, onSettings, false),
        More("حول سُدرة", "التطوير والمصادر والإصدار", Icons.Filled.Info, onOpenAbout, false)
    )
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("المزيد", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Gold)
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { m ->
                Surface(color = NavyCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.clickable { m.action() }) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Box(Modifier.size(44.dp).background(Gold.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(m.icon, contentDescription = m.title, tint = Gold, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(m.title, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(m.sub, color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp, maxLines = 1)
                        if (m.soon) {
                            Spacer(Modifier.height(4.dp))
                            Text("قريبًا", color = Gold.copy(alpha = 0.8f), fontFamily = uiFont(), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun AyahTranslationSheet(surah: Int, ayah: Int, onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val s = QuranData.surahByNum[surah] ?: return
    var bookIdx by remember { mutableStateOf(0) }
    var loadedTick by remember { mutableStateOf(0) }
    var compareAll by remember { mutableStateOf(false) }
    LaunchedEffect(bookIdx) {
        val book = TranslationsData.books.getOrNull(bookIdx) ?: return@LaunchedEffect
        if (!TranslationsData.isReady(book.key)) TranslationsData.load(context, book.key)
        loadedTick++
    }
    LaunchedEffect(compareAll) {
        if (compareAll) TranslationsData.books.forEach { b -> if (!TranslationsData.isReady(b.key)) TranslationsData.load(context, b.key); loadedTick++ }
    }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = NavyCard) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 30.dp)) {
            Text("ترجمة الآية", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(6.dp))
            Text("سورة ${s.name} · الآية ${arNum(ayah)}", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            Text("﴿${s.ayahs.getOrNull(ayah - 1)?.text ?: ""}﴾", color = Color.White, fontFamily = ayahFont(), fontSize = 17.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("الترجمات", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Surface(color = if (compareAll) Gold else Color.Transparent, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, Gold), modifier = Modifier.clickable { compareAll = !compareAll }) {
                    Text(if (compareAll) "إلغاء المقارنة" else "مقارنة كل الترجمات", color = if (compareAll) Color.Black else Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TranslationsData.books.size) { i ->
                    val book = TranslationsData.books[i]
                    FilterChip(
                        selected = bookIdx == i,
                        onClick = { bookIdx = i },
                        label = { Text(book.label, fontFamily = uiFont(), fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val book = TranslationsData.books.getOrNull(bookIdx)
            val text = book?.let { TranslationsData.get(it.key, surah, ayah - 1) } ?: ""
            if (compareAll) {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    TranslationsData.books.forEach { b ->
                        val t = TranslationsData.get(b.key, surah, ayah - 1)
                        Surface(color = Navy, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(b.label, color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(Modifier.height(4.dp))
                                if (t.isBlank()) Text("جاري التحميل…", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
                                else Text(t, color = Color.White, fontFamily = uiFont(), fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Left)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    IconBtnCircle(Icons.Filled.ContentCopy, "نسخ المقارنة", Gold, Gold) {
                        val sb = StringBuilder("سورة ${s.name}: $ayah\n\n")
                        TranslationsData.books.forEach { b -> sb.append("${b.label}:\n${TranslationsData.get(b.key, surah, ayah - 1)}\n\n") }
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("translations-compare", sb.toString()))
                        Toast.makeText(context, "تم نسخ المقارنة", Toast.LENGTH_SHORT).show()
                    }
                }
                Spacer(Modifier.height(12.dp))
                return@Column
            }
            Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(book?.label ?: "", color = Gold, fontFamily = uiFont(), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    if (text.isBlank()) {
                        Text("جاري التحميل…", color = TextSoft, fontFamily = uiFont(), fontSize = 14.sp)
                    } else {
                        Text(text, color = Color.White, fontFamily = uiFont(), fontSize = 15.sp, lineHeight = 24.sp, textAlign = TextAlign.Left, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBtnCircle(Icons.Filled.ContentCopy, "نسخ الترجمة", Gold, Gold) {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("translation", text))
                            Toast.makeText(context, "تم نسخ الترجمة", Toast.LENGTH_SHORT).show()
                        }
                        IconBtnCircle(Icons.Filled.Share, "مشاركة الترجمة", Gold, Gold) {
                            val send = Intent(Intent.ACTION_SEND)
                            send.type = "text/plain"
                            send.putExtra(Intent.EXTRA_TEXT, "$text\n[سورة ${s.name}: ${ayah}] (${book?.label ?: ""})")
                            context.startActivity(Intent.createChooser(send, "مشاركة الترجمة"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AyahTafsirSheet(surah: Int, ayah: Int, onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val s = QuranData.surahByNum[surah] ?: return
    var bookIdx by remember { mutableStateOf(0) }
    LaunchedEffect(bookIdx) {
        val book = TafsirsData.books.getOrNull(bookIdx) ?: return@LaunchedEffect
        if (!TafsirsData.isReady(book.second)) TafsirsData.load(context, book.second)
    }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = NavyCard) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 30.dp)) {
            Text("تفسير الآية", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Gold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(6.dp))
            Text("سورة ${s.name} · الآية ${arNum(ayah)}", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            Text("﴿${s.ayahs.getOrNull(ayah - 1)?.text ?: ""}﴾", color = Color.White, fontFamily = ayahFont(), fontSize = 17.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الكتب", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("${TafsirsData.books.size} كتب", color = Gold, fontFamily = uiFont(), fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TafsirsData.books.size) { i ->
                    val book = TafsirsData.books[i]
                    FilterChip(
                        selected = bookIdx == i,
                        onClick = { bookIdx = i },
                        label = { Text(book.first, fontFamily = uiFont(), fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val book = TafsirsData.books.getOrNull(bookIdx)
            val text = book?.let { TafsirsData.get(it.second, surah, ayah - 1) } ?: ""
            Surface(color = Navy, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(book?.first ?: "", color = Gold, fontFamily = uiFont(), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    if (text.isBlank()) {
                        Text("جاري التحميل…", color = TextSoft, fontFamily = uiFont(), fontSize = 14.sp)
                    } else {
                        Text(text, color = Color.White, fontFamily = uiFont(), fontSize = 15.sp, lineHeight = 26.sp, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBtnCircle(Icons.Filled.ContentCopy, "نسخ التفسير", Gold, Gold) {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("tafsir", text))
                            Toast.makeText(context, "تم نسخ التفسير", Toast.LENGTH_SHORT).show()
                        }
                        IconBtnCircle(Icons.Filled.Share, "مشاركة التفسير", Gold, Gold) {
                            val send = Intent(Intent.ACTION_SEND)
                            send.type = "text/plain"
                            send.putExtra(Intent.EXTRA_TEXT, "﴿${s.ayahs.getOrNull(ayah - 1)?.text ?: ""}﴾\n\nتفسير ${book?.first ?: ""}:\n$text\n[سورة ${s.name}: ${ayah}]")
                            context.startActivity(Intent.createChooser(send, "مشاركة التفسير"))
                        }
                    }
                }
            }
        }
    }
}
