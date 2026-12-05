package io.github.batmancpu.watchcompanion

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Phone-only glass foundation. No device state, permissions or BLE dependencies.
// Lightweight layered gradients work on API 26+ without a shader dependency.
internal enum class PhoneAppearance(val title: String) {
    SYSTEM("System"), LIGHT("Light"), DARK("Dark")
}

internal val LocalPhoneReducedMotion = staticCompositionLocalOf { false }

@Composable
internal fun BRLiquidTheme(appearance: PhoneAppearance = PhoneAppearance.SYSTEM, reducedMotion: Boolean = false, content: @Composable () -> Unit) {
    val dark = when (appearance) {
        PhoneAppearance.SYSTEM -> isSystemInDarkTheme()
        PhoneAppearance.LIGHT -> false
        PhoneAppearance.DARK -> true
    }
    val colors = if (dark) darkColorScheme(
        primary = Color(0xFFA5CAFF), onPrimary = Color(0xFF102B50),
        primaryContainer = Color(0xFF243F64), onPrimaryContainer = Color(0xFFD9E9FF),
        background = Color(0xFF090E17), onBackground = Color(0xFFF0F4FA),
        surface = Color(0xFF182333), onSurface = Color(0xFFF0F4FA),
        surfaceVariant = Color(0xFF243247), onSurfaceVariant = Color(0xFFB7C5D8),
        outline = Color(0xFF8195AD)
    ) else lightColorScheme(
        primary = Color(0xFF225CA7), onPrimary = Color.White,
        primaryContainer = Color(0xFFD6E5FD), onPrimaryContainer = Color(0xFF102E58),
        background = Color(0xFFF2F5FA), onBackground = Color(0xFF192636),
        surface = Color(0xFFFCFDFF), onSurface = Color(0xFF192636),
        surfaceVariant = Color(0xFFE1E9F4), onSurfaceVariant = Color(0xFF42556D),
        outline = Color(0xFF657C98)
    )
    MaterialTheme(colorScheme = colors) {
        Box(Modifier.fillMaxSize().background(colors.background).background(
            Brush.verticalGradient(listOf(colors.primaryContainer.copy(alpha = if (dark) .42f else .72f), colors.background, colors.background))
        )) {
            // Explicit base prevents transparent content from inheriting window color.
            CompositionLocalProvider(LocalContentColor provides colors.onBackground, LocalPhoneReducedMotion provides reducedMotion) {
                content()
            }
        }
    }
}

@Composable
internal fun GlassPanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(26.dp)
    val dark = colors.background == Color(0xFF090E17)
    Box(modifier.clip(shape).background(
        Brush.verticalGradient(listOf(colors.surface.copy(alpha = .98f),
            colors.surface.copy(alpha = .87f), colors.surfaceVariant.copy(alpha = .47f)))
    ).border(1.dp, Brush.linearGradient(listOf(
        Color.White.copy(alpha = if (dark) .24f else .92f),
        colors.outline.copy(alpha = if (dark) .30f else .18f),
        colors.outline.copy(alpha = .09f)
    )), shape)) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) { content() }
    }
}

