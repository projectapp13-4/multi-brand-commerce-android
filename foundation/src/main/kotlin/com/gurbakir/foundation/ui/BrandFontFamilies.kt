package com.gurbakir.foundation.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.gurbakir.foundation.R

/** Application-owned font bindings. Resource names in configuration never resolve fonts implicitly. */
@Immutable
data class BrandFontFamilies(val functional: FontFamily, val editorial: FontFamily = functional) {
    constructor() : this(StorefrontBody, StorefrontDisplay)
}

private val StorefrontBody = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold)
)
private val StorefrontDisplay = FontFamily(Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold))

/** Explicit opt-in styles for short editorial copy; commerce Material styles remain functional. */
@Immutable
data class BrandEditorialTypography(val hero: TextStyle, val title: TextStyle)

val LocalBrandEditorialTypography = staticCompositionLocalOf {
    BrandEditorialTypography(TextStyle(fontFamily = FontFamily.SansSerif), TextStyle(fontFamily = FontFamily.SansSerif))
}
