package app.kamy.saatApp.features.today.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors

@Composable
fun StartQuranCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        color = SaatColors.PureWhite, border = BorderStroke(1.dp, SaatColors.SoftGrey)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(16.dp), color = SaatColors.SageTint) {
                AsyncImage(R.drawable.journey_quran, null, Modifier.size(56.dp).padding(6.dp), contentScale = ContentScale.Fit)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(R.string.saat_start_quran), color = SaatColors.Slate900,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.saat_start_quran_desc), color = SaatColors.Slate700,
                    style = MaterialTheme.typography.bodySmall)
            }
            Surface(shape = CircleShape, color = SaatColors.DeepEmerald) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(10.dp).size(18.dp), tint = Color.White)
            }
        }
    }
}
