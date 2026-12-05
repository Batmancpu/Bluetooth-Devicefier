package io.github.batmancpu.watchcompanion

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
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
        Brush.verticalGradient(listOf(colors.surface.copy(alpha = .96f), colors.surface.copy(alpha = .80f)))
    ).border(1.dp, Brush.verticalGradient(listOf(
        colors.outline.copy(alpha = if (dark) .48f else .34f),
        colors.outline.copy(alpha = .12f)
    )), shape)) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) { content() }
    }
}

@Composable
internal fun GlassTabBar(items: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    if (items.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(40.dp)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().clip(shape).background(
                Brush.verticalGradient(listOf(colors.surface, colors.surfaceVariant.copy(alpha = .96f)))
            ).border(1.dp, colors.outline.copy(alpha = .45f), shape).padding(5.dp)
        ) {
            val width = maxWidth / items.size
            val offset by animateDpAsState(
                targetValue = width * selectedIndex.coerceIn(0, items.lastIndex),
                animationSpec = if (LocalPhoneReducedMotion.current) snap() else spring(dampingRatio = .62f, stiffness = 320f),
                label = "phoneTabSelection"
            )
            Box(Modifier.matchParentSize()) {
                Box(Modifier.offset(x = offset).width(width).fillMaxHeight()
                    .clip(shape).background(colors.primaryContainer)
                    .border(1.dp, colors.primary.copy(alpha = .28f), shape))
            }
            Row(Modifier.fillMaxWidth().selectableGroup()) {
                items.forEachIndexed { index, title ->
                    Box(
                        Modifier.weight(1f).heightIn(min = 52.dp).clip(shape)
                            .selectable(selected = index == selectedIndex, role = Role.Tab, onClick = { onSelect(index) })
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (index == selectedIndex) colors.onPrimaryContainer else colors.onSurfaceVariant)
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
internal fun PhoneSettingsRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .clickable(role = Role.Button, onClick = onClick).heightIn(min = 56.dp).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
