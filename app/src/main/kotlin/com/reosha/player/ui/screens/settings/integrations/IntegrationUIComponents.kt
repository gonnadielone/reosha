package com.reosha.player.ui.screens.settings.integrations

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// generic integration card helpers, shared by all integration sign-in screens

val IntegrationField: Color = Color(0xFFF3F3F3)
val IntegrationPrimary: Color = Color(0xFF007AFF)
val IntegrationSecondary: Color = Color(0xFF555555)

@Composable
fun IntegrationCard(content: @Composable () -> Unit) {
    Surface {
        content
    }
}

@Composable
fun IntegrationCardTitle(text: String) {
    Text(text = text, color = IntegrationPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun IntegrationSectionTitle(text: String) {
    Text(text = text, color = IntegrationPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 12.dp))
}

@Composable
fun IntegrationTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
) {
    OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(hint) }, modifier = Modifier.fillMaxWidth())
}

@Composable
fun IntegrationSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A1A))
            if (description.isNotBlank()) Text(description, fontSize = 12.sp, color = IntegrationSecondary)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

internal object IntegrationColors {
    val Card = androidx.compose.ui.graphics.Color(0xFF1F1F1F)
    val Primary = androidx.compose.ui.graphics.Color.White
    val Secondary = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f)
}

internal val IntegrationFieldSelected = androidx.compose.ui.graphics.Color(0xFF3A3A3A)
