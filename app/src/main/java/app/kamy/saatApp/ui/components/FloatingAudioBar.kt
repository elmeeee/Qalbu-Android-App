package app.kamy.saatApp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kamy.saatApp.R
import app.kamy.saatApp.core.config.LocalQuranConfig
import app.kamy.saatApp.core.config.LocalRadioCatalog
import app.kamy.saatApp.design.theme.SaatColors
import app.kamy.saatApp.domain.audio.SleepTimerMode
import app.kamy.saatApp.infrastructure.audio.AudioPlaybackState

object FloatingAudioBarMetrics {
    val barHeight = 62.dp
    val bottomGap = 8.dp
}

@Composable
fun FloatingAudioBar(
    state: AudioPlaybackState,
    visible: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onOpenPlayback: (() -> Unit)? = null,
    onOpenSleepTimer: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    reserveTrailingSpace: Dp = 0.dp,
) {
    val context = LocalContext.current
    val openPlaybackInteractionSource = remember { MutableInteractionSource() }
    val radioStations = remember(context) { LocalRadioCatalog.getStations(context) }
    val activeStation = remember(state.currentUrl, state.trackTitle, radioStations) {
        radioStations.firstOrNull { it.streamUrl == state.currentUrl || it.name == state.trackTitle }
    }
    val isRadioStream = state.reciterName == "Radio Quran" || activeStation != null
    val reciterAvatarRes = remember(state.reciterName, state.currentUrl, isRadioStream) {
        if (isRadioStream) null
        else LocalQuranConfig.reciterAvatarByNameOrUrl(state.reciterName, state.currentUrl)
    }
    val hasAmbienceOrTimer = state.ambienceState.hasActiveLayers || state.sleepTimerMode != SleepTimerMode.OFF

    val borderColor by animateColorAsState(
        targetValue = if (hasAmbienceOrTimer) SaatColors.Gold.copy(alpha = 0.7f) else SaatColors.DeepEmerald.copy(alpha = 0.22f),
        animationSpec = tween(250),
        label = "audio_bar_border"
    )
    val playScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "audio_play_scale"
    )

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp + reserveTrailingSpace)
                .height(FloatingAudioBarMetrics.barHeight)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = SaatColors.DeepEmerald.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.18f)
                ),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0E2A23),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Subtle diagonal ambient sheen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF133A30),
                                    Color(0xFF0C241E),
                                    Color(0xFF102E27)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 6.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Artwork / Reciter Portrait / Station thumbnail with crisp gold accent
                    val isCircleAvatar = activeStation == null && reciterAvatarRes != null
                    val thumbShape = if (isCircleAvatar) CircleShape else RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(thumbShape)
                            .background(if (isCircleAvatar) Color(0xFFF6F2E9) else Color(0xFF1A473B))
                            .border(
                                width = if (isCircleAvatar) 1.5.dp else 1.dp,
                                color = if (state.isPlaying) SaatColors.Gold.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.22f),
                                shape = thumbShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (activeStation != null) {
                            Image(
                                painter = painterResource(activeStation.iconRes),
                                contentDescription = activeStation.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (reciterAvatarRes != null) {
                            Image(
                                painter = painterResource(reciterAvatarRes),
                                contentDescription = state.reciterName.ifBlank { null },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                painter = painterResource(
                                    if (isRadioStream) R.drawable.ic_radio_custom else R.drawable.ic_quran_on
                                ),
                                contentDescription = null,
                                tint = SaatColors.Gold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Title + Reciter / Live Waveform
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (onOpenPlayback != null) {
                                    Modifier.clickable(
                                        interactionSource = openPlaybackInteractionSource,
                                        indication = null,
                                        onClick = onOpenPlayback
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val surahTitle = state.trackTitle.ifBlank { stringResource(R.string.playing) }
                        val ayahLabel = when {
                            state.ayahNumber != null && state.ayahNumber > 0 -> stringResource(R.string.audio_ayah_label, state.ayahNumber)
                            state.trackSubtitle.isNotBlank() -> state.trackSubtitle
                            else -> ""
                        }

                        Text(
                            text = if (ayahLabel.isNotBlank()) "$surahTitle · $ayahLabel" else surahTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFBF2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(1.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MiniLiveWaveEqualizer(isPlaying = state.isPlaying)
                            val subText = when {
                                isRadioStream -> stringResource(if (state.isPlaying) R.string.audio_live_radio else R.string.audio_paused)
                                state.reciterName.isNotBlank() -> state.reciterName
                                else -> stringResource(if (state.isPlaying) R.string.audio_playing_status else R.string.audio_paused)
                            }
                            Text(
                                text = subText,
                                fontSize = 11.sp,
                                color = Color(0xFFD6E4DE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Lo-fi & Sleep Timer pill button
                    if (onOpenSleepTimer != null) {
                        val timerLabel = when {
                            state.sleepTimerMode == SleepTimerMode.DURATION -> {
                                val mins = ((state.sleepTimerRemainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
                                "${mins}m"
                            }
                            state.sleepTimerMode == SleepTimerMode.END_OF_SURAH -> stringResource(R.string.audio_end_short)
                            state.ambienceState.hasActiveLayers -> "${state.ambienceState.activeLayerCount}"
                            else -> null
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenSleepTimer),
                            shape = RoundedCornerShape(14.dp),
                            color = if (hasAmbienceOrTimer) SaatColors.Gold.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (hasAmbienceOrTimer) SaatColors.Gold.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.ambienceState.hasActiveLayers) Icons.Outlined.GraphicEq else Icons.Outlined.Bedtime,
                                    contentDescription = stringResource(R.string.audio_lofi_sleep_cd),
                                    tint = if (hasAmbienceOrTimer) SaatColors.Gold else Color(0xFFD6E4DE),
                                    modifier = Modifier.size(15.dp)
                                )
                                timerLabel?.let {
                                    Text(
                                        text = it,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SaatColors.Gold
                                    )
                                }
                            }
                        }
                    }

                    // Prominent tactile Play / Pause button
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .scale(playScale)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFF6D992), Color(0xFFD8A84E))
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onToggle
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                            ),
                            contentDescription = if (state.isPlaying) stringResource(R.string.pause) else stringResource(R.string.audio),
                            tint = Color(0xFF0E2A23),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Subtle Stop / Close button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.stop),
                            tint = Color(0xFFB5C7C0),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Sleek full-width progress rail along the bottom edge
                if (!isRadioStream) {
                    val progressFraction = state.progress.coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.09f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(3.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF34D399), SaatColors.Gold)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniLiveWaveEqualizer(isPlaying: Boolean) {
    val transition = rememberInfiniteTransition(label = "miniWave")
    val b1 by transition.animateFloat(
        initialValue = 0.30f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "b1"
    )
    val b2 by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(330, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "b2"
    )
    val b3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(490, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "b3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(10.dp)
    ) {
        val f1 = if (isPlaying) b1 else 0.28f
        val f2 = if (isPlaying) b2 else 0.50f
        val f3 = if (isPlaying) b3 else 0.28f

        listOf(f1, f2, f3).forEach { f ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((10 * f).dp)
                    .background(SaatColors.Gold, RoundedCornerShape(1.5.dp))
            )
        }
    }
}
