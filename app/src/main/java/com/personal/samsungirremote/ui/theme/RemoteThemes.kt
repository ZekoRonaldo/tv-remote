package com.personal.samsungirremote.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.samsungirremote.R
import com.personal.samsungirremote.data.RemoteTheme

/** Everything a key needs to draw itself in a given theme. */
data class KeyLook(
    val brush: Brush? = null,
    val color: Color = Color.Unspecified,
    val contentColor: Color = Color.Unspecified,
    val borderColor: Color? = null,
    val borderWidth: Dp = 1.dp,
    val shape: Shape = RoundedCornerShape(20.dp),
    val shadow: Dp = 0.dp,
    val hardShadow: Color? = null,
    val fontFamily: FontFamily? = null,
    val fontWeight: FontWeight? = null,
    val fontSize: TextUnit? = null,
    val letterSpacing: TextUnit? = null,
    val uppercase: Boolean = false
) {
    fun border(): BorderStroke? = borderColor?.let { BorderStroke(borderWidth, it) }
}

/** How one theme paints the whole remote. */
data class RemoteThemeSpec(
    val theme: RemoteTheme,
    val background: Brush,
    val backgroundFallback: Color,
    val onBackground: Color,
    val titleColor: Color,
    val titleStyle: TextStyle,
    val topBarBrush: Brush? = null,
    val topBarBorder: Color? = null,
    val woodTexture: Boolean = false,
    val neonGrid: Boolean = false,
    val key: KeyLook,
    val accentKey: KeyLook,
    val rocker: KeyLook,
    val rockerKey: KeyLook,
    val dpadRing: KeyLook,
    val dpadArrow: KeyLook,
    val dpadOk: KeyLook
)

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold)
)
private val Oswald = FontFamily(Font(R.font.oswald_medium, FontWeight.Medium))
private val Playfair = FontFamily(Font(R.font.playfair_bold, FontWeight.Bold))
private val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_bold, FontWeight.Bold)
)
private val ArchivoBlack = FontFamily(Font(R.font.archivo_black_regular, FontWeight.Normal))
private val DMMono = FontFamily(Font(R.font.dm_mono_regular, FontWeight.Normal))

private fun vertical(colors: List<Color>): Brush =
    Brush.linearGradient(colors, start = Offset.Zero, end = Offset(0f, 2400f))

private fun radial(colors: List<Color>, center: Offset, radius: Float): Brush =
    Brush.radialGradient(colors, center = center, radius = radius)

