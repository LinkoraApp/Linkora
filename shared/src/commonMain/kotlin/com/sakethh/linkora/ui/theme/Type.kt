package com.sakethh.linkora.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.sakethh.linkora.shared.generated.resources.Res
import com.sakethh.linkora.shared.generated.resources.googleSansFlex
import com.sakethh.linkora.shared.generated.resources.momo_signature
import org.jetbrains.compose.resources.Font

val googleSansFlexFontFamily
    @Composable
    get() =
        FontFamily(
            Font(
                resource = Res.font.googleSansFlex,
                weight = FontWeight.Normal,
                variationSettings =
                    FontVariation.Settings(
                        FontVariation.weight(460),
                        FontVariation.width(102f),
                    ),
            ),
            Font(
                resource = Res.font.googleSansFlex,
                weight = FontWeight.Medium,
                variationSettings =
                    FontVariation.Settings(
                        FontVariation.weight(560),
                        FontVariation.width(102f),
                    ),
            ),
            Font(
                resource = Res.font.googleSansFlex,
                weight = FontWeight.SemiBold,
                variationSettings =
                    FontVariation.Settings(
                        FontVariation.weight(660),
                        FontVariation.width(102f),
                    ),
            ),
        )

@Composable
private fun cursiveFontFamily() =
    FontFamily(Font(resource = Res.font.momo_signature, weight = FontWeight.Normal))

val MaterialTheme.wordmarkStyle: TextStyle
    @Composable
    get() =
        TextStyle(
            fontFamily = cursiveFontFamily(),
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
        )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun linkoraTypography(preferredFont: Font, fontScale: Float): Typography {
    val fontFamily = googleSansFlexFontFamily

    fun style(weight: FontWeight, size: TextUnit) =
        TextStyle(
            fontFamily = fontFamily,
            fontWeight = weight,
            fontSize = size * fontScale,
        )

    return Typography(
        displayLarge = style(FontWeight.Normal, 57.sp),
        displayMedium = style(FontWeight.Normal, 45.sp),
        displaySmall = style(FontWeight.Normal, 36.sp),
        headlineLarge = style(FontWeight.Normal, 32.sp),
        headlineMedium = style(FontWeight.Normal, 28.sp),
        headlineSmall = style(FontWeight.Normal, 24.sp),
        titleLarge = style(FontWeight.SemiBold, 20.sp),
        titleMedium = style(FontWeight.Medium, 16.sp),
        titleSmall = style(FontWeight.Normal, 14.sp),
        bodyLarge = style(FontWeight.Normal, 16.sp),
        bodyMedium = style(FontWeight.Normal, 14.sp),
        bodySmall = style(FontWeight.Normal, 12.sp),
        labelLarge = style(FontWeight.Medium, 14.sp),
        labelMedium = style(FontWeight.Medium, 12.sp),
        labelSmall = style(FontWeight.Medium, 11.sp),
        displayLargeEmphasized = style(FontWeight.SemiBold, 57.sp),
        displayMediumEmphasized = style(FontWeight.SemiBold, 45.sp),
        displaySmallEmphasized = style(FontWeight.SemiBold, 36.sp),
        headlineLargeEmphasized = style(FontWeight.SemiBold, 32.sp),
        headlineMediumEmphasized = style(FontWeight.SemiBold, 28.sp),
        headlineSmallEmphasized = style(FontWeight.SemiBold, 24.sp),
        titleLargeEmphasized = style(FontWeight.SemiBold, 20.sp),
        titleMediumEmphasized = style(FontWeight.SemiBold, 16.sp),
        titleSmallEmphasized = style(FontWeight.SemiBold, 14.sp),
        bodyLargeEmphasized = style(FontWeight.SemiBold, 16.sp),
        bodyMediumEmphasized = style(FontWeight.SemiBold, 14.sp),
        bodySmallEmphasized = style(FontWeight.SemiBold, 12.sp),
        labelLargeEmphasized = style(FontWeight.SemiBold, 14.sp),
        labelMediumEmphasized = style(FontWeight.SemiBold, 12.sp),
        labelSmallEmphasized = style(FontWeight.SemiBold, 11.sp),
    )
}
