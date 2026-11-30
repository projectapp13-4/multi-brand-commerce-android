package com.gurbakir.mobile.product

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester

internal class ProductGalleryFocus {
    val photograph = FocusRequester()
    val expand = FocusRequester()
    var openedBy: FocusRequester? = null
}

@Composable
internal fun rememberProductGalleryFocus(
    state: ProductDetailUiState,
    details: LazyListState,
    wide: Boolean
): ProductGalleryFocus {
    val focus = remember { ProductGalleryFocus() }
    LaunchedEffect(state.mediaViewerOpen) {
        if (!state.mediaViewerOpen) {
            focus.openedBy?.let { opener ->
                if (state.showsProduct && state.displayMedia.isNotEmpty()) {
                    if (!wide) details.scrollToItem(0)
                    withFrameNanos { }
                    opener.requestFocus()
                }
                focus.openedBy = null
            }
        }
    }
    return focus
}
