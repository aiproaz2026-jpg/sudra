@file:OptIn(ExperimentalTextApi::class)

package com.sudra.app

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

val CairoFamily = FontFamily(
    Font(
        R.font.cairo,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        R.font.cairo,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        R.font.cairo,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

val QuranFamily = FontFamily(
    Font(R.font.amiriquran, weight = FontWeight.Normal)
)

val RuqaaFamily = FontFamily(
    Font(R.font.arefruqaa, weight = FontWeight.Normal),
    Font(R.font.aref_ruqaa_bold, weight = FontWeight.Bold)
)

val KufiFamily = FontFamily(
    Font(R.font.notokufi, weight = FontWeight.Normal),
    Font(R.font.notokufi, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

@Composable
fun ayahFont(): FontFamily = when (UserStore.fontChoice) {
    1 -> RuqaaFamily
    2 -> KufiFamily
    3 -> CairoFamily
    else -> QuranFamily
}

/** خط الواجهة العامة (غير نص المصحف): يتبع اختيار المستخدم من الإعدادات. */
@Composable
fun uiFont(): FontFamily = when (UserStore.uiFontChoice) {
    1 -> RuqaaFamily
    2 -> KufiFamily
    else -> CairoFamily
}
