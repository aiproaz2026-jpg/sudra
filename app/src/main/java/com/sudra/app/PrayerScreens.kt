package com.sudra.app

import android.content.Context
import android.Manifest
import android.os.Build
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlinx.coroutines.delay

private val prayerNames = listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")

@Composable
fun PrayerTimesScreen(onOpenQibla: () -> Unit, onOpenMonth: () -> Unit = {}, onBack: () -> Unit) {
    var cityIdx by remember { mutableStateOf(UserStore.cityIndex) }
    var showCities by remember { mutableStateOf(false) }
    var method by remember { mutableStateOf(UserStore.prayerMethod) }
    var nowMinute by remember { mutableStateOf(currentMinuteOfDay()) }
    val alertCtx = LocalContext.current
    var alerts by remember { mutableStateOf(UserStore.prayerAlerts) }
    var preAlert by remember { mutableStateOf(UserStore.prayerPreAlert) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            alerts = false
            UserStore.prayerAlerts = false
            PrayerReminder.cancel(alertCtx)
        }
    }
    LaunchedEffect(alerts) { if (alerts) PrayerReminder.reschedule(alertCtx) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30000)
            nowMinute = currentMinuteOfDay()
        }
    }
    val city = PrayerEngine.cities[cityIdx.coerceIn(0, PrayerEngine.cities.size - 1)]
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val tz = PrayerEngine.zoneOffsetHours(city.zone, year, month, day)
    val fajrA = if (method == 0) 19.5 else 18.0
    val ishaA = if (method == 0) 17.5 else 17.0
    val times = remember(cityIdx, method, year, month, day) {
        PrayerEngine.times(year, month, day, city.lat, city.lon, tz, fajrA, ishaA)
    }
    val minutes = times.map { ((it * 60.0).toInt() + 1440) % 1440 }
    val nextIdx = minutes.indexOfFirst { it > nowMinute }
    val nextPrayer = if (nextIdx >= 0) nextIdx else 0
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
                text = "مواقيت الصلاة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "القبلة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier
                    .clickable { onOpenQibla() }
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "التقويم",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Teal,
                modifier = Modifier
                    .clickable { onOpenMonth() }
                    .padding(6.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = city.name, fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Gold)
                Text(text = "الوقت المتبقي للـ" + prayerNames[nextPrayer] + ": " + remainingText(minutes[nextPrayer], nowMinute), fontFamily = uiFont(), fontSize = 12.sp, color = TextSoft)
            }
            TextButton(onClick = { showCities = true }) {
                Text(text = "تغيير المدينة", fontFamily = ElMessiriFamily, color = Teal)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
            TextButton(onClick = { method = 0; UserStore.prayerMethod = 0; if (UserStore.prayerAlerts) PrayerReminder.reschedule(alertCtx) }) {
                Text(text = if (method == 0) "الهيئة المصرية ✓" else "الهيئة المصرية", fontFamily = ElMessiriFamily, color = if (method == 0) Gold else TextSoft)
            }
            TextButton(onClick = { method = 1; UserStore.prayerMethod = 1; if (UserStore.prayerAlerts) PrayerReminder.reschedule(alertCtx) }) {
                Text(text = if (method == 1) "رابطة العالم ✓" else "رابطة العالم", fontFamily = ElMessiriFamily, color = if (method == 1) Gold else TextSoft)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(NavyCard, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "تنبيهات الصلاة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                Text(text = "إشعار عند كل موعد صلاة حسب مدينتك", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
            }
            Switch(
                checked = alerts,
                onCheckedChange = { on ->
                    if (on) {
                        val granted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(alertCtx, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            alerts = true
                            UserStore.prayerAlerts = true
                            PrayerReminder.reschedule(alertCtx)
                        } else {
                            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        alerts = false
                        UserStore.prayerAlerts = false
                        PrayerReminder.cancel(alertCtx)
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        if (alerts) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(text = "تنبيه قبل الصلاة", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "بدون", 10 to "قبل ١٠ دقائق", 30 to "قبل ٣٠ دقيقة").forEach { opt ->
                        val on = preAlert == opt.first
                        Text(
                            text = opt.second,
                            fontFamily = uiFont(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (on) Color.Black else Gold,
                            modifier = Modifier
                                .background(if (on) Gold else Navy.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable {
                                    preAlert = opt.first
                                    UserStore.prayerPreAlert = opt.first
                                    if (UserStore.prayerAlerts) PrayerReminder.reschedule(alertCtx)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        var adhkarOn by remember { mutableStateOf(UserStore.adhkarAlerts) }
        var adhkarM by remember { mutableStateOf(UserStore.adhkarMorningMin) }
        var adhkarE by remember { mutableStateOf(UserStore.adhkarEveningMin) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(NavyCard, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(text = "تنبيهات الأذكار", fontFamily = ElMessiriFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Text(text = "تنبيه يومي بأذكار الصباح والمساء", fontFamily = uiFont(), fontSize = 11.sp, color = TextSoft)
                }
                Switch(
                    checked = adhkarOn,
                    onCheckedChange = { on ->
                        if (on) {
                            val granted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(alertCtx, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                adhkarOn = true
                                UserStore.adhkarAlerts = true
                                AdhkarReminder.schedule(alertCtx)
                            } else {
                                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            adhkarOn = false
                            UserStore.adhkarAlerts = false
                            AdhkarReminder.cancel(alertCtx)
                        }
                    }
                )
            }
            if (adhkarOn) {
                Spacer(modifier = Modifier.height(8.dp))
                listOf(true to adhkarM, false to adhkarE).forEach { (morning, mins) ->
                    val h = mins / 60
                    val m = mins % 60
                    val label = if (morning) "أذكار الصباح" else "أذكار المساء"
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            val dlg = android.app.TimePickerDialog(alertCtx, { _, hh, mm ->
                                val v = hh * 60 + mm
                                if (morning) { adhkarM = v; UserStore.adhkarMorningMin = v } else { adhkarE = v; UserStore.adhkarEveningMin = v }
                                if (UserStore.adhkarAlerts) AdhkarReminder.schedule(alertCtx)
                            }, h, m, true)
                            dlg.show()
                        }.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, fontFamily = ElMessiriFamily, fontSize = 14.sp, color = Color.White)
                        Text(text = String.format("%02d:%02d", h, m).map { c -> if (c.isDigit()) arNum(c.toString().toInt()) else c.toString() }.joinToString(""), fontFamily = uiFont(), fontSize = 13.sp, color = Gold)
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(NavyCard, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            for (i in 0 until 6) {
                val active = i == nextPrayer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prayerNames[i],
                        fontFamily = ElMessiriFamily,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = if (active) 17.sp else 15.sp,
                        color = if (active) Gold else Color.White
                    )
                    Text(
                        text = PrayerEngine.fmt(times[i]),
                        fontFamily = ElMessiriFamily,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = if (active) 17.sp else 15.sp,
                        color = if (active) Gold else TextSoft
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "المواقيت محسوبة أوفلاين بالكامل حسب إحداثيات المدينة المختارة",
            fontFamily = uiFont(),
            fontSize = 11.sp,
            color = TextSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )
    }
    if (showCities) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).clickable { showCities = false }, contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = "اختر المدينة",
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Gold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
                LazyColumn(modifier = Modifier.height(430.dp)) {
                    items(PrayerEngine.cities) { c ->
                        val idx = PrayerEngine.cities.indexOf(c)
                        Text(
                            text = c.name + if (idx == cityIdx) "  ✓" else "",
                            fontFamily = ElMessiriFamily,
                            fontWeight = if (idx == cityIdx) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 15.sp,
                            color = if (idx == cityIdx) Gold else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    cityIdx = idx
                                    UserStore.cityIndex = idx
                                    showCities = false
                                    if (UserStore.prayerAlerts) PrayerReminder.reschedule(alertCtx)
                                }
                                .padding(horizontal = 22.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun currentMinuteOfDay(): Int {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
}

private fun remainingText(targetMin: Int, nowMin: Int): String {
    var diff = targetMin - nowMin
    if (diff < 0) diff += 1440
    val h = diff / 60
    val m = diff % 60
    return if (h > 0) h.toString() + " س و" + m + " د" else m.toString() + " دقيقة"
}

@Composable
fun QiblaScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val city = PrayerEngine.cities[UserStore.cityIndex.coerceIn(0, PrayerEngine.cities.size - 1)]
    val bearing = remember(cityIdxKey()) { PrayerEngine.qiblaBearing(city.lat, city.lon) }
    var azimuth by remember { mutableStateOf(0f) }
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gVals = FloatArray(3)
        val mVals = FloatArray(3)
        val rMat = FloatArray(9)
        val orient = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                when (e.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, e.values)
                        SensorManager.getOrientation(rMat, orient)
                        azimuth = Math.toDegrees(orient[0].toDouble()).toFloat()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(e.values, 0, gVals, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gVals, mVals)) {
                            SensorManager.getOrientation(rMat, orient)
                            azimuth = Math.toDegrees(orient[0].toDouble()).toFloat()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(e.values, 0, mVals, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gVals, mVals)) {
                            SensorManager.getOrientation(rMat, orient)
                            azimuth = Math.toDegrees(orient[0].toDouble()).toFloat()
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        val rot = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (rot != null) {
            sm.registerListener(listener, rot, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (acc != null) sm.registerListener(listener, acc, SensorManager.SENSOR_DELAY_UI)
            if (mag != null) sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm.unregisterListener(listener) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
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
                text = "اتجاه القبلة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = city.name + " · " + Math.round(bearing).toInt().toString() + "°",
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Teal
        )
        Spacer(modifier = Modifier.height(18.dp))
        QiblaDial(azimuth = azimuth, bearing = bearing.toFloat())
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "امسك الجهاز أفقيًا ولف لحد ما السهم يبص على الأعلى",
            fontFamily = uiFont(),
            fontSize = 13.sp,
            color = TextSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 30.dp)
        )
    }
}

private fun cityIdxKey(): Int = UserStore.cityIndex

@Composable
private fun QiblaDial(azimuth: Float, bearing: Float) {
    val delta = bearing - azimuth
    Canvas(modifier = Modifier.size(250.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f - 12f
        drawCircle(color = NavyCard, radius = r, center = Offset(cx, cy))
        drawCircle(color = Gold.copy(alpha = 0.4f), radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))
        for (i in 0 until 12) {
            rotate(degrees = i * 30f, pivot = Offset(cx, cy)) {
                drawLine(
                    color = TextSoft.copy(alpha = 0.5f),
                    start = Offset(cx, cy - r + 10f),
                    end = Offset(cx, cy - r + 26f),
                    strokeWidth = 3f
                )
            }
        }
        rotate(degrees = delta, pivot = Offset(cx, cy)) {
            drawLine(
                color = Gold,
                start = Offset(cx, cy + r * 0.55f),
                end = Offset(cx, cy - r * 0.7f),
                strokeWidth = 10f
            )
            drawCircle(color = Gold, radius = 14f, center = Offset(cx, cy - r * 0.7f))
        }
        drawCircle(color = Teal, radius = 8f, center = Offset(cx, cy))
    }
}

@Composable
fun TasbihScreen(onBack: () -> Unit) {
    var count by remember { mutableStateOf(UserStore.tasbihCount) }
    var target by remember { mutableStateOf(UserStore.tasbihTarget) }
    val targets = listOf(33, 99, 100, 1000)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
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
                text = "السبحة",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "تصفير",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Teal,
                modifier = Modifier
                    .clickable {
                        count = 0
                        UserStore.tasbihCount = 0
                    }
                    .padding(6.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            targets.forEach { t ->
                Text(
                    text = arNum(t),
                    fontFamily = ElMessiriFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (target == t) Gold else TextSoft,
                    modifier = Modifier
                        .background(if (target == t) Gold.copy(alpha = 0.14f) else NavyCard, RoundedCornerShape(20.dp))
                        .clickable {
                            target = t
                            UserStore.tasbihTarget = t
                            count = 0
                            UserStore.tasbihCount = 0
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = arNum(count),
            fontFamily = ElMessiriFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 76.sp,
            color = Gold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "من " + arNum(target) + " · الإجمالي " + arNum(UserStore.tasbihTotal),
            fontFamily = uiFont(),
            fontSize = 13.sp,
            color = TextSoft
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(190.dp)
                .background(Gold.copy(alpha = 0.10f), CircleShape)
                .clickable {
                    count += 1
                    UserStore.tasbihCount = count
                    UserStore.tasbihTotal = UserStore.tasbihTotal + 1
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "سَبِّح",
                fontFamily = ElMessiriFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = Gold
            )
        }
    }
}
