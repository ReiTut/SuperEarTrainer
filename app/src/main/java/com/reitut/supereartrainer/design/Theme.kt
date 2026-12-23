package com.reitut.supereartrainer.design

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Rounded rectangle whose sides ease into the corners, instead of meeting a circular arc. */
class Squircle(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize) :
    CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    constructor(all: Dp) : this(CornerSize(all), CornerSize(all), CornerSize(all), CornerSize(all))

    override fun copy(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize) =
        Squircle(topStart, topEnd, bottomEnd, bottomStart)

    override fun createOutline(
        size: Size, topStart: Float, topEnd: Float, bottomEnd: Float, bottomStart: Float, layoutDirection: LayoutDirection,
    ): Outline {
        val ltr = layoutDirection == LayoutDirection.Ltr
        // The curve starts 1.5 radii from the corner; the control points keep its middle on the usual arc.
        fun reach(radius: Float) = minOf(radius * 1.5f, size.minDimension / 2)
        val tl = reach(if (ltr) topStart else topEnd); val tr = reach(if (ltr) topEnd else topStart)
        val br = reach(if (ltr) bottomEnd else bottomStart); val bl = reach(if (ltr) bottomStart else bottomEnd)
        val c = 0.19f; val w = size.width; val h = size.height
        return Outline.Generic(Path().apply {
            moveTo(0f, tl); cubicTo(0f, tl * c, tl * c, 0f, tl, 0f)
            lineTo(w - tr, 0f); cubicTo(w - tr * c, 0f, w, tr * c, w, tr)
            lineTo(w, h - br); cubicTo(w, h - br * c, w - br * c, h, w - br, h)
            lineTo(bl, h); cubicTo(bl * c, h, 0f, h - bl * c, 0f, h - bl)
            close()
        })
    }
}

@Immutable
data class AnswerColors(val right: Color, val rightFill: Color, val wrong: Color, val wrongFill: Color)

val LocalAnswerColors = staticCompositionLocalOf<AnswerColors> { error("no theme") }

private val Light = lightColorScheme(
    primary = Color(0xFF3049D1), onPrimary = Color.White,
    primaryContainer = Color(0xFFDFE4FF), onPrimaryContainer = Color(0xFF16267F),
    secondaryContainer = Color(0xFFE7E9F2), onSecondaryContainer = Color(0xFF262B3D),
    background = Color(0xFFF3F4F8), onBackground = Color(0xFF171A24),
    surface = Color(0xFFF3F4F8), onSurface = Color(0xFF171A24), onSurfaceVariant = Color(0xFF545A6E),
    surfaceContainerLow = Color.White, surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE7E9F2), outline = Color(0xFF7A8096), outlineVariant = Color(0xFFD5D8E4),
    error = Color(0xFFB3261E),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFAAB8FF), onPrimary = Color(0xFF101F70),
    primaryContainer = Color(0xFF2B3C9E), onPrimaryContainer = Color(0xFFDFE4FF),
    secondaryContainer = Color(0xFF2A2F40), onSecondaryContainer = Color(0xFFE1E4F0),
    background = Color(0xFF10121A), onBackground = Color(0xFFE8EAF3),
    surface = Color(0xFF10121A), onSurface = Color(0xFFE8EAF3), onSurfaceVariant = Color(0xFFA9AFC4),
    surfaceContainerLow = Color(0xFF1A1D28), surfaceContainer = Color(0xFF1A1D28), surfaceContainerHigh = Color(0xFF212533),
    surfaceContainerHighest = Color(0xFF2A2F40), outline = Color(0xFF868CA3), outlineVariant = Color(0xFF343A4D),
    error = Color(0xFFFFB4AB),
)
private val base = Typography()
private val type = base.copy(
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val answers = if (dark) AnswerColors(Color(0xFF7FDDA6), Color(0xFF173D29), Color(0xFFFFB4AB), Color(0xFF4F2222))
    else AnswerColors(Color(0xFF14683B), Color(0xFFD3F0DF), Color(0xFFA52A21), Color(0xFFFBDEDA))
    CompositionLocalProvider(LocalAnswerColors provides answers) {
        MaterialTheme(
            colorScheme = if (dark) Dark else Light,
            shapes = Shapes(Squircle(8.dp), Squircle(12.dp), Squircle(16.dp), Squircle(20.dp), Squircle(28.dp)),
            typography = type,
            content = content,
        )
    }
}
