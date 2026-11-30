@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.mobile.core.R
import com.gurbakir.storefront.StorefrontMedia

/** The parent owns stable image bounds; the same slot survives loading, success and failure. */
@Composable
internal fun CommercePhoto(media: StorefrontMedia?, description: String?, scale: ContentScale) {
    var status by remember(media?.uri) { mutableStateOf(if (media == null) PhotoState.MISSING else PhotoState.LOADING) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (media != null) {
            AsyncImage(
                model = media.uri.toASCIIString(),
                contentDescription = description,
                contentScale = scale,
                modifier = Modifier.fillMaxSize(),
                onLoading = { status = PhotoState.LOADING },
                onSuccess = { status = PhotoState.READY },
                onError = { status = PhotoState.MISSING }
            )
        }
        if (status != PhotoState.READY) {
            val unavailable = status == PhotoState.MISSING
            Icon(
                painterResource(R.drawable.ic_photo_placeholder),
                contentDescription = if (unavailable) stringResource(R.string.gallery_image_unavailable) else null,
                tint = if (unavailable) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

private enum class PhotoState { LOADING, READY, MISSING }