/** The one place a theme's look is decided. */
@Composable
fun remoteThemeSpec(theme: RemoteTheme): RemoteThemeSpec {
    return when (theme) {
        RemoteTheme.GLASS -> RemoteThemeSpec(
            theme = theme,
            background = vertical(
                listOf(Color(0xFF1B2350), Color(0xFF0A0D18), Color(0xFF160B26), Color(0xFF22103A))
            ),
            backgroundFallback = Color(0xFF0A0D18),
            onBackground = Color(0xFFE9EDF9),
            titleColor = Color(0xFFEEF2FF),
            titleStyle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
            key = KeyLook(
                brush = vertical(listOf(Color(0x1EFFFFFF), Color(0x0DFFFFFF))),
                contentColor = Color(0xFFE6EBFA),
                borderColor = Color(0x2BFFFFFF),
                shape = RoundedCornerShape(22.dp),
                shadow = 6.dp,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            accentKey = KeyLook(
                brush = vertical(listOf(Color(0xFF9D7BFF), Color(0xFF38C8FF))),
                contentColor = Color(0xFF0B1024),
                borderColor = Color(0x73FFFFFF),
                shape = RoundedCornerShape(22.dp),
                shadow = 8.dp,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            rocker = KeyLook(
                brush = vertical(listOf(Color(0x16FFFFFF), Color(0x09FFFFFF))),
                borderColor = Color(0x26FFFFFF),
                shape = RoundedCornerShape(50),
                shadow = 6.dp
            ),
            rockerKey = KeyLook(
                brush = vertical(listOf(Color(0x0EFFFFFF), Color(0x0AFFFFFF))),
                contentColor = Color(0xFFE6EBFA),
                borderColor = Color(0x1AFFFFFF),
                shape = RoundedCornerShape(50),
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            dpadRing = KeyLook(
                brush = radial(listOf(Color(0x24FFFFFF), Color(0x09FFFFFF)), Offset(0.5f, 0.26f), 1f),
                borderColor = Color(0x2BFFFFFF),
                shape = CircleShape,
                shadow = 8.dp
            ),
            dpadArrow = KeyLook(
                brush = vertical(listOf(Color(0x0FFFFFFF), Color(0x0AFFFFFF))),
                contentColor = Color(0xFFCFD9F4),
                borderColor = Color(0x1AFFFFFF),
                shape = CircleShape
            ),
            dpadOk = KeyLook(
                brush = vertical(listOf(Color(0xFFA98CFF), Color(0xFF48C6FF))),
                contentColor = Color(0xFF0B1126),
                shape = CircleShape,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        )

        RemoteTheme.BRASS -> RemoteThemeSpec(
            theme = theme,
            background = vertical(listOf(Color(0xFF40281A), Color(0xFF2C1B12), Color(0xFF21130C))),
            backgroundFallback = Color(0xFF2C1B12),
            onBackground = Color(0xFFF0DFBC),
            titleColor = Color(0xFF3A2408),
            titleStyle = TextStyle(
                fontFamily = Playfair, fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = 2.sp
            ),
            topBarBrush = vertical(listOf(Color(0xFFF0D193), Color(0xFFC99A45), Color(0xFFA8781F))),
            topBarBorder = Color(0xFF6B4A12),
            woodTexture = true,
            key = KeyLook(
                brush = vertical(listOf(Color(0xFFF9E7BB), Color(0xFFE0BB74), Color(0xFFBD8D3F), Color(0xFFA3762C))),
                contentColor = Color(0xFF2A1A06),
                borderColor = Color(0xFF6F4D16),
                borderWidth = 1.dp,
                shape = RoundedCornerShape(13.dp),
                shadow = 3.dp,
                fontFamily = Oswald,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                uppercase = true
            ),
            accentKey = KeyLook(
                brush = vertical(listOf(Color(0xFFD8534A), Color(0xFFA52C22), Color(0xFF7D1C14))),
                contentColor = Color(0xFFF8E6C6),
                borderColor = Color(0xFF4A1109),
                shape = RoundedCornerShape(13.dp),
                shadow = 3.dp,
                fontFamily = Oswald,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                uppercase = true
            ),
            rocker = KeyLook(
                brush = vertical(listOf(Color(0xFFE8C88D), Color(0xFFA9792F))),
                borderColor = Color(0xFF6B4A12),
                shape = RoundedCornerShape(50),
                shadow = 3.dp
            ),
            rockerKey = KeyLook(
                brush = vertical(listOf(Color(0xFFFDF2D8), Color(0xFFE6CF9F))),
                contentColor = Color(0xFF2A1A06),
                borderColor = Color(0xFF8A6423),
                shape = RoundedCornerShape(50),
                fontFamily = Oswald,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                uppercase = true
            ),
            dpadRing = KeyLook(
                brush = radial(listOf(Color(0xFFF3DDAA), Color(0xFFC69A4C), Color(0xFF9D7128)), Offset(0.5f, 0.24f), 1.2f),
                borderColor = Color(0xFF6B4A12),
                borderWidth = 2.dp,
                shape = CircleShape,
                shadow = 6.dp
            ),
            dpadArrow = KeyLook(
                brush = radial(listOf(Color(0xFFFDF4DD), Color(0xFFE3CB98)), Offset(0.4f, 0.3f), 1f),
                contentColor = Color(0xFF4A3208),
                borderColor = Color(0xFF8A6423),
                shape = CircleShape
            ),
            dpadOk = KeyLook(
                brush = radial(listOf(Color(0xFFFFF6E2), Color(0xFFE8D3A6)), Offset(0.4f, 0.28f), 1f),
                contentColor = Color(0xFF3A2408),
                borderColor = Color(0xFF7D5A1C),
                shape = CircleShape,
                fontFamily = Playfair,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        )

        RemoteTheme.NEON -> RemoteThemeSpec(
            theme = theme,
            background = vertical(listOf(Color(0xFF05070D), Color(0xFF04060B), Color(0xFF0A0714))),
            backgroundFallback = Color(0xFF04060B),
            onBackground = Color(0xFFBFF6FF),
            titleColor = Color(0xFFC8FBFF),
            titleStyle = TextStyle(
                fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 6.sp
            ),
            neonGrid = true,
            key = KeyLook(
                color = Color(0x0B00E5FF),
                contentColor = Color(0xFFA9F2FF),
                borderColor = Color(0x8C00E5FF),
                shape = RoundedCornerShape(10.dp),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                uppercase = true
            ),
            accentKey = KeyLook(
                color = Color(0x17FF2D95),
                contentColor = Color(0xFFFFC2DF),
                borderColor = Color(0xFFFF2D95),
                shape = RoundedCornerShape(10.dp),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                uppercase = true
            ),
            rocker = KeyLook(
                color = Color(0x0800E5FF),
                borderColor = Color(0x6600E5FF),
                shape = RoundedCornerShape(50)
            ),
            rockerKey = KeyLook(
                contentColor = Color(0xFFA9F2FF),
                borderColor = Color(0x4700E5FF),
                shape = RoundedCornerShape(50),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                letterSpacing = 1.6.sp,
                uppercase = true
            ),
            dpadRing = KeyLook(
                brush = radial(listOf(Color(0x1700E5FF), Color(0x0400E5FF)), Offset(0.5f, 0.5f), 1f),
                borderColor = Color(0x8000E5FF),
                shape = CircleShape
            ),
            dpadArrow = KeyLook(
                contentColor = Color(0xFF8DEFFF),
                borderColor = Color(0x5900E5FF),
                shape = CircleShape
            ),
            dpadOk = KeyLook(
                color = Color(0x2400E5FF),
                contentColor = Color(0xFFE8FEFF),
                borderColor = Color(0xFF4FE9FF),
                shape = CircleShape,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.6.sp
            )
        )

        RemoteTheme.PAPER -> RemoteThemeSpec(
            theme = theme,
            background = vertical(listOf(Color(0xFFF7F4EC), Color(0xFFF4F1E9), Color(0xFFEFECE2))),
            backgroundFallback = Color(0xFFF4F1E9),
            onBackground = Color(0xFF26231D),
            titleColor = Color(0xFF211E18),
            titleStyle = TextStyle(fontFamily = Playfair, fontWeight = FontWeight.Bold, fontSize = 21.sp),
            topBarBorder = Color(0xFFDED6C5),
            key = KeyLook(
                color = Color(0xFFFFFDF7),
                contentColor = Color(0xFF2B2822),
                borderColor = Color(0xFFE0D8C7),
                shape = RoundedCornerShape(12.dp),
                shadow = 1.dp,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            accentKey = KeyLook(
                color = Color(0xFFB4542D),
                contentColor = Color(0xFFFFF8F1),
                borderColor = Color(0xFF9C4626),
                shape = RoundedCornerShape(12.dp),
                shadow = 1.dp,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            rocker = KeyLook(
                color = Color(0xFFFFFDF7),
                borderColor = Color(0xFFE0D8C7),
                shape = RoundedCornerShape(50)
            ),
            rockerKey = KeyLook(
                color = Color(0xFFFFFDF7),
                contentColor = Color(0xFF2B2822),
                borderColor = Color(0xFFEAE3D4),
                shape = RoundedCornerShape(50),
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            dpadRing = KeyLook(
                color = Color(0xFFFFFDF7),
                borderColor = Color(0xFFDDD4C1),
                shape = CircleShape,
                shadow = 1.dp
            ),
            dpadArrow = KeyLook(
                contentColor = Color(0xFF3A362E),
                borderColor = Color(0xFFE6DFD0),
                shape = CircleShape
            ),
            dpadOk = KeyLook(
                color = Color(0xFF26231D),
                contentColor = Color(0xFFF7F4EC),
                shape = CircleShape,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        )

        RemoteTheme.ARCADE -> RemoteThemeSpec(
            theme = theme,
            background = vertical(listOf(Color(0xFF2A1A5E), Color(0xFF1E1240), Color(0xFF150D2E), Color(0xFF100A24))),
            backgroundFallback = Color(0xFF150D2E),
            onBackground = Color(0xFFF4EFFF),
            titleColor = Color(0xFFFFD23F),
            titleStyle = TextStyle(
                fontFamily = ArchivoBlack, fontWeight = FontWeight.Normal, fontSize = 16.sp, letterSpacing = 0.5.sp
            ),
            key = KeyLook(
                brush = vertical(listOf(Color(0xFFFFFFFF), Color(0xFFE9E3FA))),
                contentColor = Color(0xFF241443),
                borderColor = Color(0xFF241443),
                borderWidth = 2.dp,
                shape = RoundedCornerShape(16.dp),
                hardShadow = Color(0xFF241443),
                fontFamily = ArchivoBlack,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                uppercase = true
            ),
            accentKey = KeyLook(
                brush = vertical(listOf(Color(0xFFFF7A72), Color(0xFFE5344A))),
                contentColor = Color.White,
                borderColor = Color(0xFF4D0D1B),
                borderWidth = 2.dp,
                shape = RoundedCornerShape(16.dp),
                hardShadow = Color(0xFF4D0D1B),
                fontFamily = ArchivoBlack,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                uppercase = true
            ),
            rocker = KeyLook(
                brush = vertical(listOf(Color(0xFF2C1A52), Color(0xFF1D1139))),
                borderColor = Color(0xFF0E0722),
                borderWidth = 2.dp,
                shape = RoundedCornerShape(50)
            ),
            rockerKey = KeyLook(
                brush = vertical(listOf(Color(0xFFFFFFFF), Color(0xFFE3DBF8))),
                contentColor = Color(0xFF241443),
                borderColor = Color(0xFF241443),
                borderWidth = 2.dp,
                shape = RoundedCornerShape(50),
                fontFamily = ArchivoBlack,
                fontWeight = FontWeight.Normal,
                fontSize = 9.sp,
                uppercase = true
            ),
            dpadRing = KeyLook(
                brush = vertical(listOf(Color(0xFF2F1C58), Color(0xFF1B0F36))),
                borderColor = Color(0xFF0D0620),
                borderWidth = 2.dp,
                shape = CircleShape,
                shadow = 6.dp
            ),
            dpadArrow = KeyLook(
                brush = vertical(listOf(Color(0xFF3B2470), Color(0xFF281650))),
                contentColor = Color(0xFFFFD23F),
                borderColor = Color(0xFF0D0620),
                borderWidth = 2.dp,
                shape = CircleShape,
                hardShadow = Color(0xFF0D0620)
            ),
            dpadOk = KeyLook(
                brush = vertical(listOf(Color(0xFFFFE27A), Color(0xFFF5B91B))),
                contentColor = Color(0xFF3A2400),
                borderColor = Color(0xFF6B4300),
                borderWidth = 2.dp,
                shape = CircleShape,
                hardShadow = Color(0xFF6B4300),
                fontFamily = ArchivoBlack,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp
            )
        )
    }
}

/** Paints the theme background: gradient, the walnut photo, and the neon grid. */
@Composable
fun RemoteThemeBackground(spec: RemoteThemeSpec, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(spec.background)) {
        if (spec.woodTexture) {
            Image(
                painter = painterResource(R.drawable.wood_walnut),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.9f
            )
        }
        if (spec.neonGrid) {
            Canvas(Modifier.fillMaxSize()) {
                val step = 26.dp.toPx()
                val thin = Color(0x0F00E5FF)
                var x = 0f
                while (x < size.width) {
                    drawLine(thin, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(thin, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x33FF2D95), Color(0x00FF2D95)),
                        center = Offset(size.width / 2f, size.height * 1.05f),
                        radius = size.height * 0.55f
                    ),
                    radius = size.height * 0.55f,
                    center = Offset(size.width / 2f, size.height * 1.05f)
                )
            }
        }
        content()
    }
}

/**
 * The Material colours for the rest of the app, so Settings, Macros, Learn/Test and the
 * scanner take the same theme as the remote.
 */
fun appColorScheme(theme: RemoteTheme): ColorScheme = when (theme) {
    RemoteTheme.GLASS -> darkColorScheme(
        primary = Color(0xFF9D7BFF),
        onPrimary = Color(0xFF0B1024),
        primaryContainer = Color(0xFF3A2A66),
        onPrimaryContainer = Color(0xFFE7DEFF),
        secondary = Color(0xFF48C6FF),
        onSecondary = Color(0xFF00131F),
        background = Color(0xFF080A12),
        onBackground = Color(0xFFE9EDF9),
        surface = Color(0xFF0E111C),
        onSurface = Color(0xFFE9EDF9),
        surfaceVariant = Color(0xFF1A1E2C),
        onSurfaceVariant = Color(0xFFB4BCD4),
        surfaceContainer = Color(0xFF121622),
        surfaceContainerHigh = Color(0xFF1A1F2E),
        surfaceContainerHighest = Color(0xFF232939),
        outline = Color(0xFF4A5168)
    )

    RemoteTheme.BRASS -> darkColorScheme(
        primary = Color(0xFFE0BB74),
        onPrimary = Color(0xFF2A1A06),
        primaryContainer = Color(0xFF5A3E12),
        onPrimaryContainer = Color(0xFFF9E7BB),
        secondary = Color(0xFFD8534A),
        onSecondary = Color(0xFFF8E6C6),
        background = Color(0xFF241509),
        onBackground = Color(0xFFF0DFBC),
        surface = Color(0xFF2C1B12),
        onSurface = Color(0xFFF0DFBC),
        surfaceVariant = Color(0xFF3A2517),
        onSurfaceVariant = Color(0xFFD8C3A0),
        surfaceContainer = Color(0xFF33200F),
        surfaceContainerHigh = Color(0xFF3D2716),
        surfaceContainerHighest = Color(0xFF4A3020),
        outline = Color(0xFF7A5A2E)
    )

    RemoteTheme.NEON -> darkColorScheme(
        primary = Color(0xFF4FE9FF),
        onPrimary = Color(0xFF00232B),
        primaryContainer = Color(0xFF0A3B44),
        onPrimaryContainer = Color(0xFFBFF6FF),
        secondary = Color(0xFFFF2D95),
        onSecondary = Color(0xFF33001A),
        background = Color(0xFF04060B),
        onBackground = Color(0xFFBFF6FF),
        surface = Color(0xFF070B12),
        onSurface = Color(0xFFBFF6FF),
        surfaceVariant = Color(0xFF0E1720),
        onSurfaceVariant = Color(0xFF7FD8E6),
        surfaceContainer = Color(0xFF0A1018),
        surfaceContainerHigh = Color(0xFF101A24),
        surfaceContainerHighest = Color(0xFF16232E),
        outline = Color(0xFF1F4C57)
    )

    RemoteTheme.PAPER -> lightColorScheme(
        primary = Color(0xFFB4542D),
        onPrimary = Color(0xFFFFF8F1),
        primaryContainer = Color(0xFFF3DCCF),
        onPrimaryContainer = Color(0xFF3A1608),
        secondary = Color(0xFF6B6459),
        onSecondary = Color(0xFFFFFDF7),
        background = Color(0xFFF4F1E9),
        onBackground = Color(0xFF26231D),
        surface = Color(0xFFF7F4EC),
        onSurface = Color(0xFF26231D),
        surfaceVariant = Color(0xFFEAE3D4),
        onSurfaceVariant = Color(0xFF6B6459),
        surfaceContainer = Color(0xFFF1EDE2),
        surfaceContainerHigh = Color(0xFFEAE3D4),
        surfaceContainerHighest = Color(0xFFE2DAC8),
        outline = Color(0xFFB8AE99)
    )

    RemoteTheme.ARCADE -> darkColorScheme(
        primary = Color(0xFFFFD23F),
        onPrimary = Color(0xFF3A2400),
        primaryContainer = Color(0xFF5A3D00),
        onPrimaryContainer = Color(0xFFFFE27A),
        secondary = Color(0xFFE5344A),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFF150D2E),
        onBackground = Color(0xFFF4EFFF),
        surface = Color(0xFF1E1240),
        onSurface = Color(0xFFF4EFFF),
        surfaceVariant = Color(0xFF2A1A52),
        onSurfaceVariant = Color(0xFFC9B8F5),
        surfaceContainer = Color(0xFF241543),
        surfaceContainerHigh = Color(0xFF2E1B54),
        surfaceContainerHighest = Color(0xFF3A2368),
        outline = Color(0xFF6A3FB0)
    )
}
