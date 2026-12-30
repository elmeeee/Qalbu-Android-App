package app.kamy.saatApp.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import app.kamy.saatApp.infrastructure.preferences.AppThemeColor

@Composable
fun SaatTheme(
    theme: AppThemeColor = AppThemeColor.EMERALD,
    content: @Composable () -> Unit
) {
    remember(theme) { SaatColors.applyTheme(theme) }

    val dynamicColors = lightColorScheme(
        primary = SaatColors.DeepEmerald,
        onPrimary = SaatColors.OffWhite,
        primaryContainer = SaatColors.SageTint,
        onPrimaryContainer = SaatColors.ForestDeeper,
        secondary = SaatColors.Teal,
        onSecondary = SaatColors.OffWhite,
        secondaryContainer = SaatColors.MintWash,
        onSecondaryContainer = SaatColors.EmeraldRich,
        tertiary = SaatColors.Gold,
        onTertiary = SaatColors.OffWhite,
        tertiaryContainer = SaatColors.AmberWash,
        onTertiaryContainer = SaatColors.GoldDeep,
        background = SaatColors.HomeBg,
        onBackground = SaatColors.Slate900,
        surface = SaatColors.HomeBg,
        onSurface = SaatColors.Slate900,
        surfaceVariant = SaatColors.LightGrey,
        onSurfaceVariant = SaatColors.Slate500,
        surfaceContainerLowest = SaatColors.PureWhite,
        surfaceContainerLow = SaatColors.SageMist,
        surfaceContainer = SaatColors.PanelGreyAlt,
        surfaceContainerHigh = SaatColors.PanelGrey,
        surfaceContainerHighest = SaatColors.SoftGrey,
        outline = SaatColors.SoftGrey,
        outlineVariant = SaatColors.PanelGrey,
        error = SaatColors.Danger,
        onError = SaatColors.OffWhite
    )

    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightNavigationBars = true
                insetsController.isAppearanceLightStatusBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = dynamicColors,
        typography = SaatTypography,
        shapes = SaatShapes,
        content = content
    )
}
