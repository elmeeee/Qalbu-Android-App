package app.kamy.saatApp.features.today.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.premium.KhatamPlan
import app.kamy.saatApp.premium.LearningSchedule
import app.kamy.saatApp.premium.PremiumAccess
import app.kamy.saatApp.premium.PremiumLearningStore

/** Show a daily assignment only for an active account with an existing plan. */
@Composable
fun rememberDailyKhatamPlan(): KhatamPlan? {
    val access by PremiumAccess.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    var plan by remember(access.userId, access.active, access.ready) {
        mutableStateOf<KhatamPlan?>(null)
    }
    LaunchedEffect(access.userId, access.active, access.ready) {
        plan = if (PremiumAccess.isActive()) PremiumLearningStore.read(context).plan else null
    }
    LifecycleResumeEffect(access.userId.orEmpty()) {
        plan = if (PremiumAccess.isActive()) PremiumLearningStore.read(context).plan else null
        onPauseOrDispose {}
    }
    return plan?.takeIf { LearningSchedule.today(it, LearningSchedule.todayDay()).isNotEmpty() }
}

@Composable
fun DailyKhatamCard(current: KhatamPlan, onOpenJuz: (Int) -> Unit, modifier: Modifier = Modifier) {
    val assignment = LearningSchedule.today(current, LearningSchedule.todayDay())
    val next = assignment.firstOrNull() ?: return
    val progress by animateFloatAsState(
        targetValue = (current.completedJuz.size / 30f).coerceIn(0f, 1f),
        label = "khatam progress"
    )
    Surface(
        onClick = { onOpenJuz(next) }, modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp), color = SaatColors.PureWhite,
        border = BorderStroke(1.dp, SaatColors.SoftGrey)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(stringResource(R.string.premium_khatam), color = SaatColors.Slate700,
                        style = MaterialTheme.typography.labelMedium)
                    Text(stringResource(R.string.saat_daily_juz, next), color = SaatColors.Slate900,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = SaatColors.DeepEmerald)
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(),
                color = SaatColors.DeepEmerald, trackColor = SaatColors.SageTint)
            Text(stringResource(R.string.premium_plan_progress, current.completedJuz.size, 30),
                style = MaterialTheme.typography.bodySmall, color = SaatColors.Slate700)
        }
    }
}
