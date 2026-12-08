package com.sudra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SudraApp() }
    }
}

@Composable
fun SudraApp() {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(3000)
        showSplash = false
    }
    if (showSplash) {
        SplashScreen()
    } else {
        HomePlaceholder()
    }
}

@Composable
fun SplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Built and programmed by",
            fontSize = 20.sp,
            color = Color(0xFF616161)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "ABD.ALLAH ZOHAIR OMARA",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun HomePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07231B)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "سُدرة", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "النسخة الأولى قريبًا", fontSize = 18.sp, color = Color(0xFFE8C864))
    }
}
