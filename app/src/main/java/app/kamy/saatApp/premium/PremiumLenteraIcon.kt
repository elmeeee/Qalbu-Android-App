package app.kamy.saatApp.premium

import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import app.kamy.saatApp.R

internal fun premiumLentera(icon: ImageVector): Int? = when (icon) {
    Icons.AutoMirrored.Rounded.MenuBook -> R.drawable.saat_khatam_premium
    Icons.Rounded.Psychology -> R.drawable.saat_hifz_premium
    Icons.Rounded.AutoStories -> R.drawable.saat_study_premium
    Icons.Rounded.Devices -> R.drawable.saat_devices_premium
    Icons.Rounded.DownloadForOffline -> R.drawable.saat_audio_premium
    else -> null
}

@Composable
internal fun PremiumLenteraIcon(icon: ImageVector, modifier: Modifier, fallback: @Composable () -> Unit) {
    val asset = premiumLentera(icon)
    if (asset != null) Image(painterResource(asset), null, modifier, contentScale = ContentScale.Fit)
    else fallback()
}
