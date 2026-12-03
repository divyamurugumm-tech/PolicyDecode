package com.policydecode.android.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Thin-line (1.5dp stroke) Lucide/Phosphor-inspired icons for PolicyDecode.
 */
object PolicyIcons {

    private fun thinVector(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private val strokeBrush = SolidColor(Color.Black)

    val ShieldCheck: ImageVector by lazy {
        thinVector("ShieldCheck") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 22f)
                curveTo(12f, 22f, 20f, 18f, 20f, 12f)
                verticalLineTo(5f)
                lineTo(12f, 2f)
                lineTo(4f, 5f)
                verticalLineTo(12f)
                curveTo(4f, 18f, 12f, 22f, 12f, 22f)
                close()
            }
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val AccessibilityFigure: ImageVector by lazy {
        thinVector("AccessibilityFigure") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 4.5f)
                arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
                arcToRelative(2f, 2f, 0f, true, true, 4f, 0f)
                moveTo(5f, 8f)
                horizontalLineTo(19f)
                moveTo(12f, 8f)
                verticalLineTo(15f)
                moveTo(9f, 20f)
                lineTo(12f, 15f)
                lineTo(15f, 20f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        thinVector("Layers") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2f)
                lineTo(2f, 7f)
                lineTo(12f, 12f)
                lineTo(22f, 7f)
                close()
                moveTo(2f, 12f)
                lineTo(12f, 17f)
                lineTo(22f, 12f)
                moveTo(2f, 17f)
                lineTo(12f, 22f)
                lineTo(22f, 17f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        thinVector("Bell") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 8f)
                arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                curveTo(6f, 15f, 3f, 17f, 3f, 17f)
                horizontalLineTo(21f)
                reflectiveCurveTo(18f, 15f, 18f, 8f)
                moveTo(13.73f, 21f)
                arcTo(2f, 2f, 0f, false, true, 10.27f, 21f)
            }
        }
    }

    val Home: ImageVector by lazy {
        thinVector("Home") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 9f)
                lineTo(12f, 2f)
                lineTo(21f, 9f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                close()
                moveTo(9f, 22f)
                verticalLineTo(12f)
                horizontalLineTo(15f)
                verticalLineTo(22f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        thinVector("Clock") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 12f)
                arcToRelative(10f, 10f, 0f, true, true, -20f, 0f)
                arcToRelative(10f, 10f, 0f, true, true, 20f, 0f)
                moveTo(12f, 6f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }
    }

    val SettingsGear: ImageVector by lazy {
        thinVector("SettingsGear") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 12f)
                arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
                arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
                moveTo(12f, 2f)
                verticalLineTo(4.2f)
                moveTo(12f, 19.8f)
                verticalLineTo(22f)
                moveTo(4.93f, 4.93f)
                lineTo(6.49f, 6.49f)
                moveTo(17.51f, 17.51f)
                lineTo(19.07f, 19.07f)
                moveTo(2f, 12f)
                horizontalLineTo(4.2f)
                moveTo(19.8f, 12f)
                horizontalLineTo(22f)
                moveTo(4.93f, 19.07f)
                lineTo(6.49f, 17.51f)
                moveTo(17.51f, 6.49f)
                lineTo(19.07f, 4.93f)
            }
        }
    }

    val PlayTriangle: ImageVector by lazy {
        thinVector("PlayTriangle") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 3f)
                lineTo(20f, 12f)
                lineTo(6f, 21f)
                close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        thinVector("MusicNote") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 18f)
                verticalLineTo(5f)
                lineTo(21f, 3f)
                verticalLineTo(16f)
                moveTo(9f, 18f)
                arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
                arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
                moveTo(21f, 16f)
                arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
                arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
            }
        }
    }

    val RefreshCycle: ImageVector by lazy {
        thinVector("RefreshCycle") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(23f, 4f)
                verticalLineTo(10f)
                horizontalLineTo(17f)
                moveTo(20.49f, 15f)
                arcTo(9f, 9f, 0f, true, true, 18.37f, 5.64f)
                lineTo(23f, 10f)
            }
        }
    }

    val XCircle: ImageVector by lazy {
        thinVector("XCircle") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 12f)
                arcToRelative(10f, 10f, 0f, true, true, -20f, 0f)
                arcToRelative(10f, 10f, 0f, true, true, 20f, 0f)
                moveTo(15f, 9f)
                lineTo(9f, 15f)
                moveTo(9f, 9f)
                lineTo(15f, 15f)
            }
        }
    }

    val Check: ImageVector by lazy {
        thinVector("Check") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        thinVector("ChevronDown") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val Minus: ImageVector by lazy {
        thinVector("Minus") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        thinVector("Plus") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        thinVector("Globe") {
            path(
                stroke = strokeBrush,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22f, 12f)
                arcToRelative(10f, 10f, 0f, true, true, -20f, 0f)
                arcToRelative(10f, 10f, 0f, true, true, 20f, 0f)
                moveTo(2f, 12f)
                horizontalLineTo(22f)
                moveTo(12f, 2f)
                curveTo(14.5f, 5f, 15.5f, 8.5f, 15.5f, 12f)
                curveTo(15.5f, 15.5f, 14.5f, 19f, 12f, 22f)
                curveTo(9.5f, 19f, 8.5f, 15.5f, 8.5f, 12f)
                curveTo(8.5f, 8.5f, 9.5f, 5f, 12f, 2f)
            }
        }
    }
}
