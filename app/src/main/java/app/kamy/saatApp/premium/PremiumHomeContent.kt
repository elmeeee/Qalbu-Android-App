package app.kamy.saatApp.premium

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.revenuecat.purchases.Package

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
            val center = Offset(size.width * .91f, size.height * .12f)
            for (i in 1..5) {
                drawCircle(Gold.copy(alpha = .10f), size.minDimension * (.18f + i * .14f), center,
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
    onPage: (PremiumPage) -> Unit, onPurchase: (Package) -> Unit
) {
    val status = membershipStatus(access, signedIn)
    val context = LocalContext.current
    val packages = access.packages
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = packages.firstOrNull { it.identifier == selectedId }
        ?: packages.firstOrNull { it.product.period?.iso8601 == "P1Y" } ?: packages.firstOrNull()
    val features = buildList {
        add(Feature(PremiumPage.KHATAM, R.string.premium_khatam, R.string.premium_khatam_desc, Icons.Default.MenuBook))
        add(Feature(PremiumPage.HIFZ, R.string.premium_hifz, R.string.premium_hifz_desc, Icons.Default.School))
        add(Feature(PremiumPage.STUDY, R.string.premium_study, R.string.premium_study_desc, Icons.Default.Star))
        add(Feature(PremiumPage.DEVICES, R.string.premium_devices, R.string.premium_devices_desc, Icons.Default.Devices))
        if (BuildConfig.LICENSED_QURAN_DOWNLOADS)
            add(Feature(PremiumPage.AUDIO, R.string.premium_audio, R.string.premium_audio_desc, Icons.Default.MenuBook))
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PremiumHero(status) }
        item {
            if (status == MembershipStatus.PREMIUM) {
                Button(onClick = { openUrl(context, "https://play.google.com/store/account/subscriptions") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(18.dp)) {
                    Text(stringResource(R.string.premium_manage), fontWeight = FontWeight.SemiBold)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.membership_choose_plan), style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = SaatColors.Slate900)
                    when {
                        !signedIn -> Button(onClick = onAccount, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(18.dp)) { Text(stringResource(R.string.premium_sign_in)) }
                        access.busy || status == MembershipStatus.CHECKING -> LinearProgressIndicator(Modifier.fillMaxWidth())
                        packages.isEmpty() -> Surface(shape = RoundedCornerShape(18.dp), color = LightMint) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.premium_unavailable), color = Deep)
                                if (access.configured) TextButton(onClick = { PremiumAccess.refresh() }) {
                                    Text(stringResource(R.string.premium_retry))
                                }
                            }
                        }
                        else -> {
                            itemsForPlans(packages).forEach { pkg ->
                                val option = pkg.product.defaultOption
                                val period = subscriptionPeriodLabel(option?.billingPeriod ?: pkg.product.period) ?: pkg.product.title
                                PlanChoice(period, pkg.product.price.formatted, selected?.identifier == pkg.identifier,
                                    onClick = { selectedId = pkg.identifier })
                            }
                            selected?.product?.defaultOption?.let { option ->
                                Text(stringResource(if (option.isPrepaid) R.string.premium_prepaid else R.string.premium_renewal),
                                    style = MaterialTheme.typography.bodySmall, color = SaatColors.Slate500)
                            }
                            Button(onClick = { selected?.let(onPurchase) }, enabled = selected != null && !access.busy,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp), shape = RoundedCornerShape(18.dp)) {
                                Text(stringResource(R.string.membership_continue), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item {
            Text(stringResource(R.string.membership_benefits), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = SaatColors.Slate900)
        }
        items(features) { feature ->
            val open = status == MembershipStatus.PREMIUM || feature.page == PremiumPage.DEVICES
            FeatureRow(feature, open, onClick = { onPage(feature.page) })
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (signedIn && access.configured) TextButton(onClick = { PremiumAccess.restore() }, enabled = !access.busy) {
                    Text(stringResource(R.string.premium_restore))
                }
                TextButton(onClick = { openUrl(context, "https://play.google.com/store/account/subscriptions") }) {
                    Text(stringResource(R.string.premium_manage))
                }
                val language = context.resources.configuration.locales[0].toLanguageTag()
                TextButton(onClick = { openUrl(context, "https://saatnya-hijra.web.app/terms.html?lang=" + language) }) {
                    Text(stringResource(R.string.terms_and_conditions))
                }
                TextButton(onClick = { openUrl(context, "https://saatnya-hijra.web.app/privacy.html?lang=" + language) }) {
                    Text(stringResource(R.string.privacy_policy))
                }
            }
        }
    }
}

private fun itemsForPlans(packages: List<Package>): List<Package> =
    packages.sortedBy { pkg ->
        val period = pkg.product.defaultOption?.billingPeriod ?: pkg.product.period
        val days = when (period?.unit) {
            com.revenuecat.purchases.models.Period.Unit.DAY -> 1.0
            com.revenuecat.purchases.models.Period.Unit.WEEK -> 7.0
            com.revenuecat.purchases.models.Period.Unit.MONTH -> 30.0
            com.revenuecat.purchases.models.Period.Unit.YEAR -> 365.0
            else -> null
        }
        if (period == null || days == null) Double.MAX_VALUE else period.value * days
    }

@Composable
private fun PlanChoice(period: String, price: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().clip(shape)
        .background(if (selected) LightMint else Color.White)
        .border(if (selected) 2.dp else 1.dp, if (selected) SaatColors.DeepEmerald else SaatColors.SoftGrey, shape)
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
        .padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RadioButton(selected = selected, onClick = null)
        Text(period, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold, color = Deep)
        Text(price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Deep)
    }
}

private data class Feature(val page: PremiumPage, val title: Int, val description: Int, val icon: ImageVector)

@Composable
private fun FeatureRow(feature: Feature, open: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(Color.White)
        .border(1.dp, SaatColors.SoftGrey, shape)
        .then(if (open) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(46.dp).background(LightMint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(feature.icon, null, Modifier.size(23.dp), tint = SaatColors.DeepEmerald)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(feature.title), style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = Deep)
            Text(stringResource(feature.description), style = MaterialTheme.typography.bodySmall,
                color = SaatColors.Slate500)
        }
        Icon(if (open) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Outlined.Lock, null,
            Modifier.size(19.dp), tint = SaatColors.Slate500)
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