@Composable
internal fun GlassTabBar(items: List<String>, selectedIndex: Int, backdrop: PhoneBackdrop? = null, onSelect: (Int) -> Unit) {
    if (items.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(40.dp)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        BoxWithConstraints(
            Modifier.widthIn(max = 580.dp).fillMaxWidth().shadow(6.dp, shape, clip = false).clip(shape).samplePhoneBackdrop(backdrop).background(
                Brush.verticalGradient(listOf(
                    colors.surface.copy(alpha = if (backdrop != null) .70f else 1f),
                    colors.surfaceVariant.copy(alpha = if (backdrop != null) .56f else .96f)
                ))
            ).border(1.dp, Brush.verticalGradient(listOf(colors.outline.copy(alpha = .70f), colors.outline.copy(alpha = .24f))), shape).padding(5.dp)
        ) {
            val width = maxWidth / items.size
            val reduced = LocalPhoneReducedMotion.current
            val targetOffset = width * selectedIndex.coerceIn(0, items.lastIndex)
            val offset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = if (reduced) snap() else spring(dampingRatio = .62f, stiffness = 320f),
                label = "phoneTabSelection"
            )
            Box(Modifier.matchParentSize()) {
                Box(Modifier.offset { androidx.compose.ui.unit.IntOffset(offset.roundToPx(), 0) }.width(width).fillMaxHeight()
                    .graphicsLayer {
                        val stretch = if (reduced) 0f else (kotlin.math.abs((targetOffset - offset).value) / width.value.coerceAtLeast(1f)).coerceIn(0f, 1f)
                        scaleX = 1f + stretch * .16f
                        scaleY = 1f - stretch * .08f
                    }
                    .clip(shape).background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.primaryContainer.copy(alpha = .68f))))
                    .border(1.dp, Brush.verticalGradient(listOf(colors.primary.copy(alpha = .48f), colors.primary.copy(alpha = .13f))), shape))
            }
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                items.forEachIndexed { index, title ->
                    val interactions = remember { MutableInteractionSource() }
                    val tint = if (index == selectedIndex) colors.onPrimaryContainer else colors.onSurfaceVariant
                    Column(
                        Modifier.weight(1f).heightIn(min = 58.dp).elasticPress(interactions)
                            .clip(shape)
                            .selectable(selected = index == selectedIndex, role = Role.Tab,
                                interactionSource = interactions, indication = null, onClick = { onSelect(index) })
                            .padding(horizontal = 2.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
                    ) {
                        PhoneTabIcon(index, tint)
                        Text(title, style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Normal,
                            color = tint, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
    }
}

internal data class PhoneSettingsEntry(val id: String, val title: String, val subtitle: String, val group: String, val keywords: String) {
    fun matches(query: String): Boolean = query.trim().split(Regex("\\s+")).all {
        "$title $subtitle $group $keywords".contains(it, ignoreCase = true)
    }
}

@Composable
internal fun PhoneSettingsRow(title: String, subtitle: String, kind: String, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().elasticPress(interactions).clip(RoundedCornerShape(16.dp))
        .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick).heightIn(min = 56.dp).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val colors = MaterialTheme.colorScheme
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp))
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.primaryContainer.copy(alpha = .55f))))
            .border(1.dp, colors.primary.copy(alpha = .18f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center) {
            SettingsGlyph(kind, colors.onPrimaryContainer)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun PhoneChoiceRow(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RadioButton(selected = selected, onClick = null)
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}


// The normal Material click/enable semantics still own all actions. This modifier
// only reads press state; it cannot consume a gesture or initiate a device operation.
@Composable
internal fun Modifier.elasticPress(interactions: MutableInteractionSource): Modifier {
    val pressed by interactions.collectIsPressedAsState()
    val reduced = LocalPhoneReducedMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) .965f else 1f,
        animationSpec = if (reduced) snap() else spring(dampingRatio = if (pressed) .82f else .58f, stiffness = 420f),
        label = "phoneGlassPress"
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

@Composable
internal fun GlassActionButton(onClick: () -> Unit, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    Button(onClick = onClick, enabled = enabled, interactionSource = interactions,
        modifier = Modifier.elasticPress(interactions), shape = RoundedCornerShape(50), content = content)
}

@Composable
internal fun GlassOutlineButton(onClick: () -> Unit, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    OutlinedButton(onClick = onClick, enabled = enabled, interactionSource = interactions,
        modifier = Modifier.elasticPress(interactions), shape = RoundedCornerShape(50), content = content)
}

@Composable
private fun PhoneTabIcon(index: Int, color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
        fun point(x: Float, y: Float) = Offset(x * u, y * u)
        when (index) {
            0 -> {
                drawRoundRect(color, topLeft = point(6f, 5f), size = Size(12f*u, 14f*u), cornerRadius = CornerRadius(4f*u), style = stroke)
                drawLine(color, point(9f, 2f), point(15f, 2f), 1.8f*u, StrokeCap.Round)
                drawLine(color, point(9f, 22f), point(15f, 22f), 1.8f*u, StrokeCap.Round)
                drawLine(color, point(12f, 8f), point(12f, 12f), 1.8f*u, StrokeCap.Round)
                drawLine(color, point(12f, 12f), point(15f, 13f), 1.8f*u, StrokeCap.Round)
            }
            1 -> {
                val heart = Path().apply {
                    moveTo(12f*u, 20f*u)
                    cubicTo(10f*u, 18f*u, 2f*u, 13f*u, 3f*u, 8f*u)
                    cubicTo(4f*u, 3f*u, 10f*u, 3f*u, 12f*u, 8f*u)
                    cubicTo(14f*u, 3f*u, 20f*u, 3f*u, 21f*u, 8f*u)
                    cubicTo(22f*u, 13f*u, 14f*u, 18f*u, 12f*u, 20f*u)
                    close()
                }
                drawPath(heart, color, style = stroke)
            }
            2 -> {
                drawRoundRect(color, topLeft = point(3f, 4f), size = Size(18f*u, 16f*u), cornerRadius = CornerRadius(4f*u), style = stroke)
                drawCircle(color, 2f*u, point(8f, 9f), style = stroke)
                val hills = Path().apply { moveTo(5f*u, 17f*u); lineTo(11f*u, 12f*u); lineTo(15f*u, 15f*u); lineTo(19f*u, 11f*u) }
                drawPath(hills, color, style = stroke)
            }
            else -> {
                drawCircle(color, 7f*u, point(12f, 12f), style = stroke)
                drawCircle(color, 2.5f*u, point(12f, 12f), style = stroke)
                for (i in 0..7) {
                    val angle = i * kotlin.math.PI / 4
                    val x = kotlin.math.cos(angle).toFloat()
                    val y = kotlin.math.sin(angle).toFloat()
                    drawLine(color, point(12f + 8f*x, 12f + 8f*y), point(12f + 10.5f*x, 12f + 10.5f*y), 1.8f*u, StrokeCap.Round)
                }
            }
        }
    }
}


@Composable
internal fun PhoneFrostedHeader(title: String, subtitle: String?, scroll: ScrollState,
                               onBack: (() -> Unit)?, onCopyReport: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalPhoneReducedMotion.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (onBack != null) {
            val interactions = remember { MutableInteractionSource() }
            GlassPanel(Modifier.size(48.dp).elasticPress(interactions)
                .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onBack)
                .semantics { contentDescription = "Back" }) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(22.dp)) {
                        val u = size.width / 24f
                        drawLine(colors.onSurface, Offset(14f*u,5f*u), Offset(7f*u,12f*u), 2f*u, StrokeCap.Round)
                        drawLine(colors.onSurface, Offset(7f*u,12f*u), Offset(14f*u,19f*u), 2f*u, StrokeCap.Round)
                    }
                }
            }
        }
        GlassPanel(Modifier.weight(1f).graphicsLayer {
            alpha = if (reduced) 1f else 1f - (scroll.value / 160.dp.toPx()).coerceIn(0f, 1f) * .16f
        }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant) }
            }
        }
        val interactions = remember { MutableInteractionSource() }
        GlassPanel(Modifier.size(48.dp).elasticPress(interactions)
            .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onCopyReport)
            .semantics { contentDescription = "Copy report" }) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(22.dp)) {
                    val u = size.width / 24f
                    val stroke = Stroke(1.8f*u, cap = StrokeCap.Round)
                    drawRoundRect(colors.onSurface, topLeft = Offset(4f*u,3f*u), size = Size(12f*u,15f*u),
                        cornerRadius = CornerRadius(3f*u), style = stroke)
                    drawRoundRect(colors.onSurface, topLeft = Offset(9f*u,7f*u), size = Size(12f*u,15f*u),
                        cornerRadius = CornerRadius(3f*u), style = stroke)
                }
            }
        }
    }
}

