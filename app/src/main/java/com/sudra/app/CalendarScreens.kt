package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import java.util.Calendar

private val monthPrayers = listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
private val gregMonths = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)
private val weekdayNames = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

private val hijriEvents = mapOf(
    1 to mapOf(1 to "رأس السنة الهجرية", 10 to "عاشوراء"),
    3 to mapOf(12 to "المولد النبوي"),
    7 to mapOf(27 to "الإسراء والمعراج"),
    8 to mapOf(15 to "ليلة النصف من شعبان"),
    9 to mapOf(1 to "غرة رمضان", 27 to "ليلة القدر"),
    10 to mapOf(1 to "عيد الفطر"),
    12 to mapOf(9 to "يوم عرفة", 10 to "عيد الأضحى")
)

private data class MonthDay(
    val gDay: Int,
    val weekday: String,
    val hy: Int,
    val hm: Int,
    val hd: Int,
    val mins: List<Int>
)

private fun arabicTime(min: Int): String {
    val m = ((min % 1440) + 1440) % 1440
    val s = String.format("%02d:%02d", m / 60, m % 60)
    val d = "٠١٢٣٤٥٦٧٨٩"
    return s.map { if (it.isDigit()) d[it - '0'] else it }.joinToString("")
}

@Composable
fun PrayerMonthScreen(onBack: () -> Unit) {
    val todayCal = Calendar.getInstance()
    var year by remember { mutableStateOf(todayCal.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(todayCal.get(Calendar.MONTH) + 1) }
    val cityIdx = UserStore.cityIndex.coerceIn(0, PrayerEngine.cities.size - 1)
    val city = PrayerEngine.cities[cityIdx]
    val method = UserStore.prayerMethod
    val fajrA = if (method == 0) 19.5 else 18.0
    val ishaA = if (method == 0) 17.5 else 17.0
    val days = remember(year, month, cityIdx, method) {
        val c = Calendar.getInstance()
        c.set(year, month - 1, 1)
        val n = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        (1..n).map { d ->
            val cal = Calendar.getInstance()
            cal.set(year, month - 1, d)
            val wd = weekdayNames[cal.get(Calendar.DAY_OF_WEEK) - 1]
            val tz = PrayerEngine.zoneOffsetHours(city.zone, year, month, d)
            val t = PrayerEngine.times(year, month, d, city.lat, city.lon, tz, fajrA, ishaA)
            val mins = t.map { ((it * 60.0).toInt() + 1440) % 1440 }
            val h = RamadanEngine.toHijri(year, month, d)
            MonthDay(d, wd, h[0], h[1], h[2], mins)
        }
    }
    val firstH = RamadanEngine.toHijri(year, month, 1)
    val navLabel = gregMonths[month - 1] + " " + arNum(year) + " · " +
            RamadanEngine.hijriMonths[firstH[1] - 1] + " " + arNum(firstH[0]) + " هـ"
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تقويم الشهر",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    text = city.name + " · حسب طريقة الحساب المختارة",
                    fontFamily = uiFont(),
                    fontSize = 11.sp,
                    color = TextSoft
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "›",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Gold,
                modifier = Modifier
                    .clickable {
                        if (month == 1) { year--; month = 12 } else month--
                    }
                    .padding(8.dp)
            )
            Text(
                text = navLabel,
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "‹",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Gold,
                modifier = Modifier
                    .clickable {
                        if (month == 12) { year++; month = 1 } else month++
                    }
                    .padding(8.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF142642))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اليوم",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Gold,
                modifier = Modifier.width(84.dp)
            )
            monthPrayers.forEach { p ->
                Text(
                    text = p,
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Gold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(days) { md ->
                val isToday = year == todayCal.get(Calendar.YEAR) &&
                        month == todayCal.get(Calendar.MONTH) + 1 &&
                        md.gDay == todayCal.get(Calendar.DAY_OF_MONTH)
                val event = hijriEvents[md.hm]?.get(md.hd)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isToday) Gold.copy(alpha = 0.14f) else Color.Transparent)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(84.dp)) {
                        Text(
                            text = arNum(md.gDay),
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isToday) Gold else Color.White
                        )
                        Text(
                            text = arNum(md.hd) + " " + RamadanEngine.hijriMonths[md.hm - 1],
                            fontFamily = uiFont(),
                            fontSize = 9.sp,
                            color = TextSoft
                        )
                        if (event != null) {
                            Text(
                                text = event,
                                fontFamily = ElMessiriFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 9.sp,
                                color = Teal,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = md.weekday,
                                fontFamily = uiFont(),
                                fontSize = 9.sp,
                                color = TextSoft
                            )
                        }
                    }
                    md.mins.forEach { m ->
                        Text(
                            text = arabicTime(m),
                            fontFamily = uiFont(),
                            fontSize = 10.sp,
                            color = if (isToday) Color.White else TextSoft,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
