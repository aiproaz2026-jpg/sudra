package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RamadanScreen(onBack: () -> Unit) {
    var cityIdx by remember { mutableStateOf(UserStore.cityIndex) }
    var method by remember { mutableStateOf(UserStore.prayerMethod) }
    val plan = remember { RamadanEngine.plan() }
    val hijriNow = remember { RamadanEngine.hijriToday() }
    val rows = remember(cityIdx, method, plan) { RamadanEngine.fastingRows(plan.start, cityIdx, method) }
    val city = PrayerEngine.cities[cityIdx.coerceIn(0, PrayerEngine.cities.size - 1)]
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
                text = "رمضان",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(NavyCard, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = if (plan.inRamadan)
                    "رمضان جارٍ: اليوم " + plan.currentDay + " من رمضان " + plan.hijriYear + "هـ"
                else
                    "رمضان " + plan.hijriYear + "هـ يبدأ بعد " + plan.daysLeft + " يوم تقريبًا",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Gold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اليوم هجريًا: " + hijriNow[2] + " " + RamadanEngine.hijriMonths[hijriNow[1] - 1] + " " + hijriNow[0] + "هـ",
                fontFamily = CairoFamily,
                fontSize = 13.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "التاريخ الهجري محسوب بجداول تقديرية، والأحكم على الرؤية الشرعية",
                fontFamily = CairoFamily,
                fontSize = 11.sp,
                color = TextSoft
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = city.name, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Gold)
                Text(text = "مواقيت الصيام", fontFamily = CairoFamily, fontSize = 12.sp, color = TextSoft)
            }
            TextButton(onClick = { cityIdx = (cityIdx + 1) % PrayerEngine.cities.size; UserStore.cityIndex = cityIdx }) {
                Text(text = "تغيير المدينة", fontFamily = ElMessiriFamily, color = Teal)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            TextButton(onClick = { method = 0; UserStore.prayerMethod = 0 }) {
                Text(text = if (method == 0) "الهيئة المصرية ✓" else "الهيئة المصرية", fontFamily = ElMessiriFamily, color = if (method == 0) Gold else TextSoft)
            }
            TextButton(onClick = { method = 1; UserStore.prayerMethod = 1 }) {
                Text(text = if (method == 1) "رابطة العالم ✓" else "رابطة العالم", fontFamily = ElMessiriFamily, color = if (method == 1) Gold else TextSoft)
            }
        }
        Text(
            text = "جدول ٣٠ يومًا: الإمساك (الفجر) والإفطار (المغرب)",
            fontFamily = CairoFamily,
            fontSize = 12.sp,
            color = TextSoft,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(rows) { idx, row ->
                Surface(color = NavyCard, shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "يوم " + (idx + 1),
                            fontFamily = ElMessiriFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Gold,
                            modifier = Modifier.weight(1.2f)
                        )
                        Text(
                            text = row.gregorian[2] + "/" + row.gregorian[1],
                            fontFamily = CairoFamily,
                            fontSize = 12.sp,
                            color = TextSoft,
                            modifier = Modifier.weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(2f)) {
                            Text(text = "الإمساك " + row.imsak, fontFamily = ElMessiriFamily, fontSize = 13.sp, color = Color.White)
                            Text(text = "الإفطار " + row.iftar, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Teal)
                        }
                    }
                }
            }
        }
    }
}
