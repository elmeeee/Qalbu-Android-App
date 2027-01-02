package app.kamy.saatApp.premium

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WorkspacePremium
import app.kamy.saatApp.design.components.pressScale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kamy.saatApp.BuildConfig
import app.kamy.saatApp.R
import app.kamy.saatApp.design.theme.SaatColors

internal enum class MembershipStatus { FREE, PREMIUM, CHECKING, UNAVAILABLE }

internal fun membershipStatus(access: PremiumState, signedIn: Boolean): MembershipStatus = when {
    !signedIn -> MembershipStatus.FREE
    access.ready && access.active -> MembershipStatus.PREMIUM
    access.ready -> MembershipStatus.FREE
    !access.configured || access.error -> MembershipStatus.UNAVAILABLE
    else -> MembershipStatus.CHECKING
}

private val Gold = Color(0xFFFFD88A)
private val Deep = Color(0xFF073E2C)
private val LightMint = Color(0xFFE6EEDC)

@Composable
private fun statusLabel(status: MembershipStatus): String = stringResource(when (status) {
    MembershipStatus.FREE -> R.string.membership_free
    MembershipStatus.PREMIUM -> R.string.membership_premium
    MembershipStatus.CHECKING -> R.string.membership_checking
    MembershipStatus.UNAVAILABLE -> R.string.membership_unavailable
})