@Composable
private fun SettingsGlyph(kind: String, tint: Color) {
    when (kind) {
        "device" -> PhoneTabIcon(0, tint)
        "appearance" -> PhoneTabIcon(2, tint)
        else -> Canvas(Modifier.size(22.dp)) {
            val u = size.width / 24f
            val stroke = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
            fun p(x: Float, y: Float) = Offset(x * u, y * u)
            when (kind) {
                "diagnostics" -> {
                    val shield = Path().apply {
                        moveTo(12f*u, 2.5f*u); lineTo(20f*u, 6f*u); lineTo(20f*u, 12f*u)
                        quadraticTo(19f*u, 18f*u, 12f*u, 21.5f*u)
                        quadraticTo(5f*u, 18f*u, 4f*u, 12f*u)
                        lineTo(4f*u, 6f*u); close()
                    }
                    drawPath(shield, tint, style = stroke)
                    drawLine(tint, p(8f,12f), p(11f,15f), 1.8f*u, StrokeCap.Round)
                    drawLine(tint, p(11f,15f), p(16f,9f), 1.8f*u, StrokeCap.Round)
                }
                "media" -> {
                    drawRoundRect(tint, topLeft = p(3f,12f), size = Size(5f*u,8f*u), cornerRadius = CornerRadius(2f*u), style = stroke)
                    drawRoundRect(tint, topLeft = p(16f,12f), size = Size(5f*u,8f*u), cornerRadius = CornerRadius(2f*u), style = stroke)
                    drawArc(tint, 180f, 180f, false, topLeft = p(3f,3f), size = Size(18f*u,18f*u), style = stroke)
                }
                else -> {
                    drawCircle(tint, 9f*u, p(12f,12f), style = stroke)
                    drawCircle(tint, 1f*u, p(12f,7.5f))
                    drawLine(tint, p(12f,11f), p(12f,16.5f), 1.8f*u, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
internal fun PhoneSearchGlyph() {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(20.dp)) {
        val u = size.width / 24f
        drawCircle(tint, 6.5f*u, Offset(10f*u,10f*u), style = Stroke(1.8f*u))
        drawLine(tint, Offset(15f*u,15f*u), Offset(21f*u,21f*u), 1.8f*u, StrokeCap.Round)
    }
}

// Material3 still owns click, drag, accessibility and disabled semantics.
@Composable
internal fun GlassSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled,
        modifier = Modifier.elasticPress(interactions), interactionSource = interactions,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White, checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary, uncheckedThumbColor = colors.onSurfaceVariant,
            uncheckedTrackColor = colors.surfaceVariant, uncheckedBorderColor = colors.outline.copy(alpha = .50f)
        ))
}

@Composable
internal fun PhoneAppearanceSegments(selected: PhoneAppearance, onSelect: (PhoneAppearance) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(colors.surfaceVariant.copy(alpha = .65f))
        .padding(4.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        PhoneAppearance.values().forEach { option ->
            val active = option == selected
            val interactions = remember { MutableInteractionSource() }
            Box(Modifier.weight(1f).heightIn(min = 48.dp).elasticPress(interactions).clip(shape)
                .background(if (active) colors.primaryContainer else Color.Transparent)
                .selectable(selected = active, role = Role.RadioButton, interactionSource = interactions, indication = null,
                    onClick = { onSelect(option) }).padding(6.dp), contentAlignment = Alignment.Center) {
                Text(option.title, color = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
internal fun PhoneCropSlider(label: String, value: Float, valueRange: ClosedFloatingPointRange<Float>,
                             displayValue: String, onValueChange: (Float) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(colors.surfaceVariant.copy(alpha = .30f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(displayValue, color = colors.primary, style = MaterialTheme.typography.labelLarge)
        }
        Slider(value = value, valueRange = valueRange, onValueChange = onValueChange,
            colors = SliderDefaults.colors(thumbColor = colors.primary,
                activeTrackColor = colors.primary, inactiveTrackColor = colors.outline.copy(alpha = .25f)))
    }
}
