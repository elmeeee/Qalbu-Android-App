package app.kamy.saatApp.design.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.kamy.saatApp.infrastructure.preferences.AppThemeColor

object SaatColors {
    // Primary variables locked to unified Linear Gradient vertikal: #085E43 (Top) to #15AA7C (Bottom)
    var DeepEmerald by mutableStateOf(Color(0xFF085E43))
    var Teal by mutableStateOf(Color(0xFF15AA7C))
    var TealDark by mutableStateOf(Color(0xFF085E43))
    var EmeraldRich by mutableStateOf(Color(0xFF085E43))
    var EmeraldNight by mutableStateOf(Color(0xFF04291D))
    var ForestDark by mutableStateOf(Color(0xFF085E43))
    var ForestDeeper by mutableStateOf(Color(0xFF04291D))
    var ReaderMoss by mutableStateOf(Color(0xFF085E43))
    var ReaderForest by mutableStateOf(Color(0xFF04291D))
    var SageTint by mutableStateOf(Color(0xFFE6F3EE))
    var MintWash by mutableStateOf(Color(0xFFF0F8F5))

    // Vertical linear gradient brush (#085E43 to #15AA7C)
    val PrimaryVerticalGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF085E43),
            Color(0xFF15AA7C)
        )
    )

    val PrimaryGradientColors = listOf(
        Color(0xFF085E43),
        Color(0xFF15AA7C)
    )

    // Layout variables
    var OffWhite by mutableStateOf(Color(0xFFF9F4EC))
    var ScreenBackground by mutableStateOf(Color(0xFFF9F4EC))
    var PureWhite by mutableStateOf(Color(0xFFFFFFFF))
    var SoftGrey by mutableStateOf(Color(0xFFDCE5DD))
    var LightGrey by mutableStateOf(Color(0xFFF0F4EE))
    var Slate500 by mutableStateOf(Color(0xFF586D60))
    var Slate700 by mutableStateOf(Color(0xFF354C40))
    var Slate800 by mutableStateOf(Color(0xFF263C30))
    var Slate900 by mutableStateOf(Color(0xFF172D22))
    var PrayerCream by mutableStateOf(Color(0xFFFFF7ED))
    var PrayerCreamWarm by mutableStateOf(Color(0xFFFEF3C7))
    var PrayerMint by mutableStateOf(Color(0xFFF0FDFA))
    var SageMist by mutableStateOf(Color(0xFFF1F5F2))
    var PanelGrey by mutableStateOf(Color(0xFFDCE6DD))
    var PanelGreyAlt by mutableStateOf(Color(0xFFE8F0E8))
    var IndigoAccent by mutableStateOf(Color(0xFF085E43))
    var BlueLink by mutableStateOf(Color(0xFF15AA7C))

    // Constants & Revamp Theme Colors
    var HomeBg by mutableStateOf(Color(0xFFF9F4EC))
    var LastReadBg by mutableStateOf(Color.White)
    var JourneyCardBg by mutableStateOf(Color(0xFFFAF6F0))
    var ReaderPage by mutableStateOf(Color(0xFFFFFEFA))
    var ReaderInk by mutableStateOf(Color(0xFF263C30))
    var Accent by mutableStateOf(Color(0xFF085E43))
    val HomeDarkGreen = Color(0xFF176345)
    val TimelineGreen = Color(0xFFB9CBBE)
    val ArcGold = Color(0xFFE7B75C)
    val ArcInactive = Color(0xFFF4EFE2)

    val Gold = Color(0xFFB45309)
    val GoldBright = Color(0xFFD4A017)
    val GoldDeep = Color(0xFFD97706)
    val AmberWash = Color(0xFFFFFBEB)
    val IndigoDeep = Color(0xFF085E43)
    val Danger = Color(0xFFB3261E)

    fun panel(light: Color): Color = light
    fun ink(light: Color): Color = light
    fun muted(light: Color): Color = light

    fun applyTheme(theme: AppThemeColor = AppThemeColor.EMERALD) {
        // Unified app theme using linear gradient #085E43 to #15AA7C across all screens
        PureWhite = Color(0xFFFFFFFF)
        OffWhite = Color(0xFFF9F4EC)
        ScreenBackground = Color(0xFFF9F4EC)
        LightGrey = Color(0xFFF0F4EE)
        PanelGrey = Color(0xFFDCE6DD)
        PanelGreyAlt = Color(0xFFE8F0E8)
        SageMist = Color(0xFFF1F5F2)
        SoftGrey = Color(0xFFDCE5DD)
        
        // Fonts
        Slate900 = Color(0xFF172D22)
        Slate700 = Color(0xFF354C40)
        Slate800 = Color(0xFF263C30)
        Slate500 = Color(0xFF586D60)
        
        // Tints
        PrayerCream = Color(0xFFFFF7ED)
        PrayerCreamWarm = Color(0xFFFEF3C7)
        PrayerMint = Color(0xFFF0FDFA)
        IndigoAccent = Color(0xFF085E43)
        BlueLink = Color(0xFF15AA7C)

        DeepEmerald = Color(0xFF085E43)
        Teal = Color(0xFF15AA7C)
        TealDark = Color(0xFF085E43)
        EmeraldRich = Color(0xFF085E43)
        EmeraldNight = Color(0xFF04291D)
        ForestDark = Color(0xFF085E43)
        ForestDeeper = Color(0xFF04291D)
        ReaderMoss = Color(0xFF085E43)
        ReaderForest = Color(0xFF04291D)
        SageTint = Color(0xFFE6F3EE)
        MintWash = Color(0xFFF0F8F5)
        HomeBg = Color(0xFFF9F4EC)
        LastReadBg = Color.White
        JourneyCardBg = Color(0xFFFAF6F0)
        ReaderPage = Color(0xFFFFFEFA)
        ReaderInk = Color(0xFF263C30)
        Accent = Color(0xFF085E43)
    }
}
