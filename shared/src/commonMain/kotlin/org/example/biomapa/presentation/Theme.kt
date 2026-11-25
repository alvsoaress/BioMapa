package org.example.biomapa.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import biomapa.shared.generated.resources.Res
import biomapa.shared.generated.resources.fraunces_bold
import biomapa.shared.generated.resources.fraunces_semibold
import biomapa.shared.generated.resources.ibmplexmono_medium
import biomapa.shared.generated.resources.ibmplexmono_regular
import biomapa.shared.generated.resources.plusjakartasans_bold
import biomapa.shared.generated.resources.plusjakartasans_medium
import biomapa.shared.generated.resources.plusjakartasans_regular
import biomapa.shared.generated.resources.plusjakartasans_semibold
import org.jetbrains.compose.resources.Font

// Paleta "verde de trilha, papel de herbário e toque de lima".
private val BioMapaLightColors =
    lightColorScheme(
        primary = Color(0xFF1E6B44),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDBEDDD),
        onPrimaryContainer = Color(0xFF0C3A24),
        secondary = Color(0xFF6B8C39),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE9F1DF),
        onSecondaryContainer = Color(0xFF2F4A14),
        tertiary = Color(0xFFCDE86B),
        onTertiary = Color(0xFF0E2417),
        tertiaryContainer = Color(0xFFF1F7DA),
        onTertiaryContainer = Color(0xFF0E2417),
        background = Color(0xFFF2F6EE),
        onBackground = Color(0xFF0E2417),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0E2417),
        surfaceVariant = Color(0xFFE7EFDC),
        onSurfaceVariant = Color(0xFF55705F),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7FAF3),
        surfaceContainer = Color(0xFFE9F1DF),
        surfaceContainerHigh = Color(0xFFE7EFDC),
        surfaceContainerHighest = Color(0xFFDCE7D2),
        outline = Color(0xFF6F8A79),
        outlineVariant = Color(0xFFDCE7D2),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFCEAE8),
        onErrorContainer = Color(0xFFB3261E),
    )

private val BioMapaDarkColors =
    darkColorScheme(
        primary = Color(0xFF7CD9A2),
        onPrimary = Color(0xFF06170F),
        primaryContainer = Color(0xFF1C3A2A),
        onPrimaryContainer = Color(0xFF7CD9A2),
        secondary = Color(0xFFB4D183),
        onSecondary = Color(0xFF0B1410),
        secondaryContainer = Color(0xFF111E17),
        onSecondaryContainer = Color(0xFFB4D183),
        tertiary = Color(0xFFD8F084),
        onTertiary = Color(0xFF0B1410),
        tertiaryContainer = Color(0xFF22362B),
        onTertiaryContainer = Color(0xFFE9F4E6),
        background = Color(0xFF0B1410),
        onBackground = Color(0xFFE9F4E6),
        surface = Color(0xFF15211B),
        onSurface = Color(0xFFE9F4E6),
        surfaceVariant = Color(0xFF1B2A21),
        onSurfaceVariant = Color(0xFF9DB4A3),
        surfaceContainerLowest = Color(0xFF0B1410),
        surfaceContainerLow = Color(0xFF111E17),
        surfaceContainer = Color(0xFF15211B),
        surfaceContainerHigh = Color(0xFF1B2A21),
        surfaceContainerHighest = Color(0xFF22362B),
        outline = Color(0xFF8A9D8F),
        outlineVariant = Color(0xFF27382E),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF3A1714),
        onErrorContainer = Color(0xFFF2B8B5),
    )

// Cores do mapa ilustrado e da marca, que não têm papel equivalente no Material 3.
data class BioMapaExtraColors(
    val mapa: Color,
    val mapaQuadra: Color,
    val mapaVerde: Color,
    val mapaRua: Color,
    val logoInicio: Color,
    val logoFim: Color,
    val logoConteudo: Color,
    val lima: Color,
)

private val ExtraLight =
    BioMapaExtraColors(
        mapa = Color(0xFFE7EFDC),
        mapaQuadra = Color(0xFFCFE1BB),
        mapaVerde = Color(0xFFB9D49E),
        mapaRua = Color(0xFFFFFFFF),
        logoInicio = Color(0xFF2B7A55),
        logoFim = Color(0xFF0C3A24),
        logoConteudo = Color(0xFFFFFFFF),
        lima = Color(0xFFCDE86B),
    )

private val ExtraDark =
    BioMapaExtraColors(
        mapa = Color(0xFF1B2A21),
        mapaQuadra = Color(0xFF22362B),
        mapaVerde = Color(0xFF1F3A28),
        mapaRua = Color(0xFF34483B),
        logoInicio = Color(0xFF8BE3B0),
        logoFim = Color(0xFF2B7A55),
        logoConteudo = Color(0xFF06170F),
        lima = Color(0xFFD8F084),
    )

val LocalBioMapaColors = staticCompositionLocalOf { ExtraLight }

// Fonte monoespaçada para etiquetas, coordenadas e contagens.
val LocalMonoFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }

private val BioMapaShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

@Composable
private fun bioMapaTypography(): Typography {
    val fraunces =
        FontFamily(
            Font(Res.font.fraunces_semibold, FontWeight.SemiBold),
            Font(Res.font.fraunces_bold, FontWeight.Bold),
        )
    val jakarta =
        FontFamily(
            Font(Res.font.plusjakartasans_regular, FontWeight.Normal),
            Font(Res.font.plusjakartasans_medium, FontWeight.Medium),
            Font(Res.font.plusjakartasans_semibold, FontWeight.SemiBold),
            Font(Res.font.plusjakartasans_bold, FontWeight.Bold),
        )
    val base = Typography()

    fun TextStyle.titulo() = copy(fontFamily = fraunces, fontWeight = FontWeight.Bold)

    fun TextStyle.corpo() = copy(fontFamily = jakarta)

    return Typography(
        displayLarge = base.displayLarge.titulo(),
        displayMedium = base.displayMedium.titulo(),
        displaySmall = base.displaySmall.titulo().copy(letterSpacing = (-0.5).sp),
        headlineLarge = base.headlineLarge.titulo().copy(letterSpacing = (-0.5).sp),
        headlineMedium = base.headlineMedium.titulo(),
        headlineSmall = base.headlineSmall.titulo(),
        titleLarge = base.titleLarge.titulo(),
        titleMedium = base.titleMedium.corpo().copy(fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.corpo().copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.corpo(),
        bodyMedium = base.bodyMedium.corpo(),
        bodySmall = base.bodySmall.corpo(),
        labelLarge = base.labelLarge.corpo().copy(fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.corpo().copy(fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.corpo(),
    )
}

@Composable
private fun monoFontFamily() =
    FontFamily(
        Font(Res.font.ibmplexmono_regular, FontWeight.Normal),
        Font(Res.font.ibmplexmono_medium, FontWeight.Medium),
    )

@Composable
fun BioMapaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) BioMapaDarkColors else BioMapaLightColors
    val extras = if (darkTheme) ExtraDark else ExtraLight

    CompositionLocalProvider(
        LocalBioMapaColors provides extras,
        LocalMonoFontFamily provides monoFontFamily(),
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = bioMapaTypography(),
            shapes = BioMapaShapes,
            content = content,
        )
    }
}
