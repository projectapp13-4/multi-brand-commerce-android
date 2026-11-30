@file:Suppress("FunctionNaming", "MagicNumber", "LongParameterList")

package com.gurbakir.mobile.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.storefront.StorefrontMedia

@Composable
internal fun HomeCover(
    title: String,
    subtitle: String,
    media: StorefrontMedia?,
    gallery: Boolean,
    viewport: Dp,
    tag: String,
    imageTag: String,
    onOpen: () -> Unit,
    captionTag: String = "",
    collection: Boolean = false,
    trailing: @Composable () -> Unit = {}
) {
    BoxWithConstraints(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).testTag(tag)) {
        val geometry = coverGeometry(maxWidth, viewport, media, gallery, collection, LocalDensity.current.fontScale)
        val picture: @Composable (Modifier) -> Unit = { modifier ->
            media?.let {
                Box(modifier.height(geometry.height).testTag(imageTag)) {
                    HomeMedia(it, title, Modifier.fillMaxSize(), if (gallery) ContentScale.Fit else ContentScale.Crop)
                }
            }
        }
        val caption: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = LocalBrandEditorialTypography.current.hero,
                        modifier = Modifier.weight(1f).semantics { heading() }
                    )
                    trailing()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f, fill = false).then(
                            if (captionTag.isEmpty()) Modifier else Modifier.testTag(captionTag)
                        )
                    )
                    Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(17.dp))
                }
            }
        }
        val beside = geometry.besideWidth
        if (beside != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(geometry.gap)
            ) {
                picture(Modifier.width(beside))
                caption(Modifier.weight(1f))
            }
        } else {
            Column {
                picture(Modifier.fillMaxWidth())
                caption(Modifier.fillMaxWidth())
            }
        }
    }
}

private data class CoverGeometry(val height: Dp, val gap: Dp, val besideWidth: Dp?)

private fun coverGeometry(
    width: Dp,
    viewport: Dp,
    media: StorefrontMedia?,
    gallery: Boolean,
    collection: Boolean,
    fontScale: Float
): CoverGeometry {
    val ratio = media?.aspectRatio()
    val regularText = fontScale < LARGE_TEXT_FONT_SCALE
    val portrait = collection && isPortraitSpread(ratio, width, regularText)
    val split = media != null && regularText && (width >= 720.dp || portrait)
    val gap = if (width < 600.dp) 18.dp else 28.dp
    val photoWidth = if (split) (width - gap) * .52f else width
    val height = coverHeight(photoWidth, viewport, ratio?.takeIf { gallery || portrait }, portrait && width < 600.dp)
    val beside = when {
        !split -> null
        portrait && ratio != null -> minOf(photoWidth, height * ratio)
        else -> photoWidth
    }
    return CoverGeometry(height, gap, beside)
}

private fun isPortraitSpread(ratio: Float?, width: Dp, regularText: Boolean): Boolean =
    regularText && ratio != null && ratio < .9f && width >= 300.dp

private fun StorefrontMedia.aspectRatio(): Float? {
    val w = width ?: 0
    val h = height ?: 0
    return if (w > 0 && h > 0) w.toFloat() / h else null
}

private fun coverHeight(width: Dp, viewport: Dp, ratio: Float?, phonePortrait: Boolean): Dp {
    val natural = ratio?.let { width / it } ?: (width * .75f)
    return if (phonePortrait) {
        minOf(natural, viewport * .40f, 228.dp).coerceAtLeast(48.dp)
    } else {
        minOf(natural, viewport * .46f, 352.dp).coerceAtLeast(48.dp)
    }
}
