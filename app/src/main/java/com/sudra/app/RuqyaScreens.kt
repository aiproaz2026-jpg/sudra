package com.sudra.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** بيانات الرقية الشرعية: الآيات القرآنية، الأدعية المأثورة من الصحيحين، وطريقة الرقية. */
object RuqyaData {
    data class AyahRef(val s: Int, val a1: Int, val a2: Int)
    data class RuqyaSection(
        val idx: Int,
        val title: String,
        val sub: String,
        val note: String,
        val refs: List<AyahRef>
    )

    data class RuqyaDua(val text: String, val source: String)

    val sections: List<RuqyaSection> = listOf(
        RuqyaSection(
            0, "سورة الفاتحة", "٧ آيات", "أصل رقية المسلمين", listOf(AyahRef(1, 1, 7))
        ),
        RuqyaSection(
            1, "آية الكرسي", "البقرة ٢٥٥", "أعظم آية في القرآن", listOf(AyahRef(2, 255, 255))
        ),
        RuqyaSection(
            2, "خواتيم سورة البقرة", "آيتان", "٢٨٥–٢٨٦", listOf(AyahRef(2, 285, 286))
        ),
        RuqyaSection(
            3, "آيات إبطال السحر", "٣ مواضع", "الأعراف · يونس · طه",
            listOf(
                AyahRef(7, 117, 122),
                AyahRef(10, 81, 82),
                AyahRef(20, 69, 69)
            )
        ),
        RuqyaSection(
            4, "آيات الشفاء", "٥ آيات", "شِفاء القرآن بـإذن الله",
            listOf(
                AyahRef(9, 14, 14),
                AyahRef(10, 57, 57),
                AyahRef(16, 69, 69),
                AyahRef(17, 82, 82),
                AyahRef(26, 80, 80)
            )
        ),
        RuqyaSection(
            5, "المعوذتان والإخلاص", "١٥ آية", "سور الحماية الثلاث",
            listOf(
                AyahRef(112, 1, 4),
                AyahRef(113, 1, 5),
                AyahRef(114, 1, 6)
            )
        )
    )

    val duas: List<RuqyaDua> = listOf(
        RuqyaDua(
            "أَمْسَحِ الْبَأْسَ، رَبَّ النَّاسِ، بِيَدِكَ الشِّفَاءُ، لَا كَاشِفَ لَهُ إِلَّا أَنْتَ",
            "رواه مسلم: دعا به جبريل للنبي ﷺ مع النفخ ثلاثًا"
        ),
        RuqyaDua(
            "بِسْمِ اللَّهِ أَرْقِيكَ مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللَّهُ يَشْفِيكَ، بِسْمِ اللَّهِ أَرْقِيكَ",
            "رواه مسلم: رقية عائشة رضي الله عنها للنبي ﷺ قبل نومه"
        ),
        RuqyaDua(
            "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِ أَنْتَ الشَّافِي، لَا شَافِيَ إِلَّا أَنْتَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "رواه البخاري: رقية النبي ﷺ للأعرابي في الصحراء"
        ),
        RuqyaDua(
            "أَعُوذُ بِعِزَّةِ اللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ",
            "رواه مسلم: قالها عيس بن عبد الله لجنته مع النفخ سبعًا"
        ),
        RuqyaDua(
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "رواه أبو داود والترمذي: يُقال ثلاثًا صباحًا ومساءً، تحرس من كل بلاء"
        ),
        RuqyaDua(
            "اللَّهُمَّ رَبَّ جِبْرِيلَ وَمِيكَائِيلَ وَإِسْرَافِيلَ، فَاطِرَ السَّمَوَاتِ وَالْأَرْضِ، عَالِمَ الْغَيْبِ وَالشَّهَادَةِ، أَنْتَ تَحْكُمُ بَيْنَ عِبَادِكَ فِي مَا كَانُوا فِيهِ يَخْتَلِفُونَ، اهْدِنِي لِمَا اخْتُلِفَ فِيهِ مِنَ الْحَقِّ بِإِذْنِكَ، إِنَّكَ تَهْدِي مَنْ تَشَاءُ إِلَى صِرَاطٍ مُسْتَقِيمٍ",
            "رواه مسلم: كان النبي ﷺ يدعو به عند الأرق"
        ),
        RuqyaDua(
            "بِسْمِ اللَّهِ، تُرْبَةُ أَرْضِنَا، بِرِيقَةِ بَعْضِنَا، لِيَشْفَى سَقِيمُنَا، بِإِذْنِ رَبِّنَا",
            "رواه البخاري: كلماته التي رقى بها ربًّا من أصحاب الصحراويين"
        )
    )

