package io.github.batmancpu.watchcompanion

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
internal fun WatchFacePreview(bitmap: Bitmap?, crop: FaceCrop, onCrop: (FaceCrop) -> Unit) {
    val latestCrop by rememberUpdatedState(crop)
    val latestUpdate by rememberUpdatedState(onCrop)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.width(76.dp).height(30.dp).background(Color(0xff24262a), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.width(212.dp).background(Color(0xff17191d), RoundedCornerShape(38.dp)).padding(12.dp)) {
                Canvas(Modifier.fillMaxWidth().aspectRatio(FaceLab.PREVIEW_WIDTH.toFloat() / FaceLab.PREVIEW_HEIGHT)
                    .clip(RoundedCornerShape(28.dp)).background(Color(0xff151f27))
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
            Box(Modifier.width(8.dp).height(38.dp).background(Color(0xff34363b), RoundedCornerShape(4.dp)))
        }
        Box(Modifier.width(76.dp).height(30.dp).background(Color(0xff24262a), RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)))
    }
    if (bitmap != null) {
        Text("Pinch to zoom, drag to position")
        Text("Zoom")
        Slider(value = crop.zoom, onValueChange = { onCrop(crop.copy(zoom = it)) }, valueRange = 1f..5f)
        Text("Horizontal position")
        Slider(value = crop.x, onValueChange = { onCrop(crop.copy(x = it)) }, valueRange = -1f..1f)
        Text("Vertical position")
        Slider(value = crop.y, onValueChange = { onCrop(crop.copy(y = it)) }, valueRange = -1f..1f)
        OutlinedButton(onClick = { onCrop(FaceCrop()) }) { Text("Reset crop") }
    }
}
