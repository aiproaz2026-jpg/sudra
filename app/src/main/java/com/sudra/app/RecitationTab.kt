@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import android.media.AudioAttributes
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class Reciter(val name: String, val folder: String, val globalEdition: String? = null)

object SudraReciters {
    /** لون مميز لكل قارئ في صف الأفاتار (نفس الترتيب). */
    val accents = listOf(
        0xFF2ED0BE, 0xFFE4B23E, 0xFF5B8DEF, 0xFF58C77B, 0xFFB584E0, 0xFFEF8F5B,
        0xFF4FBFD8, 0xFFD96BA0, 0xFF9BB55C, 0xFFC9A24B, 0xFF7FA0F0, 0xFFE07A6B
    )
    fun accentOf(idx: Int): Color = Color(accents[idx.coerceIn(0, accents.size - 1)])

    val all = listOf(
        Reciter("مشاري العفاسي", "Alafasy_128kbps"),
        Reciter("عبد الباسط", "Abdul_Basit_Murattal_192kbps"),
        Reciter("ماهر المعيقلي", "Mahir_AlMuaiqly_128kbps"),
        Reciter("ياسر الدوسري", "Yasser_Ad-Dussary_128kbps"),
        Reciter("عبد الرحمن السديس", "Abdurrahmaan_As-Sudais_192kbps"),
        Reciter("محمود الحصري", "Husary_128kbps"),
        Reciter("محمد المنشاوي", "Minshawy_Murattal_128kbps"),
        Reciter("ناصر القطامي", "Nasser_Alqatami_128kbps"),
        Reciter("سعود الشريم", "Saood_ash-Shuraym_128kbps"),
        Reciter("عبد الباسط المجود", "Abdul_Basit_Mujawwad_128kbps"),
        Reciter("المنشاوي المجود", "Minshawy_Mujawwad_192kbps"),
        Reciter("أحمد بن علي العجمي", "Ajamy", "ar.ahmedajamy")
    )

    /** رابط آية واحدة: المصدر العام (islamic.network) للقراء المضافين بترقيم عالمي، وإلا everyayah. */
    fun ayahUrl(idx: Int, surah: Int, ayah: Int, global: Int): String {
        val r = all[idx.coerceIn(0, all.size - 1)]
        return if (r.globalEdition != null)
            "https://cdn.islamic.network/quran/audio/128/" + r.globalEdition + "/" + global + ".mp3"
        else String.format("https://everyayah.com/data/%s/%03d%03d.mp3", r.folder, surah, ayah)
    }

    fun reciterIdx(): Int = UserStore.reciter.coerceIn(0, all.size - 1)

    fun globalNo(surah: Int, ayah: Int): Int =
        QuranData.surahByNum[surah]?.ayahs?.firstOrNull { it.nInSurah == ayah }?.nInQuran ?: 0
}

object SudraPlayer {
    private var mp: MediaPlayer? = null
    var appContext: android.content.Context? = null
    var onStateChange: (() -> Unit)? = null
    var onDone: (() -> Unit)? = null
    var speed: Float = 1f

    // Currently playing surah/ayah (observable, 0 = idle) for audio-synced highlight.
    var currentSurah: Int by mutableStateOf(0)
    var currentAyah: Int by mutableStateOf(0)

    fun play(url: String, onFinished: (() -> Unit)? = null) {
        stop()
        try {
            val p = MediaPlayer()
            p.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            p.setDataSource(url)
            p.setOnPreparedListener {
                try { if (speed != 1f) p.playbackParams = p.playbackParams.setSpeed(speed) } catch (_: Exception) {}
                it.start(); onStateChange?.invoke()
            }
            p.setOnCompletionListener { onFinished?.invoke(); onStateChange?.invoke() }
            p.setOnErrorListener { _, _, _ -> onStateChange?.invoke(); true }
            p.prepareAsync()
            mp = p
        } catch (e: Exception) {
            onStateChange?.invoke()
        }
    }

    fun stop() {
        try { mp?.release() } catch (_: Exception) {}
        mp = null
        currentSurah = 0
        currentAyah = 0
        onStateChange?.invoke()
    }

