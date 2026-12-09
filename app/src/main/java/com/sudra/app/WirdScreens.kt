package com.sudra.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WIRD_TARGETS = listOf(10, 20, 30, 50, 100)

@Composable
fun WirdHomeScreen(onOpen: (Int, Int) -> Unit, onBack: () -> Unit) {
    var target by remember { mutableStateOf(UserStore.wirdTarget) }
    var editing by remember { mutableStateOf(false) }
    val today = UserStore.readingToday()
    val streak = UserStore.readingStreak()
    val total = UserStore.readingTotalAyat()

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
                text = "\u2039",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(6.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("وردي", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))

        if (target == 0 || editing) {
            Text(
                "اختار وردك اليومي. القراءة في المصحف بتتسجل تلقائي، والورد يتابع معاك لحد ما تخلص هدفك.",
                color = TextSoft,
                fontFamily = CairoFamily,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WIRD_TARGETS.forEach { t ->
                    val sel = t == target
                    Box(
                        Modifier
                            .weight(1f)
                            .background(if (sel) Gold.copy(alpha = 0.3f) else NavyCard, RoundedCornerShape(12.dp))
                            .clickable {
                                UserStore.wirdTarget = t
                                target = t
                                editing = false
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${arNum(t)}\nآية",
                            color = if (sel) Color.White else TextSoft,
                            fontFamily = ElMessiriFamily,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            if (target != 0) {
                Spacer(Modifier.height(12.dp))
            }
        }

        if (target != 0) {
            val frac = if (target > 0) today.toFloat() / target.toFloat() else 0f
            val pct = (frac * 100).toInt().coerceAtMost(100)
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ورد النهاردة", color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (today >= target) "خلصت، ما شاء الله" else "${arNum(today)} / ${arNum(target)}",
                        color = if (today >= target) Teal else Gold,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(Navy, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(frac.coerceIn(0f, 1f).coerceAtLeast(if (today > 0) 0.04f else 0f))
                            .height(10.dp)
                            .background(if (today >= target) Teal else Gold, RoundedCornerShape(5.dp))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (today >= target) "اكتمل الورد $pct٪" else "باقي ${arNum((target - today).coerceAtLeast(0))} آية ($pct٪ اكتمل)",
                    color = TextSoft,
                    fontFamily = CairoFamily,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WirdStat("السلسلة", "${arNum(streak)} يوم", Modifier.weight(1f))
                WirdStat("إجمالي قراءتك", arNum(total), Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            if (UserStore.lastSurah > 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Gold, RoundedCornerShape(14.dp))
                        .clickable {
                            onOpen(UserStore.lastSurah, UserStore.lastAyah.coerceAtLeast(1))
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("كمل من حيث وقفت", color = Navy, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
            Text(
                text = "غيّر الورد",
                color = TextSoft,
                fontFamily = CairoFamily,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable { editing = true }
                    .padding(vertical = 8.dp)
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun WirdStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(NavyCard, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Text(value, color = Gold, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, color = TextSoft, fontFamily = CairoFamily, fontSize = 12.sp)
    }
}