/** Entry point shared with the settings screen. */
@Composable
internal fun MembershipBanner(status: MembershipStatus, onClick: () -> Unit) {
    val premium = status == MembershipStatus.PREMIUM
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (premium) Brush.linearGradient(listOf(Deep, Color(0xFF126047)))
                else Brush.linearGradient(listOf(Color(0xFFF3F4E8), LightMint)))
            .border(1.dp, if (premium) Gold.copy(alpha = .55f) else Color(0xFFCDD9C1), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (premium) {
            Image(painterResource(R.drawable.saat_premium_mark), null,
                Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, Gold.copy(alpha = .65f), RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.size(58.dp).background(Color.White.copy(alpha = .72f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.WorkspacePremium, null, Modifier.size(30.dp), tint = SaatColors.DeepEmerald)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(R.string.premium_title), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = if (premium) Color.White else Deep)
            Text(statusLabel(status), style = MaterialTheme.typography.bodySmall,
                color = if (premium) Gold else Color(0xFF435D4B))
            if (status == MembershipStatus.FREE) {
                Text(stringResource(R.string.membership_explore), style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold, color = Deep)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            tint = if (premium) Gold else Deep, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun PremiumHero(status: MembershipStatus) {
    val shape = RoundedCornerShape(30.dp)
    Box(Modifier.fillMaxWidth().clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFF063A29), Color(0xFF116046), Color(0xFF187354))))
        .border(1.dp, Gold.copy(alpha = .35f), shape)
    ) {
        Canvas(Modifier.matchParentSize()) {
            val step = 28.dp.toPx()
            val dotColor = Gold.copy(alpha = 0.06f)
            var y = step * 0.5f
            while (y < size.height) {
                var x = step * 0.5f
                while (x < size.width) {
                    drawCircle(dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                    x += step
                }
                y += step
            }
            val center = Offset(size.width * .91f, size.height * .12f)
            for (i in 1..5) {
                drawCircle(Gold.copy(alpha = .11f), size.minDimension * (.18f + i * .14f), center,
                    style = Stroke(width = 1.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(stringResource(R.string.premium_title), style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = Color.White)
                    Text(stringResource(R.string.membership_hero_subtitle), style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0F0E5))
                }
                Image(painterResource(R.drawable.saat_premium_mark), null,
                    Modifier.size(82.dp).clip(RoundedCornerShape(22.dp))
                        .border(1.dp, Gold.copy(alpha = .55f), RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop)
            }
            Row(Modifier.clip(CircleShape).background(Color.White.copy(alpha = .13f))
                .border(1.dp, Color.White.copy(alpha = .22f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(if (status == MembershipStatus.PREMIUM) Icons.Default.CheckCircle else Icons.Default.Star,
                    null, Modifier.size(15.dp), tint = Gold)
                Text(statusLabel(status), style = MaterialTheme.typography.labelMedium, color = Color.White,
                    fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun PremiumHome(
    access: PremiumState, signedIn: Boolean, onAccount: () -> Unit,
    onPage: (PremiumPage) -> Unit
) {
    val status = membershipStatus(access, signedIn)
    val context = LocalContext.current
    val features = buildList {
        add(Feature(PremiumPage.KHATAM, R.string.premium_khatam, R.string.premium_khatam_desc, Icons.AutoMirrored.Rounded.MenuBook))
        add(Feature(PremiumPage.HIFZ, R.string.premium_hifz, R.string.premium_hifz_desc, Icons.Rounded.Psychology))
        add(Feature(PremiumPage.STUDY, R.string.premium_study, R.string.premium_study_desc, Icons.Rounded.AutoStories))
        add(Feature(PremiumPage.DEVICES, R.string.premium_devices, R.string.premium_devices_desc, Icons.Rounded.Devices))
        if (BuildConfig.LICENSED_QURAN_DOWNLOADS)
            add(Feature(PremiumPage.AUDIO, R.string.premium_audio, R.string.premium_audio_desc, Icons.Rounded.DownloadForOffline))
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PremiumHero(status) }
        item {
            if (status == MembershipStatus.PREMIUM) {
                PremiumPrimaryButton(
                    text = stringResource(R.string.premium_manage),
                    onClick = { openUrl(context, "https://play.google.com/store/account/subscriptions") },
                    icon = Icons.Rounded.ManageAccounts
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when {
                        !signedIn -> PremiumPrimaryButton(
                            text = stringResource(R.string.premium_sign_in),
                            onClick = onAccount
                        )
                        access.busy || status == MembershipStatus.CHECKING -> LinearProgressIndicator(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                            color = Deep,
                            trackColor = LightMint
                        )
                        else -> Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = LightMint,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCDD9C1))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.premium_unavailable), color = Deep, fontWeight = FontWeight.Medium)
                                if (access.configured) {
                                    PremiumSecondaryButton(
                                        text = stringResource(R.string.premium_retry),
                                        onClick = { PremiumAccess.refresh() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(
                stringResource(R.string.membership_benefits),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SaatColors.ink(Deep)
            )
        }
        items(features) { feature ->
            val open = status == MembershipStatus.PREMIUM || feature.page == PremiumPage.DEVICES
            FeatureRow(feature, open, onClick = { onPage(feature.page) })
        }
        item {
            val language = context.resources.configuration.locales[0].toLanguageTag()
            val lang = app.kamy.saatApp.infrastructure.preferences.AppLanguageStore
                .from(context).currentFlow.collectAsState().value
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 6.dp)) {
                Text(
                    text = pText(lang, "Langganan & Bantuan", "Langganan & Bantuan", "Subscription & Legal"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SaatColors.muted(SaatColors.Slate500),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                PremiumCard(padding = 0.dp) {
                    if (signedIn && access.configured) {
                        PremiumActionListRow(
                            icon = Icons.Rounded.Restore,
                            title = stringResource(R.string.premium_restore),
                            subtitle = pText(
                                lang,
                                "Sinkronkan ulang status pembelian Google Play",
                                "Segerakkan semula status pembelian Google Play",
                                "Sync your Google Play subscription status"
                            ),
                            enabled = !access.busy,
                            onClick = { PremiumAccess.restore() }
                        )
                        HorizontalDivider(
                            color = SaatColors.panel(Color(0xFFEBECE7)),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    PremiumActionListRow(
                        icon = Icons.Rounded.ManageAccounts,
                        title = stringResource(R.string.premium_manage),
                        subtitle = pText(
                            lang,
                            "Ubah paket atau batalkan di Google Play",
                            "Tukar pelan atau batal di Google Play",
                            "Change plan or cancel in Google Play"
                        ),
                        onClick = { openUrl(context, "https://play.google.com/store/account/subscriptions") }
                    )
                }

                PremiumCard(padding = 0.dp) {
                    PremiumActionListRow(
                        icon = Icons.Rounded.Description,
                        title = stringResource(R.string.terms_and_conditions),
                        subtitle = null,
                        onClick = { openUrl(context, "https://saatnya-hijra.web.app/terms.html?lang=$language") }
                    )
                    HorizontalDivider(
                        color = SaatColors.panel(Color(0xFFEBECE7)),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    PremiumActionListRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = stringResource(R.string.privacy_policy),
                        subtitle = null,
                        onClick = { openUrl(context, "https://saatnya-hijra.web.app/privacy.html?lang=$language") }
                    )
                }
            }
        }
    }
}

private data class Feature(val page: PremiumPage, val title: Int, val description: Int, val icon: ImageVector)

@Composable
private fun FeatureRow(feature: Feature, open: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val interaction = remember { MutableInteractionSource() }
    val tint = when (feature.page) {
        PremiumPage.KHATAM -> Color(0xFF0E5E42)
        PremiumPage.HIFZ -> Color(0xFF1F5D78)
        PremiumPage.STUDY -> Color(0xFF6B4C93)
        PremiumPage.DEVICES -> Color(0xFF9E6B14)
        PremiumPage.AUDIO -> Color(0xFF0B6E68)
        PremiumPage.HOME -> SaatColors.DeepEmerald
    }
    val badgeBg = tint.copy(alpha = 0.11f)
    Row(
        Modifier.fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.985f)
            .clip(shape)
            .background(SaatColors.panel(Color.White))
            .border(1.dp, SaatColors.panel(Color(0xFFE4E7DF)), shape)
            .then(if (open) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(54.dp).background(badgeBg, RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center
        ) {
            PremiumLenteraIcon(feature.icon, Modifier.size(44.dp)) {
                Icon(feature.icon, null, Modifier.size(24.dp), tint = tint)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(feature.title), style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = SaatColors.ink(Deep))
            Text(stringResource(feature.description), style = MaterialTheme.typography.bodySmall,
                color = SaatColors.muted(SaatColors.Slate500))
        }
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(if (open) LightMint else Color(0xFFF1F3F0)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (open) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Outlined.Lock,
                null,
                Modifier.size(18.dp),
                tint = if (open) Deep else SaatColors.Slate500
            )
        }
    }
}

@Composable
private fun PremiumActionListRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.99f)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (enabled) LightMint else Color(0xFFF1F3F0)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (enabled) Deep else SaatColors.Slate500, modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = SaatColors.ink(if (enabled) Deep else SaatColors.Slate500)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SaatColors.muted(SaatColors.Slate500)
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            null,
            tint = SaatColors.Slate500,
            modifier = Modifier.size(19.dp)
        )
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
