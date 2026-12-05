package io.github.batmancpu.watchcompanion

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

// Approximate, local illustration of the documented T700 Pro Max shape.
// No connection, watch-side drawing or transfer capability.
@Composable
internal fun WatchDeviceFrame(
    width: Int,
    height: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val body = RoundedCornerShape(38.dp)
    val screen = RoundedCornerShape(28.dp)
    val strap = RoundedCornerShape(10.dp)
    val strapBrush = Brush.horizontalGradient(listOf(
        Color(0xFF14171C), Color(0xFF353A43), Color(0xFF20242C), Color(0xFF14171C)
    ))
    BoxWithConstraints(modifier.widthIn(max = 236.dp).fillMaxWidth()) {
        val caseWidth = (maxWidth - 18.dp).coerceAtLeast(64.dp)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.width(caseWidth * .44f).height(32.dp).background(strapBrush, strap)
                .border(1.dp, Color(0xFF414650), strap))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Spacer(Modifier.width(9.dp))
                Box(Modifier.width(caseWidth).background(
                    Brush.linearGradient(listOf(Color(0xFF7D828A), Color(0xFF282C33),
                        Color(0xFF101218), Color(0xFF575F6B))), body
                ).border(1.dp, Color(0xFF6C737F), body).padding(5.dp)) {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF07090D), RoundedCornerShape(33.dp)).padding(7.dp)) {
                        Box(Modifier.fillMaxWidth().aspectRatio(width.coerceAtLeast(1).toFloat() / height.coerceAtLeast(1))
                            .clip(screen).background(
                                Brush.linearGradient(listOf(Color(0xFF1A2B44), Color(0xFF0D1420)))
                            ), content = content)
                    }
                }
                Box(Modifier.width(9.dp).height(30.dp).background(
                    Brush.verticalGradient(listOf(Color(0xFF9297A1), Color(0xFF3D444F), Color(0xFF676F7A))),
                    RoundedCornerShape(4.dp)
                ))
            }
            Box(Modifier.width(caseWidth * .44f).height(32.dp).background(strapBrush, strap)
                .border(1.dp, Color(0xFF414650), strap))
        }
    }
}

@Composable
internal fun WatchFacePreview(bitmap: Bitmap?, crop: FaceCrop, width: Int, height: Int, onCrop: (FaceCrop) -> Unit) {
    val latestCrop by rememberUpdatedState(crop)
    val latestUpdate by rememberUpdatedState(onCrop)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        WatchDeviceFrame(width, height) {
            Canvas(Modifier.matchParentSize()
                .pointerInput(bitmap) {
                if (bitmap != null) detectTransformGestures { _, pan, zoom, _ ->
                    val old = latestCrop
                    val nextZoom = (old.zoom * zoom).coerceIn(1f, 5f)
                    val rect = FaceLab.cropRect(bitmap.width, bitmap.height, size.width.toFloat(), size.height.toFloat(), old.copy(zoom = nextZoom))
                    val dx = ((rect.width - size.width) / 2f).coerceAtLeast(1f)
                    val dy = ((rect.height - size.height) / 2f).coerceAtLeast(1f)
                    latestUpdate(FaceCrop(nextZoom, (old.x + pan.x / dx).coerceIn(-1f, 1f), (old.y + pan.y / dy).coerceIn(-1f, 1f)))
                }
            }) {
            if (bitmap != null) drawIntoCanvas { FaceLab.draw(it.nativeCanvas, bitmap, size.width, size.height, crop) }
            }
        }
    }
    if (bitmap != null) {
        Text("Pinch to zoom, drag to position")
        PhoneCropSlider("Zoom", crop.zoom, 1f..5f, String.format(java.util.Locale.getDefault(), "%.1f×", crop.zoom)) { onCrop(crop.copy(zoom = it)) }
        PhoneCropSlider("Horizontal position", crop.x, -1f..1f, "${(crop.x * 100).toInt()}%") { onCrop(crop.copy(x = it)) }
        PhoneCropSlider("Vertical position", crop.y, -1f..1f, "${(crop.y * 100).toInt()}%") { onCrop(crop.copy(y = it)) }
        GlassOutlineButton(onClick = { onCrop(FaceCrop()) }) { Text("Reset crop") }
    }
}
