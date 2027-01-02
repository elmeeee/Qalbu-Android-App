package app.kamy.saatApp.premium

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.core.locale.AppLanguage
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.design.theme.SaatColors

internal object PremiumPalette {
    val Deep = Color(0xFF063A29)
    val Forest = Color(0xFF0E5E42)
    val Emerald = Color(0xFF167353)
    val Gold = Color(0xFFFFD88A)
    val GoldDeep = Color(0xFFB37D1E)
    val GoldSoft = Color(0xFFFFF5DE)
    val Mint = Color(0xFFE7F1E4)
    val MintBorder = Color(0xFFCDE0C7)
    val Cream = Color(0xFFFAF6EE)
    val Border = Color(0xFFE4E7DF)
    val Slate = Color(0xFF56655B)
    val Danger = Color(0xFFB43C3C)
    val DangerSoft = Color(0xFFFDECEC)
}

internal fun pText(lang: AppLanguage, id: String, ms: String, en: String): String = when (lang) {
    AppLanguage.MALAY -> ms
    AppLanguage.INDONESIAN -> id
    else -> en
}

internal fun copyPremiumText(context: Context, label: String, text: String, lang: AppLanguage) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(
        context,
        pText(lang, "Disalin ke clipboard", "Disalin ke papan keratan", "Copied to clipboard"),
        Toast.LENGTH_SHORT
    ).show()
}

@Composable
internal fun PremiumFeatureHero(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(PremiumPalette.Deep, PremiumPalette.Forest, PremiumPalette.Emerald)
                )
            )
            .border(1.dp, PremiumPalette.Gold.copy(alpha = 0.35f), shape)
    ) {
        Canvas(Modifier.matchParentSize()) {
            val step = 28.dp.toPx()
            val dotColor = PremiumPalette.Gold.copy(alpha = 0.055f)
            var y = step * 0.5f
            while (y < size.height) {
                var x = step * 0.5f
                while (x < size.width) {
                    drawCircle(dotColor, radius = 1.dp.toPx(), center = Offset(x, y))
                    x += step
                }
                y += step
            }
            val center = Offset(size.width * 0.92f, size.height * 0.14f)
            for (i in 1..4) {
                drawCircle(
                    color = PremiumPalette.Gold.copy(alpha = 0.095f),
                    radius = size.minDimension * (0.20f + i * 0.17f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, PremiumPalette.Gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PremiumLenteraIcon(icon, Modifier.size(44.dp)) {
                        Icon(icon, null, tint = PremiumPalette.Gold, modifier = Modifier.size(24.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (!badge.isNullOrBlank()) {
                        Text(
                            text = badge.uppercase(),
                            color = PremiumPalette.Gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = Color(0xFFDDEEE2),
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    )
                }
                trailing?.invoke()
            }
            bottomContent?.invoke(this)
        }
    }
}

@Composable
internal fun PremiumCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    borderColor: Color = PremiumPalette.Border,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(SaatColors.panel(backgroundColor))
        .border(1.dp, SaatColors.panel(borderColor), shape)
    val interactive = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        base.pressScale(interaction, pressedScale = 0.985f)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else base
    Column(
        modifier = interactive.padding(padding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
internal fun PremiumStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = PremiumPalette.Forest
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color(0xFFD5E9DC), fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
internal fun PremiumProgressRing(
    progress: Float,
    centerLabel: String,
    subLabel: String = "",
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = PremiumPalette.Gold,
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (subLabel.isNotBlank()) {
                Text(subLabel, color = PremiumPalette.Gold, fontSize = 9.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun PremiumPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = PremiumPalette.Forest
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp).pressScale(interaction, pressedScale = 0.98f)
    ) {
        if (icon != null) {
            Icon(icon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
    }
}

@Composable
internal fun PremiumSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    contentColor: Color = PremiumPalette.Forest,
    borderColor: Color = PremiumPalette.MintBorder
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp).pressScale(interaction, pressedScale = 0.98f)
    ) {
        if (icon != null) {
            Icon(icon, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
    }
}

@Composable
internal fun PremiumPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interaction)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) PremiumPalette.Forest else SaatColors.panel(PremiumPalette.Mint))
            .border(
                1.dp,
                if (selected) PremiumPalette.Forest else SaatColors.panel(PremiumPalette.MintBorder),
                RoundedCornerShape(20.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else PremiumPalette.Deep,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
internal fun PremiumEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SaatColors.panel(Color.White))
            .border(1.dp, SaatColors.panel(PremiumPalette.Border), RoundedCornerShape(20.dp))
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(PremiumPalette.Mint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = PremiumPalette.Forest, modifier = Modifier.size(28.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SaatColors.ink(PremiumPalette.Deep),
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = SaatColors.muted(PremiumPalette.Slate),
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
internal fun PremiumSectionHeader(title: String, trailing: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SaatColors.ink(PremiumPalette.Deep),
            modifier = Modifier.weight(1f)
        )
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PremiumPalette.Forest
            )
        }
    }
}
