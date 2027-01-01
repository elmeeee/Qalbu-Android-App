package app.kamy.saatApp.features.today.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import app.kamy.saatApp.design.components.pressScale
import app.kamy.saatApp.infrastructure.preferences.QuranPersonalStore
import app.kamy.saatApp.premium.KhatamPlan
import app.kamy.saatApp.premium.LearningSchedule
import app.kamy.saatApp.premium.PremiumAccess
import app.kamy.saatApp.premium.PremiumLearningStore
import app.kamy.saatApp.premium.PremiumPalette
import app.kamy.saatApp.premium.PremiumProgressRing

/** Show a daily assignment only for an active account with an existing plan. */
@Composable
fun rememberDailyKhatamPlan(): KhatamPlan? {
    val access by PremiumAccess.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    var plan by remember(access.userId, access.active, access.ready) {
        mutableStateOf<KhatamPlan?>(null)
    }
    fun refreshPlan(): KhatamPlan? {
        if (!PremiumAccess.isActive()) return null
        val stored = PremiumLearningStore.read(context).plan ?: return null
        val readJuzs = QuranPersonalStore.readJuzs(context)
        return if (readJuzs.all { it in stored.completedJuz }) stored
        else stored.copy(completedJuz = stored.completedJuz + readJuzs)
    }
    LaunchedEffect(access.userId, access.active, access.ready) {
        plan = refreshPlan()
    }
    LifecycleResumeEffect(access.userId.orEmpty()) {
        plan = refreshPlan()
        onPauseOrDispose {}
    }
    return plan?.takeIf { LearningSchedule.today(it, LearningSchedule.todayDay()).isNotEmpty() }
}

@Composable
fun DailyKhatamCard(current: KhatamPlan, onOpenJuz: (Int) -> Unit, modifier: Modifier = Modifier) {
    val assignment = LearningSchedule.today(current, LearningSchedule.todayDay())
    val next = assignment.firstOrNull() ?: return
    val progress = (current.completedJuz.size / 30f).coerceIn(0f, 1f)
    val shape = RoundedCornerShape(24.dp)
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.985f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(PremiumPalette.Deep, PremiumPalette.Forest, PremiumPalette.Emerald)
                )
            )
            .border(1.dp, PremiumPalette.Gold.copy(alpha = 0.4f), shape)
            .clickable(interactionSource = interaction, indication = null) { onOpenJuz(next) }
    ) {
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.92f, size.height * 0.14f)
            for (i in 1..3) {
                drawCircle(
                    color = PremiumPalette.Gold.copy(alpha = 0.10f),
                    radius = size.minDimension * (0.25f + i * 0.22f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PremiumProgressRing(
                progress = progress,
                centerLabel = "${(progress * 100).toInt()}%",
                subLabel = "${current.completedJuz.size}/30",
                size = 64.dp,
                strokeWidth = 6.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.premium_khatam).uppercase(),
                    color = PremiumPalette.Gold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = stringResource(R.string.saat_daily_juz, next),
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.premium_plan_progress, current.completedJuz.size, 30),
                    color = Color(0xFFDDEEE2),
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PremiumPalette.Gold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
