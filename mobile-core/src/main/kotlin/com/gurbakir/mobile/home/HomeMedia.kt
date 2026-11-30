@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.home

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import com.gurbakir.mobile.ui.CommercePhoto
import com.gurbakir.storefront.StorefrontMedia

private const val HOME_MEDIA_ASPECT_RATIO = 3f / 4f

@Composable
internal fun HomeMedia(
    media: StorefrontMedia,
    fallbackDescription: String,
    contentScale: ContentScale = ContentScale.Fit,
    shape: Shape = RectangleShape
) {
    HomeMedia(
        media = media,
        fallbackDescription = fallbackDescription,
        modifier = Modifier.fillMaxWidth().aspectRatio(HOME_MEDIA_ASPECT_RATIO),
        contentScale = contentScale,
        shape = shape
    )
}

@Composable
internal fun HomeMedia(
    media: StorefrontMedia,
    fallbackDescription: String,
    modifier: Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    shape: Shape = RectangleShape
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
        modifier = modifier
    ) {
        CommercePhoto(media, media.altText ?: fallbackDescription, contentScale)
    }
}