    fun toggle() {
        val p = mp ?: return
        try {
            if (p.isPlaying) p.pause() else p.start()
            onStateChange?.invoke()
        } catch (_: Exception) {}
    }

    fun seekTo(ms: Int) { try { mp?.seekTo(ms) } catch (_: Exception) {} }

    fun seekBy(ms: Int) {
        try {
            val d = mp?.duration ?: 0
            mp?.seekTo(((mp?.currentPosition ?: 0) + ms).coerceIn(0, if (d > 0) d else Int.MAX_VALUE))
            onStateChange?.invoke()
        } catch (_: Exception) {}
    }

    fun applySpeed(f: Float) {
        speed = f
        try { mp?.let { it.playbackParams = it.playbackParams.setSpeed(f) } } catch (_: Exception) {}
        onStateChange?.invoke()
    }

    @Volatile var sleepUntil: Long = 0L

    fun setSleepTimer(minutes: Int) {
        cancelSleepTimer()
        if (minutes <= 0) return
        val deadline = System.currentTimeMillis() + minutes * 60_000L
        sleepUntil = deadline
        Thread {
            try { Thread.sleep(minutes * 60_000L) } catch (_: Exception) { return@Thread }
            if (sleepUntil == deadline) { sleepUntil = 0L; stop() }
        }.apply { isDaemon = true; start() }
    }

    fun cancelSleepTimer() { sleepUntil = 0L }
    fun playing(): Boolean = try { mp?.isPlaying == true } catch (_: Exception) { false }
    fun pos(): Int = try { mp?.currentPosition ?: 0 } catch (_: Exception) { 0 }
    fun dur(): Int = try { mp?.duration ?: 0 } catch (_: Exception) { 0 }
    fun active(): Boolean = mp != null
}

/** يشغّل سورة كاملة آية بآية بدءًا من آية معينة، داخل السورة نفسها فقط. */
object SudraSurahPlayer {
    private var chainSurah: Int = 0
    private var chainAyah: Int = 0

    fun start(surah: Int, fromAyah: Int) {
        chainSurah = surah
        chainAyah = fromAyah
        playNext()
    }

    fun stop() {
        chainSurah = 0
        chainAyah = 0
        SudraPlayer.stop()
    }

    private fun playNext() {
        val su = SudraPlayer.sleepUntil
        if (su in 1..System.currentTimeMillis()) { stop(); return }
        val s = QuranData.surahByNum[chainSurah] ?: run { stop(); return }
        if (chainAyah > s.ayahs.size) { stop(); return }
        val ayahNo = chainAyah
        SudraPlayer.currentSurah = chainSurah
        SudraPlayer.currentAyah = ayahNo
        val folder = SudraReciters.all[UserStore.reciter.coerceIn(0, SudraReciters.all.size - 1)].folder
        val local = SudraPlayer.appContext?.let { SudraAudioStore.ayahFile(it, folder, chainSurah, ayahNo) }
        val url = if (local != null && local.exists() && local.length() > 0) local.absolutePath
            else SudraReciters.ayahUrl(SudraReciters.reciterIdx(), chainSurah, ayahNo, SudraReciters.globalNo(chainSurah, ayahNo))
        SudraPlayer.play(url) {
            chainAyah = ayahNo + 1
            playNext()
        }
    }
}

