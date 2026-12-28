package app.kamy.saatApp.features.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.saatEditorialPattern
import app.kamy.saatApp.design.theme.SaatColors

@Composable
fun QuranLearningCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, color = SaatColors.DeepEmerald) {
        Row(
            Modifier.fillMaxWidth().clip(shape)
                .background(Brush.linearGradient(listOf(SaatColors.DeepEmerald, SaatColors.EmeraldNight)))
                .saatEditorialPattern().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = .14f)) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.padding(12.dp).size(24.dp), tint = Color.White)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(R.string.premium_title), color = Color(0xFFFFD991),
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.saat_learning_title), color = Color.White,
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.saat_learning_desc), color = Color.White.copy(alpha = .86f),
                    style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}
