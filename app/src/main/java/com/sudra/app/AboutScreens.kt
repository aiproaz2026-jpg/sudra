@file:OptIn(ExperimentalMaterial3Api::class)

package com.sudra.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val sources = listOf(
        Triple("الأدعية القرآنية", "٦٤ دعاءً منتقاة من آيات القرآن بنصها العثماني (رواية حفص عن عاصم) مع سياق كل دعاء.", ""),
        Triple("المصحف الشريف", "النص العثماني (رواية حفص عن عاصم) مُخزَّن كاملًا داخل التطبيق ويعمل دون إنترنت.", ""),
        Triple("التلاوات", "تلاوات جويدية لـ ١١ قارئًا من متجري التلاوات المفتوح، مع تحميل للتلاوات المختارة للاستماع دون إنترنت.", ""),
        Triple("التفاسير", "التفسير الميسر، تفسير الجلالين، وعشرِ تفسيرات موثوقة أخرى (الطبري، القرطبي، ابن كثير، السعدي، البغوي، التحرير والتنوير، الوسيط، المختصر، روح المعاني، الموسوعة المأثورة).", ""),
        Triple("الترجمات", "١٣ ترجمة رسمية معتمدة للقرآن الكريم بمقارنة كل الترجمات بضغطة واحدة.", ""),
        Triple("الأحاديث", "الكتب الستة كاملة والموطأ والأربعون النووية والأربعون قدسيّة (مصدر مفتوح موثّق)، مع الترجمة الإنجليزية لكل حديث.", ""),
        Triple("أسباب النزول", "٢٧٦ سببًا لنزول الآيات موثقة من كتب أسباب النزول المعتمدة.", ""),
        Triple("القراءات العشر", "فرش القراء من كتاب «النشر في القراءات العشر» لابن الجزري: ٢٢٧٠ موضع خلاف مع روايتي الشاطبية والدرة.", ""),
        Triple("مشكاة القرآن", "التقسيم الموضوعي لآيات القرآن من التفسير الموضوعي للحافظ المتقن: ١١٤٩ موضوعًا في ٧ عائلات و٢١ تصنيفًا.", ""),
        Triple("مواقيت الصلاة والقبلة", "حساب فلكي دقيق داخل التطبيق دون أي إنترنت، وضوابط الأزمان النهارية والشفق القطبي.", "")
    )
    Column(
        Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Text("‹", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Text("حول سُدرة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Gold)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.size(112.dp).background(Gold.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.sudra_splash_emblem),
                    contentDescription = "شعار سُدرة",
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(14.dp))
            Text("سُدرة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("الإصدار ٠.٨.٠", fontFamily = uiFont(), fontSize = 13.sp, color = TextSoft)
            Spacer(Modifier.height(16.dp))
            Surface(color = NavyCard, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Built and programmed by", fontFamily = uiFont(), fontSize = 13.sp, color = TextSoft)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "ABD.ALLAH ZOHAIR OMARA",
                        fontFamily = uiFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Gold
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("مصادر المحتوى والتراخيص", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
            Spacer(Modifier.height(12.dp))
            sources.forEachIndexed { i, (title, desc, _) ->
                Surface(color = NavyCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(26.dp).background(Gold.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
                                Text(arNum(i + 1), color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(title, color = Color.White, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(desc, color = TextSoft, fontFamily = uiFont(), fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(color = Gold.copy(alpha = 0.10f), shape = RoundedCornerShape(16.dp)) {
                Text(
                    "النصوص القرآنية والمحتوى الشرعي من مصادر رسمية موثوقة، وجميع المصادر مفتوحة ومُسندة بأذونها. نسأل الله أن يُجزي كل من خدم هذا العمل خيرًا.",
                    color = Gold,
                    fontFamily = uiFont(),
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
