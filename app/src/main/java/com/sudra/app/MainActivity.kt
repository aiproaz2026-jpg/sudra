@file:OptIn(ExperimentalTextApi::class)

package com.sudra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

val Navy = Color(0xFF0C1A2E)
val NavyCard = Color(0xFF16273F)
val Gold = Color(0xFFE4B23E)
val Teal = Color(0xFF2ED0BE)
val TextSoft = Color(0xFF9DB1C9)

val ElMessiriFamily = FontFamily(
    Font(
        R.font.elmessiri,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        R.font.elmessiri,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        R.font.elmessiri,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { AyahWidget.push(this) } catch (_: Exception) {}
        UserStore.init(this)
        setContent { SudraApp() }
    }
}

@Composable
fun SudraApp() {
    val context = LocalContext.current
    var stage by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        delay(3000)
        stage = 1
        delay(1800)
        stage = 2
    }
    if (stage >= 2) {
        LaunchedEffect(Unit) { QuranData.load(context) }
        SudraShell()
    } else {
        when (stage) {
            0 -> CreditSplashScreen()
            else -> LogoSplashScreen()
        }
    }
}

@Composable
fun CreditSplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sudra_splash_emblem),
            contentDescription = null,
            modifier = Modifier.size(200.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = "Built and programmed by",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = Color(0xFF6E6E6E)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "ABD.ALLAH ZOHAIR OMARA",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 34.sp,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LogoSplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sudra_splash_emblem),
            contentDescription = null,
            modifier = Modifier.size(150.dp)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "سُدرة",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 44.sp,
            color = Gold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "S U D R A",
            fontFamily = ElMessiriFamily,
            fontSize = 14.sp,
            color = Gold
        )
    }
}

data class Section(val title: String, val subtitle: String)

@Composable
fun HomeScreen(onOpenQuran: () -> Unit, onOpenHadith: () -> Unit, onOpenStories: () -> Unit = {}, onOpenRamadan: () -> Unit = {}) {
    val sections = listOf(
        Section("القرآن الكريم", "المصحف الكامل · تفسير الميسر والجلالين · بحث"),
        Section("التفسير", "تفاسير موثوقة لكل آية"),
        Section("الأحاديث", "أحاديث صحيحة مصنفة"),
        Section("القصص", "قصص القرآن والصحابة والسيرة"),
        Section("مواقيت الصلاة", "المواقيت والقبلة"),
        Section("السبحة", "مسبحة إلكترونية"),
        Section("الحفظ", "وضع الحفظ والمراجعة"),
        Section("رمضان", "التاريخ الهجري وجدول الإمساك والإفطار")
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Image(
            painter = painterResource(id = R.drawable.sudra_splash_emblem),
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "سُدرة",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            color = Gold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "القرآن والأحاديث والقصص متاحة الآن · باقي الأقسام قيد البناء",
            fontFamily = ElMessiriFamily,
            fontSize = 13.sp,
            color = TextSoft
        )
        Spacer(modifier = Modifier.height(24.dp))
        sections.forEach { section ->
            val active = section.title == "القرآن الكريم" || section.title == "الأحاديث" || section.title == "القصص" || section.title == "رمضان"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(NavyCard, RoundedCornerShape(16.dp))
                    .then(
                        if (section.title == "القرآن الكريم") Modifier.clickable { onOpenQuran() }
                        else if (section.title == "الأحاديث") Modifier.clickable { onOpenHadith() }
                        else if (section.title == "القصص") Modifier.clickable { onOpenStories() }
                        else if (section.title == "رمضان") Modifier.clickable { onOpenRamadan() }
                        else Modifier
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = section.title,
                        fontFamily = ElMessiriFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = section.subtitle,
                        fontFamily = ElMessiriFamily,
                        fontSize = 12.sp,
                        color = TextSoft
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (active) "افتح" else "قريبًا",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Gold
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
