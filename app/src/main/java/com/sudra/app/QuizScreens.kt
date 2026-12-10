package com.sudra.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

/** تحدي القرآن: جولات من ١٠ أسئلة مولّدة أوفلاين من بيانات المصحف المضمن. */
object QuizData {
    data class Question(val q: String, val options: List<String>, val answer: Int, val explain: String, val quranFont: Boolean = false)

    private val rnd = Random.Default

    private fun opts(correct: String, distractors: List<String>): Pair<List<String>, Int> {
        val all = (listOf(correct) + distractors).distinct().shuffled(rnd)
        return all to all.indexOf(correct)
    }

    private fun randSurah(): Surah = QuranData.surahs[rnd.nextInt(QuranData.surahs.size)]

    private fun randName(except: Set<String>): String {
        repeat(30) {
            val n = randSurah().name
            if (n !in except) return n
        }
        return randSurah().name
    }

    /** أي سورة هذه الآية؟ مع التأكد أن نصها لا يتكرر في سورة أخرى. */
    private fun ayahToSurah(): Question {
        repeat(60) {
            val s = QuranData.surahs.filter { it.ayahs.size >= 8 }.random(rnd)
            val ayah = s.ayahs[1 + rnd.nextInt(s.ayahs.size - 2)]
            val text = ayah.text.trim()
            if (text.length < 25) return@repeat
            val repeated = QuranData.surahs.any { o -> o.num != s.num && o.ayahs.any { it.text.trim() == text } }
            if (repeated) return@repeat
            val correct = "سورة ${s.name}"
            val names = HashSet<String>(listOf(s.name))
            val ds = (1..3).map { randName(names).let { names.add(it); "سورة $it" } }
            val (o, a) = opts(correct, ds)
            return Question("أي سورة هذه الآية؟\n\n$text", o, a, "الآية رقم ${arNum(ayah.nInSurah)} من سورة ${s.name}", quranFont = true)
        }
        return ayahCount()
    }

    /** أكمل الآية: بداية الآية وتُكمل من بين ٤ اختيارات. */
    private fun completeAyah(): Question {
        repeat(60) {
            val s = QuranData.surahs.filter { it.ayahs.size >= 8 }.random(rnd)
            val ayah = s.ayahs[rnd.nextInt(s.ayahs.size)]
            val text = ayah.text.trim()
            if (text.length < 40) return@repeat
            val cut = (text.length * 0.55).toInt().let { c ->
                val sp = text.indexOf(' ', c)
                if (sp in 1 until text.length) sp else text.lastIndexOf(' ')
            }
            if (cut !in 5 until text.length - 5) return@repeat
            val head = text.substring(0, cut)
            val tail = text.substring(cut + 1)
            val ds = (1..3).mapNotNull {
                val o = s.ayahs[rnd.nextInt(s.ayahs.size)]
                val ot = o.text.trim()
                if (o.nInSurah == ayah.nInSurah || ot.length < 8) null
                else {
                    val oc = (ot.length * 0.55).toInt().let { c -> if (c in 5 until ot.length) ot.indexOf(' ', c).takeIf { it in 5 until ot.length } ?: ot.length else ot.length }
                    ot.substring(oc.coerceAtMost(ot.length))
                }
            }.filter { it != tail }.distinct().take(3)
            if (ds.size < 3) return@repeat
            val (o, a) = opts(tail, ds)
            return Question("أكمل الآية:\n\n$head…", o, a, "الآية كاملة: $text", quranFont = true)
        }
        return ayahCount()
    }

    /** كم عدد آيات سورة …؟ */
    private fun ayahCount(): Question {
        val s = randSurah()
        val c = s.ayahs.size
        val pool = (listOf(c + 1, c - 1, c + 2, c - 2, c + 5, c - 5) - c).map { it.coerceIn(3, 286) }.distinct()
        val ds = pool.shuffled(rnd).take(3).map { arNum(it) }
        val (o, a) = opts(arNum(c), ds)
        return Question("كم عدد آيات سورة ${s.name}؟", o, a, "سورة ${s.name} فيها ${arNum(c)} آية (${if (s.meccan) "مكية" else "مدنية"})")
    }

    /** أي السور مكية/مدنية؟ */
    private fun makkiMadani(askMadani: Boolean = false): Question {
        val answerType = askMadani
        val answers = QuranData.surahs.filter { it.meccan != answerType }
        val others = QuranData.surahs.filter { it.meccan == answerType }
        val correct = answers.random(rnd)
        val names = HashSet<String>(listOf(correct.name))
        val ds = (1..3).map { randName(names).let { names.add(it); it } }
        val (o, a) = opts("سورة ${correct.name}", ds.map { "سورة $it" })
        val label = if (askMadani) "مدنية" else "مكية"
        val other = if (askMadani) "مكية" else "مدنية"
        return Question("أي السور التالية $label؟", o, a, "سورة ${correct.name} $label، والبقية $other")
    }

    /** في أي جزء تبدأ سورة …؟ */
    private fun juzOfSurah(): Question {
        val s = randSurah()
        val j = s.ayahs.first().juz
        val pool = listOf(j + 1, j - 1, j + 2, j - 2).filter { it in 1..30 && it != j }.shuffled(rnd).take(3).map { arNum(it) }
        val (o, a) = opts(arNum(j), pool)
        return Question("في أي جزء تبدأ سورة ${s.name}؟", o, a, "سورة ${s.name} تبدأ في الجزء ${arNum(j)}")
    }

