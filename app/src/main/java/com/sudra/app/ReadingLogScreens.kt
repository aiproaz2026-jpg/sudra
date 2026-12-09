package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReadingLogScreen(onBack: () -> Unit) {
    val today = UserStore.readingToday()
    val streak = UserStore.readingStreak()
    val total = UserStore.readingTotalAyat()

    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("d/M", Locale.US)
    val days = ArrayList<Triple<String, Int, String>>() // key, count, label
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -13)
    for (i in 0 until 14) {
        val key = fmt.format(cal.time)
        days.add(Triple(key, UserStore.readingDayCount(key), dayFmt.format(cal.time)))
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    val maxDay = (days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)

    Column(
        Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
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
            Spacer(Modifier.width(10.dp))
            Text("سجل القراءة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LogStat("آيات اليوم", arNum(today), Modifier.weight(1f))
            LogStat("أيام متتالية", arNum(streak), Modifier.weight(1f))
            LogStat("الإجمالي", arNum(total), Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("آخر ١٤ يومًا", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(120.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            days.forEach { (_, count, _) ->
                val h = if (count == 0) 4.dp else (120.dp * count / maxDay).coerceAtLeast(8.dp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(h)
                        .background(if (count == 0) NavyCard else Gold.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            days.forEach { (_, _, label) ->
                Text(
                    text = label,
                    color = TextSoft,
                    fontFamily = CairoFamily,
                    fontSize = 8.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        if (today == 0) {
            Text(
                "لسه مفيش قراءة النهاردة. افتح المصحف وابدأ، بسورة واحدة بتبدأ بيها السلسلة.",
                color = TextSoft,
                fontFamily = CairoFamily,
                fontSize = 13.sp
            )
        } else {
            Text(
                "تمام، قرأت ${arNum(today)} آية النهاردة. حافظ على السلسلة.",
                color = TextSoft,
                fontFamily = CairoFamily,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun LogStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(NavyCard, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Text(value, color = Gold, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, color = TextSoft, fontFamily = CairoFamily, fontSize = 12.sp)
    }
}
