package io.github.batmancpu.watchcompanion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

// Original, procedural phone-only artwork. No network, files or BLE operations.
internal enum class LocalWallpaper(val title: String, val top: Long, val bottom: Long, val accent: Long) {
    OBSIDIAN("Obsidian", 0xFF080B12, 0xFF353D50, 0xFF8E9EB9),
    SAPPHIRE("Sapphire", 0xFF0C173E, 0xFF537BE0, 0xFFA9D8FF),
    AURORA("Aurora", 0xFF102B30, 0xFF388E8A, 0xFFB0F6CB),
    PEARL("Pearl", 0xFF7B869D, 0xFFE5D9E5, 0xFFFFF7EE),
    EMBER("Ember", 0xFF341921, 0xFFAD5A56, 0xFFFFBD91),
    MIDNIGHT("Midnight", 0xFF131229, 0xFF48417D, 0xFFC0ACFE)
}

internal object LocalWallpaperArt {
    fun create(preset: LocalWallpaper): Bitmap {
        val width = FaceLab.PREVIEW_WIDTH * 2
        val height = FaceLab.PREVIEW_HEIGHT * 2
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
            preset.top.toInt(), preset.bottom.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
        paint.color = preset.accent.toInt()
        paint.alpha = 46
        canvas.drawCircle(width * .83f, height * .78f, width * .48f, paint)
        paint.alpha = 30
        canvas.drawCircle(width * .08f, height * .2f, width * .30f, paint)
        paint.alpha = 100
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f
        canvas.drawCircle(width * .83f, height * .78f, width * .48f, paint)
        return bitmap
    }
}

@Composable
internal fun LocalWallpaperGallery(selectedName: String?, available: Boolean, onSelect: (LocalWallpaper) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LocalWallpaper.values().toList().chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { preset ->
                    val selected = selectedName == preset.title
                    val shape = RoundedCornerShape(18.dp)
                    Column(Modifier.weight(1f).clip(shape)
                        .selectable(selected = selected, enabled = available, role = Role.RadioButton, onClick = { onSelect(preset) })
                        .background(colors.surfaceVariant.copy(alpha = .52f))
                        .border(1.dp, if (selected) colors.primary else colors.outline.copy(alpha = .20f), shape)
                        .padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.fillMaxWidth().aspectRatio(240f / 286f).clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(Color(preset.top), Color(preset.bottom))))) {
                            Box(Modifier.align(Alignment.BottomEnd).fillMaxWidth(.66f).aspectRatio(1f)
                                .background(Color(preset.accent).copy(alpha = .20f), RoundedCornerShape(100)))
                        }
                        Text(preset.title, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
