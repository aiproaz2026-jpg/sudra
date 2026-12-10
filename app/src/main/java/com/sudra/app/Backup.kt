package com.sudra.app

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File

/** صف النسخ الاحتياطي: تصدير بيانات المستخدم كملف JSON ومشاركته، واستيراد نسخة من ملف. */
@Composable
fun BackupRow(onImported: () -> Unit) {
    val ctx = LocalContext.current
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val n = UserStore.importJson(text)
                if (n < 0) Toast.makeText(ctx, "ملف النسخة الاحتياطية غير صالح", Toast.LENGTH_SHORT).show()
                else {
                    PrayerReminder.reschedule(ctx)
                    DailyAyahReminder.reschedule(ctx)
                    Toast.makeText(ctx, "تم استيراد ${arNum(n)} إعداد بنجاح", Toast.LENGTH_SHORT).show()
                    onImported()
                }
            } catch (_: Exception) {
                Toast.makeText(ctx, "فشل الاستيراد", Toast.LENGTH_SHORT).show()
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
            selected = false,
            onClick = {
                try {
                    val dir = File(ctx.cacheDir, "share")
                    dir.mkdirs()
                    File(dir, "sudra_backup.json").writeText(UserStore.exportJson())
                    val uri: Uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", File(dir, "sudra_backup.json"))
                    val it = Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    ctx.startActivity(Intent.createChooser(it, "مشاركة النسخة الاحتياطية"))
                } catch (_: Exception) {
                    Toast.makeText(ctx, "فشل التصدير", Toast.LENGTH_SHORT).show()
                }
            },
            label = { Text("تصدير نسخة", fontFamily = CairoFamily, fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(containerColor = NavyCard, labelColor = Color(0xFF9DB1C9))
        )
        FilterChip(
            selected = false,
            onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
            label = { Text("استيراد نسخة", fontFamily = CairoFamily, fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(containerColor = NavyCard, labelColor = Color(0xFF9DB1C9))
        )
    }
}
