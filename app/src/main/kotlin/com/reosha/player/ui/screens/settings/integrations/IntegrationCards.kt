// the dark pill-shaped cards the integration pages are built from: sections, titles, switches

package com.reosha.player.ui.screens.settings.integrations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reosha.player.ui.component.AppSwitch

internal object IntegrationColors {
    val Card = Color(0xFF1F1F1F)
    val Primary = Color.White
    val Secondary = Color.White.copy(alpha = 0.55f)
}

private val CardShape = RoundedCornerShape(20.dp)

@Composable
internal fun IntegrationSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(start = 4.dp, top = 22.dp, bottom = 10.dp),
    )
}

@Composable
internal fun IntegrationCard(
    modifier: Modifier = Modifier,
    color: Color = IntegrationColors.Card,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(color)
                .padding(horizontal = 14.dp, vertical = 13.dp),
        content = content,
    )
}

@Composable
internal fun IntegrationCardTitle(text: String) {
    Text(text, color = IntegrationColors.Primary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
}

/** a card that turns one behaviour on or off, with a line saying what it does */
@Composable
internal fun IntegrationSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    IntegrationCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            ) {
                IntegrationCardTitle(title)
                Text(
                    text = description,
                    color = IntegrationColors.Secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            AppSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
