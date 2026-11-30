@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.mobile.core.R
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
    var imageFailed by remember(media.uri) { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            AsyncImage(
                model = media.uri.toASCIIString(),
                contentDescription = media.altText ?: fallbackDescription,
                contentScale = contentScale,
                onError = { imageFailed = true },
                onSuccess = { imageFailed = false },
                modifier = Modifier.fillMaxSize()
            )
            if (imageFailed) {
                Icon(
                    painterResource(R.drawable.ic_image_unavailable),
                    contentDescription = stringResource(R.string.gallery_image_unavailable),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