    /** ما السورة التي تلي/تسبق … في ترتيب المصحف؟ */
    private fun nextSurah(): Question {
        val after = rnd.nextBoolean()
        val idx = 1 + rnd.nextInt(QuranData.surahs.size - 2)
        val s = QuranData.surahs[idx]
        val target = if (after) QuranData.surahs[idx + 1] else QuranData.surahs[idx - 1]
        val names = HashSet<String>(listOf(s.name, target.name))
        val ds = (1..3).map { randName(names).let { names.add(it); "سورة $it" } }
        val (o, a) = opts("سورة ${target.name}", ds)
        val dir = if (after) "تلي" else "تسبق"
        return Question("ما السورة التي $dir سورة ${s.name} في ترتيب المصحف؟", o, a, "سورة ${target.name} $dir سورة ${s.name} مباشرةً")
    }

    fun makeRound(): List<Question> = listOf(
        ayahToSurah(), completeAyah(), ayahCount(), makkiMadani(false), juzOfSurah(),
        nextSurah(), ayahToSurah(), completeAyah(), makkiMadani(true), ayahCount()
    ).shuffled(rnd)
}

@Composable
fun QuizScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    var round by remember { mutableStateOf<List<QuizData.Question>?>(null) }
    var qIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }
    var bestShown by remember { mutableIntStateOf(UserStore.quizBest) }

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
                    text = "تحدي القرآن",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Gold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "عشر أسئلة من آيات المصحف وأسمائه وأجزائه، مولّدة من نص المصحف نفسه",
                fontFamily = uiFont(),
                fontSize = 12.sp,
                color = TextSoft
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (!QuranData.ready) {
            Text(
                text = "جارٍ تحميل نص المصحف…",
                fontFamily = uiFont(),
                fontSize = 13.sp,
                color = TextSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
            )
            return
        }
        val cur = round
        if (cur == null) {
            LaunchedEffect(Unit) { round = QuizData.makeRound() }
            return
        }
        if (finished) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(30.dp))
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AyahMedallion(n = score, color = Gold, numberSize = 34.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = when {
                        score == 10 -> "ما شاء الله، علامة كاملة"
                        score >= 8 -> "ممتاز! قريب من الكمال"
                        score >= 6 -> "جيد جدًا، كمل وانت هتكسب أكتر"
                        score >= 4 -> "جيد، راجع وجرّب تاني"
                        else -> "ارجع للمصحف وتحدَّ نفسك تاني"
                    },
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Gold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "نتيجتك ${arNum(score)} من ${arNum(10)} · أفضل نتيجة ${arNum(bestShown)} · جولاتك ${arNum(UserStore.quizRounds)}",
                    fontFamily = uiFont(),
                    fontSize = 13.sp,
                    color = TextSoft,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Gold.copy(alpha = 0.16f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                        modifier = Modifier.clickable {
                            round = QuizData.makeRound()
                            qIdx = 0; score = 0; picked = -1; finished = false
                        }
                    ) {
                        Text(
                            text = "جولة جديدة",
                            fontFamily = uiFont(),
                            fontSize = 14.sp,
                            color = Gold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NavyCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.3f)),
                        modifier = Modifier.clickable { onBack() }
                    ) {
                        Text(
                            text = "خروج",
                            fontFamily = uiFont(),
                            fontSize = 14.sp,
                            color = TextSoft,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
            return
        }
        val q = cur[qIdx]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "السؤال ${arNum(qIdx + 1)} من ${arNum(10)}",
                    fontFamily = uiFont(),
                    fontSize = 13.sp,
                    color = Gold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "النقاط ${arNum(score)}",
                    fontFamily = uiFont(),
                    fontSize = 13.sp,
                    color = TextSoft
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(NavyCard, RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((qIdx + 1) / 10f)
                        .height(4.dp)
                        .background(Gold, RoundedCornerShape(2.dp))
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = q.q,
                    fontFamily = if (q.quranFont) QuranFamily else uiFont(),
                    fontSize = if (q.quranFont) 19.sp else 15.sp,
                    lineHeight = if (q.quranFont) 34.sp else 23.sp,
                    color = Color(0xFFF2EFE6),
                    textAlign = if (q.quranFont) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            q.options.forEachIndexed { i, opt ->
                val isAnswer = i == q.answer
                val chosen = picked == i
                val bg = when {
                    picked < 0 -> NavyCard
                    isAnswer -> Color(0xFF1E3A2A)
                    chosen -> Color(0xFF3A2230)
                    else -> NavyCard
                }
                val fg = when {
                    picked < 0 -> Color(0xFFF2EFE6)
                    isAnswer -> Color(0xFF7DE0A6)
                    chosen -> Color(0xFFF08FA4)
                    else -> Color(0xFF7A8AA5)
                }
                Text(
                    text = opt,
                    fontFamily = uiFont(),
                    fontSize = 15.sp,
                    color = fg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .background(bg, RoundedCornerShape(14.dp))
                        .clickable(enabled = picked < 0) {
                            picked = i
                            if (isAnswer) score++
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
            if (picked >= 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = q.explain,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    color = TextSoft,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Gold.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (qIdx + 1 >= cur.size) {
                                UserStore.quizRounds++
                                if (score > UserStore.quizBest) {
                                    UserStore.quizBest = score
                                    bestShown = score
                                } else bestShown = UserStore.quizBest
                                finished = true
                            } else {
                                qIdx++; picked = -1
                            }
                        }
                ) {
                    Text(
                        text = "التالي",
                        fontFamily = uiFont(),
                        fontSize = 14.sp,
                        color = Gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