@Composable
fun RecitationTab(onOpenMushaf: () -> Unit, onOpenMemorize: () -> Unit = {}) {
    val context = LocalContext.current
    SudraPlayer.appContext = context.applicationContext
    val reciters = SudraReciters.all
    var reciter by remember { mutableStateOf(UserStore.reciter.coerceIn(0, reciters.size - 1)) }
    val speeds = listOf(0.75f to "0.75x", 1f to "1x", 1.25f to "1.25x", 1.5f to "1.5x")
    var speedIdx by remember { mutableStateOf(UserStore.reciterSpeed.coerceIn(0, speeds.size - 1)) }
    val repeatOpts = listOf(0 to "بدون", 1 to "مرة", 3 to "3 مرات", 5 to "5 مرات", -1 to "مستمر")
    var repeatSel by remember { mutableStateOf(if (UserStore.reciterRepeat && UserStore.reciterRepeatCount == 0) -1 else UserStore.reciterRepeatCount) }
    var repeatLeft by remember { mutableStateOf(0) }
    var rangeFrom by remember { mutableStateOf(if (UserStore.memRangeFrom > 0) UserStore.memRangeFrom.toString() else "") }
    var rangeTo by remember { mutableStateOf(if (UserStore.memRangeTo > 0) UserStore.memRangeTo.toString() else "") }
    var rangeLoop by remember { mutableStateOf(UserStore.memRangeLoop) }
    var rangeActive by remember { mutableStateOf(false) }
    var rangeSurah by remember { mutableStateOf(0) }
    var autoNext by remember { mutableStateOf(UserStore.reciterAutoNext) }
    val sleepOpts = listOf(0, 10, 20, 30, 60)
    var sleepIdx by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var curSurah by remember { mutableStateOf(0) }
    var curAyah by remember { mutableStateOf(1) }
    var tick by remember { mutableStateOf(0) }
    DisposableEffect(Unit) {
        SudraPlayer.onStateChange = { tick++ }
        onDispose { SudraPlayer.onStateChange = null }
    }
    var bgPlay by remember { mutableStateOf(UserStore.bgPlay) }
    fun playFrom(s: Int, a: Int, fresh: Boolean = true, forceRange: Boolean = false) {
        if (bgPlay) {
            SudraPlayer.stop()
            curSurah = s; curAyah = a
            val i = Intent(context, SudraAudioService::class.java).putExtra("action", "play").putExtra("surah", s).putExtra("from", a)
            try { if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i) } catch (_: Exception) {}
            return
        }
        val su = SudraPlayer.sleepUntil
        if (su in 1..System.currentTimeMillis()) { SudraPlayer.stop(); curSurah = 0; return }
        if (fresh) rangeActive = forceRange
        val count = QuranData.surahByNum[s]?.ayahs?.size ?: return
        val rf = rangeFrom.toIntOrNull()
        val rt = rangeTo.toIntOrNull()
        if (rangeActive && rf != null && rt != null && s == rangeSurah && a > rt) {
            if (rangeLoop) { playFrom(s, rf, fresh = false) } else { SudraPlayer.stop(); curSurah = 0 }
            return
        }
        if (a > count) {
            if (autoNext && s < 114) { playFrom(s + 1, 1) } else { SudraPlayer.stop(); curSurah = 0 }
            return
        }
        curSurah = s
        curAyah = a
        if (fresh) repeatLeft = repeatSel
        UserStore.lastSurah = s
        SudraPlayer.currentSurah = s
        SudraPlayer.currentAyah = a
        SudraPlayer.speed = speeds[speedIdx].first
        val local = SudraAudioStore.ayahFile(context, reciters[reciter].folder, s, a)
        val url = if (local.exists() && local.length() > 0) local.absolutePath
            else SudraReciters.ayahUrl(reciter, s, a, SudraReciters.globalNo(s, a))
        SudraPlayer.play(url) {
            if (repeatSel == 0) {
                playFrom(s, a + 1)
            } else if (repeatSel == -1) {
                playFrom(s, a, fresh = false)
            } else if (repeatLeft > 1) {
                repeatLeft--
                playFrom(s, a, fresh = false)
            } else {
                repeatLeft = repeatSel
                playFrom(s, a + 1)
            }
        }
    }
    fun playRange() {
        val s = if (curSurah in 1..114) curSurah else UserStore.lastSurah.coerceIn(1, 114)
        val count = QuranData.surahByNum[s]?.ayahs?.size ?: return
        val f = rangeFrom.toIntOrNull() ?: return
        val t = rangeTo.toIntOrNull() ?: return
        if (f !in 1..count || t !in f..count) return
        rangeSurah = s
        UserStore.memRangeFrom = f
        UserStore.memRangeTo = t
        UserStore.memRangeLoop = rangeLoop
        playFrom(s, f, forceRange = true)
    }

    Box(Modifier.fillMaxSize().background(Navy)) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("التلاوة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Gold)
        Text("استمع للقرآن الكريم بصوت نخبة القراء", fontFamily = uiFont(), fontSize = 12.sp, color = TextSoft)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { playFrom(if (UserStore.lastSurah in 1..114) UserStore.lastSurah else 1, 1) },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.PlayCircle, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("الاستماع", fontFamily = uiFont(), fontWeight = FontWeight.Bold)
            }
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold),
                modifier = Modifier.weight(1f).clickable { onOpenMemorize() }
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.School, null, modifier = Modifier.size(18.dp), tint = Gold)
                    Spacer(Modifier.width(6.dp))
                    Text("الحفظ", fontFamily = uiFont(), fontWeight = FontWeight.Bold, color = Gold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث عن سورة…", color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextSoft) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold, unfocusedBorderColor = TextSoft.copy(alpha = 0.4f),
                focusedTextColor = Color.White, unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text("تكرار نطاق للحفظ", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Text(
            "يعمل على سورة " + (QuranData.surahByNum[if (curSurah in 1..114) curSurah else UserStore.lastSurah.coerceIn(1, 114)]?.name ?: ""),
            fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("من آية", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
            OutlinedTextField(
                value = rangeFrom,
                onValueChange = { rangeFrom = it.filter { ch -> ch.isDigit() }.take(3) },
                singleLine = true,
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.width(70.dp)
            )
            Text("إلى", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
            OutlinedTextField(
                value = rangeTo,
                onValueChange = { rangeTo = it.filter { ch -> ch.isDigit() }.take(3) },
                singleLine = true,
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = TextSoft.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.width(70.dp)
            )
            Button(
                onClick = { playRange() },
                enabled = rangeFrom.toIntOrNull() != null && rangeTo.toIntOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(50)
            ) {
                Text("تشغيل", fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "دورة مستمرة" + (if (rangeLoop) " ✓" else " — بدّن على النطاق لوحده لحد ما توقّفه"),
            color = if (rangeLoop) Color.White else TextSoft,
            fontFamily = uiFont(),
            fontSize = 12.sp,
            modifier = Modifier
                .background(
                    if (rangeLoop) Gold.copy(alpha = 0.25f) else NavyCard,
                    RoundedCornerShape(50)
                )
                .clickable {
                    rangeLoop = !rangeLoop
                    UserStore.memRangeLoop = rangeLoop
                }
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("القراء", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reciters.size) { i ->
                val on = reciter == i
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                    reciter = i
                    UserStore.reciter = i
                    SudraPlayer.stop()
                    curSurah = 0
                }) {
                    val ac = SudraReciters.accentOf(i)
                    Box(
                        Modifier
                            .size(62.dp)
                            .border(if (on) 2.dp else 1.dp, if (on) ac else ac.copy(alpha = 0.45f), CircleShape)
                            .background(if (on) ac.copy(alpha = 0.18f) else NavyCard, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(reciters[i].name.first().toString(), color = if (on) ac else ac.copy(alpha = 0.8f), fontFamily = ElMessiriFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(reciters[i].name, color = if (on) Gold else TextSoft, fontFamily = uiFont(), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.width(70.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("تلاوات مختارة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(10.dp))
        val featured = listOf(
            Triple("الرحمن", 55, 0),
            Triple("الكهف", 18, 2),
            Triple("يوسف", 12, 1),
            Triple("مريم", 19, 11),
            Triple("الملك", 67, 7),
            Triple("النبأ", 78, 3)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(featured.size) { fi ->
                val (sName, sNum, rIdx) = featured[fi]
                Column(
                    modifier = Modifier
                        .width(132.dp)
                        .background(NavyCard, RoundedCornerShape(14.dp))
                        .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable {
                            reciter = rIdx
                            UserStore.reciter = rIdx
                            SudraPlayer.stop()
                            curSurah = 0
                            playFrom(sNum, 1)
                            Toast.makeText(context, "جاري تشغيل سورة " + sName + " بتلاوة " + reciters[rIdx].name, Toast.LENGTH_SHORT).show()
                        }
                        .padding(12.dp)
                ) {
                    Box(
                        Modifier.size(30.dp).border(1.dp, Gold.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("سورة " + sName, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(reciters[rIdx].name, color = Teal, fontFamily = uiFont(), fontSize = 10.sp, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("إعدادات التلاوة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("السرعة", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
            speeds.forEachIndexed { i, (f, label) ->
                val on = speedIdx == i
                Text(
                    label,
                    color = if (on) Color.Black else Gold,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(if (on) Gold else NavyCard, RoundedCornerShape(50))
                        .clickable {
                            speedIdx = i
                            UserStore.reciterSpeed = i
                            SudraPlayer.applySpeed(f)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("تكرار الآية", color = TextSoft, fontFamily = uiFont(), fontSize = 12.sp)
            repeatOpts.forEach { (v, label) ->
                val on = repeatSel == v
                Text(
                    label,
                    color = if (on) Color.Black else Gold,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(if (on) Gold else NavyCard, RoundedCornerShape(50))
                        .clickable {
                            repeatSel = v
                            UserStore.reciterRepeatCount = v
                            UserStore.reciterRepeat = v != 0
                            repeatLeft = v
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "متواصل عبر السور" + (if (autoNext) " ✓" else ""),
                color = if (autoNext) Color.White else TextSoft,
                fontFamily = uiFont(),
                fontSize = 12.sp,
                modifier = Modifier
                    .background(
                        if (autoNext) Gold.copy(alpha = 0.25f) else NavyCard,
                        RoundedCornerShape(50)
                    )
                    .clickable { autoNext = !autoNext; UserStore.reciterAutoNext = autoNext }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "خلفية" + (if (bgPlay) " ✓" else ""),
                color = if (bgPlay) Color.White else TextSoft,
                fontFamily = uiFont(),
                fontSize = 12.sp,
                modifier = Modifier
                    .background(
                        if (bgPlay) Gold.copy(alpha = 0.25f) else NavyCard,
                        RoundedCornerShape(50)
                    )
                    .clickable { bgPlay = !bgPlay; UserStore.bgPlay = bgPlay; if (!bgPlay) { try { context.stopService(Intent(context, SudraAudioService::class.java)) } catch (_: Exception) {} } }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("تلاوات مختارة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(8.dp))
        val featuredRecitations = listOf(1 to "الفاتحة", 18 to "الكهف", 36 to "يس", 44 to "الدخان", 55 to "الرحمن", 56 to "الواقعة", 67 to "الملك", 77 to "المرسلات", 78 to "النبأ")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(featuredRecitations.size) { i ->
                val (n, label) = featuredRecitations[i]
                val playingThis = curSurah == n
                Surface(
                    color = if (playingThis) Gold.copy(alpha = 0.12f) else NavyCard,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = if (playingThis) 0.8f else 0.35f)),
                    modifier = Modifier.clickable { playFrom(n, 1) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(118.dp).padding(12.dp)
                    ) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .border(1.dp, Gold.copy(alpha = 0.5f), CircleShape)
                                .background(Gold.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(arNum(n), color = Gold, fontFamily = uiFont(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("سورة " + label, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(2.dp))
                        Text(arNum(QuranData.surahByNum[n]?.ayahs?.size ?: 0) + " آية", color = TextSoft, fontFamily = uiFont(), fontSize = 10.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (playingThis) "جارٍ التشغيل" else "استمع", color = Gold, fontFamily = uiFont(), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("السور", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(6.dp))
        val filtered = QuranData.surahs.filter { query.isBlank() || normalizeAr(it.name).contains(normalizeAr(query)) || it.num.toString() == query.trim() }
        filtered.take(30).forEach { s ->
            Row(
                Modifier.fillMaxWidth().clickable { playFrom(s.num, 1) }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(34.dp).border(1.dp, Gold.copy(alpha = 0.5f), CircleShape), contentAlignment = Alignment.Center) {
                    Text(arNum(s.num), color = Gold, fontFamily = uiFont(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text("سورة ${s.name}", color = Color.White, fontFamily = ElMessiriFamily, fontSize = 15.sp, modifier = Modifier.weight(1f))
                val dlPulse = SudraDownloads.pulse
                val dlHave = SudraAudioStore.downloadedCount(context, reciters[reciter].folder, s.num)
                Box(
                    Modifier.size(34.dp).clickable {
                        val folderNow = reciters[reciter].folder
                        val totalAyat = s.ayahs.size
                        when {
                            SudraDownloads.activeSurah == s.num -> { SudraDownloads.cancelled = true; SudraDownloads.pulse++ }
                            SudraAudioStore.downloadedCount(context, folderNow, s.num) >= totalAyat -> {
                                SudraAudioStore.deleteSurah(context, folderNow, s.num)
                                SudraDownloads.pulse++
                                Toast.makeText(context, "تم حذف التلاوة المحمّلة", Toast.LENGTH_SHORT).show()
                            }
                            SudraDownloads.activeSurah == 0 -> {
                                SudraDownloads.start(context, folderNow, s.num, totalAyat, reciters[reciter].globalEdition) { ok ->
                                    SudraDownloads.pulse++
                                    if (!ok) Toast.makeText(context, "تعذّر تحميل السورة كاملة، تأكد من الاتصال وحاول تاني", Toast.LENGTH_SHORT).show()
                                }
                                SudraDownloads.pulse++
                            }
                        }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        SudraDownloads.activeSurah == s.num && SudraDownloads.total > 0 ->
                            Text("${arNum(SudraDownloads.done * 100 / SudraDownloads.total)}٪", color = Teal, fontFamily = uiFont(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        dlHave >= s.ayahs.size ->
                            Icon(Icons.Filled.FileDownloadDone, null, tint = Teal, modifier = Modifier.size(20.dp))
                        else ->
                            Icon(Icons.Filled.FileDownload, null, tint = TextSoft, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(20.dp))
            }
            HorizontalDivider(color = NavyCard, thickness = 1.dp)
        }
        if (query.isBlank()) Text("اكتب في البحث لعرض باقي السور", color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
        Spacer(Modifier.height(if (curSurah > 0) 106.dp else 20.dp))
    }
    if (curSurah > 0) {
        val s = QuranData.surahByNum[curSurah]
        Surface(
            color = NavyCard,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).navigationBarsPadding()
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { SudraPlayer.seekBy(-10000) }) {
                        Icon(Icons.Filled.Replay10, null, tint = TextSoft, modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = { playFrom(curSurah, (curAyah - 1).coerceAtLeast(1)) }) {
                        Icon(Icons.Filled.SkipPrevious, null, tint = TextSoft, modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = { SudraPlayer.toggle() }) {
                        Icon(if (SudraPlayer.playing()) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = { playFrom(curSurah, curAyah + 1) }) {
                        Icon(Icons.Filled.SkipNext, null, tint = TextSoft, modifier = Modifier.size(24.dp))
                    }
                    IconButton(onClick = { SudraPlayer.seekBy(10000) }) {
                        Icon(Icons.Filled.Forward10, null, tint = TextSoft, modifier = Modifier.size(24.dp))
                    }
                    if (sleepIdx > 0) {
                        Text(
                            text = "${arNum(sleepOpts[sleepIdx])} د",
                            color = Gold, fontFamily = uiFont(), fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = {
                        sleepIdx = (sleepIdx + 1) % sleepOpts.size
                        val m = sleepOpts[sleepIdx]
                        if (m > 0) SudraPlayer.setSleepTimer(m) else SudraPlayer.cancelSleepTimer()
                    }) {
                        Icon(Icons.Filled.Timer, null, tint = if (sleepIdx > 0) Gold else TextSoft, modifier = Modifier.size(22.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text("سورة ${s?.name} · الآية ${arNum(curAyah)}", color = Color.White, fontFamily = uiFont(), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(reciters[reciter].name, color = TextSoft, fontFamily = uiFont(), fontSize = 11.sp)
                        val curText = s?.ayahs?.getOrNull(curAyah - 1)?.text ?: ""
                        if (curText.isNotBlank()) Text(curText, color = Gold, fontFamily = ayahFont(), fontSize = 12.sp, lineHeight = 20.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { SudraPlayer.stop(); curSurah = 0 }) {
                        Icon(Icons.Filled.Close, null, tint = TextSoft)
                    }
                }
                val d = SudraPlayer.dur()
                if (d > 0) {
                    Slider(
                        value = (SudraPlayer.pos().toFloat() / d).coerceIn(0f, 1f),
                        onValueChange = { SudraPlayer.seekTo((it * d).toInt()) },
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold, inactiveTrackColor = Navy)
                    )
                }
            }
        }
    }
    }
}
    