    val method: List<String> = listOf(
        "اجعل نيّتك صادقة وتوّكل على الله، فالشافي هو الله وحده، والرقيّ مجرّد سبب سأله النبي ﷺ وأمرنا به.",
        "اقرأ آيات الرقية على المريض أو على الموضع المؤلم مع النفخ، ويمكن للمريض أن يقرأ على نفسه وهو أحقّ منهما.",
        "كرّر كل آية أو دعاء سبع مرات عند الإمكان، واجعل قلبك حاضرًا يفهم المعنى فالرقية إيمان ودعاء لا ألقاء كلمات.",
        "استمرّ يوميًا حتى يزول البلاء ولا تَقْطَع، فقد تحتاج الرقية أيامًا وهي تُظهر أثرها بالتدرّج.",
        "خُذ بالعلاج الطبي مع الرقية: قال النبي ﷺ «تداووا عباد الله»، فالرقية رفيق للعلاج لا بديل عنه.",
        "ابتعد عمّا ينافس الشرع: التمائم المشركة، والكهانة والعرّافين، والرموز المجهولة المصدر، فهي أمرٌ لا رقية."
    )
}

@Composable
fun RuqyaHomeScreen(
    onOpenSection: (Int) -> Unit,
    onOpenDuas: () -> Unit,
    onOpenMethod: () -> Unit,
    onBack: () -> Unit
) {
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
                text = "الرقية الشرعية",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Gold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "آيات الشفاء والأدعية المأثورة عن النبي ﷺ، من القرآن والصحيحين، مع التلاوة",
            fontFamily = uiFont(),
            fontSize = 12.sp,
            color = TextSoft
        )
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "آيات الرقية",
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .height(1.dp)
                            .weight(1f)
                            .background(Gold.copy(alpha = 0.25f))
                    )
                }
            }
            items(RuqyaData.sections, key = { it.idx }) { sec ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .clickable { onOpenSection(sec.idx) }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AyahMedallion(n = sec.idx + 1, color = Gold, numberSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sec.title,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = sec.sub,
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Color(0xFF7A8AA5)
                            )
                        }
                        Text(
                            text = "‹",
                            fontFamily = uiFont(),
                            fontSize = 22.sp,
                            color = Gold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = sec.note,
                        fontFamily = uiFont(),
                        fontSize = 12.sp,
                        color = TextSoft
                    )
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "الأدعية المأثورة",
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .height(1.dp)
                            .weight(1f)
                            .background(Gold.copy(alpha = 0.25f))
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .clickable { onOpenDuas() }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AyahMedallion(n = RuqyaData.duas.size, color = Gold, numberSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أدعية الرقية من السنة",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${RuqyaData.duas.size} دعاءً ثابتًا من الصحيحين",
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Color(0xFF7A8AA5)
                            )
                        }
                        Text(
                            text = "‹",
                            fontFamily = uiFont(),
                            fontSize = 22.sp,
                            color = Gold
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .clickable { onOpenMethod() }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AyahMedallion(n = RuqyaData.method.size, color = Gold, numberSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "طريقة الرقية",
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "الآداب والخطوات والحدود الشرعية",
                                fontFamily = uiFont(),
                                fontSize = 11.sp,
                                color = Color(0xFF7A8AA5)
                            )
                        }
                        Text(
                            text = "‹",
                            fontFamily = uiFont(),
                            fontSize = 22.sp,
                            color = Gold
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

/** مشغّل آيات قسم رقية بالتتابع عبر SudraPlayer. */
object RuqyaAudio {
    var playingSection: Int by mutableIntStateOf(-1)
    var playingAyah: Int by mutableIntStateOf(0)
    var pulse: Int by mutableIntStateOf(0)

    fun stop() {
        SudraPlayer.stop()
        playingSection = -1
        playingAyah = 0
        pulse++
    }

    fun playSection(section: RuqyaData.RuqyaSection) {
        if (playingSection == section.idx) { stop(); return }
        stop()
        val ayat = section.refs.flatMap { r -> (r.a1..r.a2).map { r.s to it } }
        if (ayat.isEmpty()) return
        playingSection = section.idx
        playingAyah = ayat[0].second
        val folder = SudraReciters.all[UserStore.reciter.coerceIn(0, SudraReciters.all.size - 1)].folder
        fun playAt(i: Int) {
            if (i >= ayat.size) { stop(); return }
            val (s, a) = ayat[i]
            playingAyah = a
            SudraPlayer.play(SudraReciters.ayahUrl(SudraReciters.reciterIdx(), s, a, SudraReciters.globalNo(s, a))) {
                pulse++
                playAt(i + 1)
            }
        }
        playAt(0)
    }
}

@Composable
fun RuqyaSectionScreen(idx: Int, onBack: () -> Unit) {
    val section = RuqyaData.sections.getOrNull(idx) ?: run { Text("غير موجود", color = Color.White); return }
    BackHandler { RuqyaAudio.stop(); onBack() }
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val playing = RuqyaAudio.playingSection == idx && RuqyaAudio.pulse >= 0
    val ready = QuranData.ready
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
                        .clickable { RuqyaAudio.stop(); onBack() }
                        .padding(end = 12.dp)
                )
                Text(
                    text = section.title,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Gold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (playing) Color(0xFF2E425F) else Gold.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clickable { RuqyaAudio.playSection(section) }
                ) {
                    Text(
                        text = if (playing) "إيقاف التلاوة" else "تشغيل التلاوة",
                        fontFamily = uiFont(),
                        fontSize = 13.sp,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clickable {
                            clipboard.setText(AnnotatedString(ayatText(section)))
                            copied = true
                        }
                ) {
                    Text(
                        text = if (copied) "نُسخ" else "نسخ النص",
                        fontFamily = uiFont(),
                        fontSize = 13.sp,
                        color = TextSoft,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = section.note,
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = TextSoft,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!ready) {
                item {
                    Text(
                        text = "جارٍ تحميل نص المصحف…",
                        fontFamily = uiFont(),
                        fontSize = 13.sp,
                        color = TextSoft,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                section.refs.forEach { ref ->
                    val s = QuranData.surahByNum[ref.s]
                    items(ref.a2 - ref.a1 + 1, key = { "$ref-${it + ref.a1}" }) { off ->
                        val a = ref.a1 + off
                        val ayah = s?.ayahs?.getOrNull(a - 1)
                        if (ayah != null) {
                            val highlight = playing && RuqyaAudio.playingAyah == a
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (highlight) Color(0xFF24384F) else NavyCard,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "سورة ${s?.name ?: ""} · ${arNum(a)}",
                                        fontFamily = uiFont(),
                                        fontSize = 11.sp,
                                        color = Color(0xFF7A8AA5)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = ayah.text,
                                    fontFamily = ayahFont(),
                                    fontSize = 21.sp,
                                    lineHeight = 36.sp,
                                    color = Color(0xFFF2EFE6),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

private fun ayatText(section: RuqyaData.RuqyaSection): String {
    if (!QuranData.ready) return ""
    val parts = ArrayList<String>()
    section.refs.forEach { ref ->
        val s = QuranData.surahByNum[ref.s] ?: return@forEach
        for (a in ref.a1..ref.a2) {
            s.ayahs.getOrNull(a - 1)?.let { parts.add(it.text) }
        }
    }
    return parts.joinToString(" ﴿﴾ ")
}

@Composable
fun RuqyaDuasScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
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
                Text(
                    text = "أدعية الرقية",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Gold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "أدعية ثابتة نقلاً عن الصحيحين مع مصدرها",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = TextSoft
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(RuqyaData.duas) { dua ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyCard, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = dua.text,
                        fontFamily = RuqaaFamily,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = Color(0xFFF2EFE6),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dua.source,
                            fontFamily = uiFont(),
                            fontSize = 11.sp,
                            color = Color(0xFF7A8AA5),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "نسخ",
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            color = Gold,
                            modifier = Modifier
                                .clickable { clipboard.setText(AnnotatedString(dua.text)) }
                                .padding(start = 10.dp)
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun RuqyaMethodScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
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
                Text(
                    text = "طريقة الرقية",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Gold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "آداب رقية النبي ﷺ وأصحابه، وحدودها الشرعية",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = TextSoft
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            RuqyaData.method.forEachIndexed { i, step ->
                Row(modifier = Modifier.padding(vertical = 8.dp)) {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AyahMedallion(n = i + 1, color = Gold, numberSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = step,
                        fontFamily = uiFont(),
                        fontSize = 14.sp,
                        lineHeight = 23.sp,
                        color = TextSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Gold.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "تنبيه",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "الرقية ليست بديلًا عن استشارة الطبيب، فخُذ بالعلاج الطبي ثم رقِ بالقرآن، إنما يُشفى بـإذن الله.",
                    fontFamily = uiFont(),
                    fontSize = 13.sp,
                    lineHeight = 21.sp,
                    color = TextSoft
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
