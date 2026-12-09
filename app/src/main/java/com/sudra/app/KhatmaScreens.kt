@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val KHATMA_JUZ_STARTS = listOf(
    "الفاتحة", "البقرة ١٤٢", "البقرة ٢٥٣", "آل عمران ٩٣", "النساء ٢٤",
    "المائدة ١٠٩", "الأنعام ١١١", "الأعراف ٨٨", "التوبة ٩٣", "هود ٦",
    "هود ٧٧", "يوسف ١٠٧", "الرعد ٥", "الحجر ١", "الإسراء ١",
    "الكهف ٧٥", "الأنبياء ١", "المؤمنون ١", "الفرقان ٢١", "النمل ٥٦",
    "العنكبوت ٤٦", "الأحزاب ٣١", "يس ٢٨", "الزمر ٣٢", "فصلت ٤٧",
    "الأحقاف ١٣", "الذاريات ٣١", "المجادلة ١", "الملك ١", "النبأ ١"
)

@Composable
fun KhatmaHomeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    val done = remember(tick) { UserStore.khatmaJuz() }
    val doneCount = done.size
    val pct = doneCount * 100 / 30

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
                "\u2039", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Gold,
                modifier = Modifier.clickable { onBack() }.padding(6.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("ختمة القرآن", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White, modifier = Modifier.weight(1f))
            Surface(color = Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                Text(
                    "${arNum(pct)}٪", color = Gold, fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        Surface(color = NavyCard, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(arNum(doneCount), color = Teal, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                    Text(
                        " / ${arNum(30)} جزء", color = TextSoft, fontFamily = CairoFamily, fontSize = 13.sp,
                        modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { doneCount.toFloat() / 30f },
                    color = Teal, trackColor = Navy.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (doneCount == 0) "اضغط على أي جزء لتحديده كمقروء. الختمة بتتابع معاك جزء جزء لحد ما تخلص القرآن كامل."
                    else if (doneCount >= 30) "ما شاء الله! ختمت القرآن كامل. اضغط «ختمت الختمة» لتسجيلها وبدء ختمة جديدة."
                    else "فاضل عليك ${arNum(30 - doneCount)} جزء لختم القرآن. خليك مستمر كل يوم ولو ورد صغير.",
                    color = TextSoft, fontFamily = CairoFamily, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        Text("الأجزاء الثلاثون", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Gold)
        Spacer(Modifier.height(8.dp))

        for (row in 0 until 6) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                for (col in 0 until 5) {
                    val j = row * 5 + col + 1
                    val on = j in done
                    Surface(
                        color = if (on) Teal else NavyCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).clickable { UserStore.toggleKhatmaJuz(j); tick++ }
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(arNum(j), color = if (on) Color.White else Gold, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                KHATMA_JUZ_STARTS[j - 1], color = if (on) Color.White.copy(alpha = 0.85f) else TextSoft,
                                fontFamily = CairoFamily, fontSize = 8.sp, maxLines = 1, textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    if (UserStore.completeKhatma()) {
                        tick++
                        Toast.makeText(context, "ما شاء الله، تم تسجيل الختمة ${arNum(UserStore.khatmaCount())}", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = doneCount >= 30,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black, disabledContainerColor = NavyCard, disabledContentColor = TextSoft),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) { Text("ختمت الختمة", fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            Button(
                onClick = { UserStore.resetKhatma(); tick++ },
                colors = ButtonDefaults.buttonColors(containerColor = NavyCard, contentColor = Gold),
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) { Text("ختمة جديدة", fontFamily = CairoFamily, fontSize = 13.sp) }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KhatmaStat("ختمات مكتملة", arNum(UserStore.khatmaCount()), Modifier.weight(1f))
            KhatmaStat("آيات مقروءة", arNum(UserStore.readingTotalAyat()), Modifier.weight(1f))
            KhatmaStat("أيام متتالية", arNum(UserStore.readingStreak()), Modifier.weight(1f))
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun KhatmaStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Teal, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = TextSoft, fontFamily = CairoFamily, fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}
