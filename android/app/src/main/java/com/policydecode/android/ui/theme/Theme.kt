package com.policydecode.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object PolicyDimens {
    val PageMargin = 24.dp
    val GutterXs = 4.dp
    val GutterSm = 8.dp
    val GutterMd = 16.dp
    val GutterLg = 24.dp
    val GutterXl = 32.dp
    val TapTarget = 48.dp
    val CardRadius = 20.dp
    val SheetRadius = 24.dp
    val SmallRadius = 8.dp
}

val PolicyShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private val PolicyLightColorScheme = lightColorScheme(
    primary = PolicyColors.Emerald,
    onPrimary = PolicyColors.OnEmerald,
    primaryContainer = PolicyColors.EmeraldContainer,
    onPrimaryContainer = PolicyColors.OnEmeraldContainer,
    secondary = PolicyColors.Gold,
    onSecondary = PolicyColors.Surface,
    secondaryContainer = PolicyColors.GoldContainer,
    onSecondaryContainer = PolicyColors.OnGoldContainer,
    background = PolicyColors.Surface,
    onBackground = PolicyColors.Ink,
    surface = PolicyColors.Surface,
    onSurface = PolicyColors.Ink,
    surfaceVariant = PolicyColors.SurfaceIvory,
    onSurfaceVariant = PolicyColors.WarmGrey,
    outline = PolicyColors.Outline,
    outlineVariant = PolicyColors.OutlineVariant,
    error = PolicyColors.RiskRed,
    onError = PolicyColors.Surface,
    errorContainer = PolicyColors.RiskRedContainer,
    onErrorContainer = PolicyColors.RiskRed,
)

fun Modifier.policyCardShadow(shape: Shape = RoundedCornerShape(PolicyDimens.CardRadius)): Modifier =
    this.shadow(
        elevation = 8.dp,
        shape = shape,
        ambientColor = PolicyColors.ShadowInk,
        spotColor = PolicyColors.ShadowInk,
    )

@Composable
fun PolicyDecodeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PolicyLightColorScheme,
        typography = PolicyMaterialTypography,
        shapes = PolicyShapes,
        content = content
    )
}
