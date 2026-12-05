package io.github.batmancpu.watchcompanion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Presentation-only widgets. They receive values, never a BLE client.
@Composable
internal fun WatchStatusStrip(connection: String, battery: Int?) {
    val colors = MaterialTheme.colorScheme
    val validBattery = battery?.takeIf { it in 0..100 }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Connection", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text(connection, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.weight(1f)) {
            Text("Battery reading", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text(validBattery?.let { it.toString() + "%" } ?: "—", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold)
            if (validBattery != null) {
                val fill = if (validBattery <= 20) colors.error else colors.primary
                Canvas(Modifier.fillMaxWidth().height(6.dp)) {
                    drawRoundRect(colors.surfaceVariant, cornerRadius = CornerRadius(size.height / 2))
                    if (validBattery > 0) drawRoundRect(fill, topLeft = Offset.Zero,
                        size = Size(size.width * validBattery / 100f, size.height),
                        cornerRadius = CornerRadius(size.height / 2))
                }
            }
        }
    }
}

@Composable
internal fun DashboardLink(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    val interactions = remember { MutableInteractionSource() }
    GlassPanel(modifier.elasticPress(interactions).clip(shape).clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Open  ›", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun MetricTile(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(colors.primaryContainer.copy(alpha = .42f)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        Text(unit, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
    }
}

@Composable
internal fun UnavailableMetric(label: String, reason: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
