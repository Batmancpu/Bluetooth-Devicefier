package io.github.batmancpu.watchcompanion

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Local GPU display lists only: no screenshot bitmap, file, network or watch IO.
 * Only the page (never the navigation itself) is recorded, preventing recursion.
 */
internal class PhoneBackdrop(val source: GraphicsLayer) {
    var sourceOrigin by mutableStateOf(Offset.Zero)
}

@Composable
internal fun rememberPhoneBackdrop(enabled: Boolean): PhoneBackdrop? {
    if (!enabled || Build.VERSION.SDK_INT < 31) return null
    val source = rememberGraphicsLayer()
    return remember(source) { PhoneBackdrop(source) }
}

internal fun Modifier.capturePhoneBackdrop(backdrop: PhoneBackdrop?, base: Color, accent: Color): Modifier {
    if (backdrop == null) return this
    return onGloballyPositioned { backdrop.sourceOrigin = it.positionInRoot() }
        .drawWithContent {
            if (size.width < 1f || size.height < 1f) {
                drawContent()
            } else {
                backdrop.source.record {
                    drawRect(base)
                    drawRect(Brush.verticalGradient(listOf(accent.copy(alpha = .42f), base, base)))
                    this@drawWithContent.drawContent()
                }
                drawLayer(backdrop.source)
            }
        }
}

internal fun Modifier.samplePhoneBackdrop(backdrop: PhoneBackdrop?): Modifier {
    if (backdrop == null) return this
    return composed {
        val sample = rememberGraphicsLayer()
        var origin by remember { mutableStateOf(Offset.Zero) }
        Modifier.onGloballyPositioned { origin = it.positionInRoot() }.drawWithContent {
            if (size.width >= 1f && size.height >= 1f && backdrop.source.size != IntSize.Zero) {
                val offset = origin - backdrop.sourceOrigin
                val radius = 12.dp.toPx()
                // RenderEffect affects this small glass layer, not foreground labels.
                sample.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
                sample.record {
                    translate(-offset.x, -offset.y) { drawLayer(backdrop.source) }
                }
                drawLayer(sample)
            }
            drawContent()
        }
    }
}
