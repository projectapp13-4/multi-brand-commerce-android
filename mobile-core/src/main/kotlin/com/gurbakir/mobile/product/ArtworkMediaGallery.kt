@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.product

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.mobile.core.R
import com.gurbakir.storefront.StorefrontMedia

@Composable
internal fun ProductGallery(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    focus: ProductGalleryFocus,
    navigation: (@Composable BoxScope.(Boolean) -> Unit)? = null
) {
    val media = state.displayMedia
    val index = state.mediaIndex.coerceIn(0, media.lastIndex.coerceAtLeast(0))
    val openLabel = stringResource(R.string.product_media_expand)
    val onOpen: (FocusRequester) -> Unit = { opener ->
        focus.openedBy = opener
        actions.onOpenMediaViewer()
    }
    if (media.isEmpty()) {
        Box(
            Modifier.fillMaxWidth().height(88.dp).testTag(ProductDetailTestTags.MEDIA),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.product_no_media), Modifier.testTag("artwork-media-empty"))
        }
        return
    }
    val density = LocalDensity.current
    val windowHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    BoxWithConstraints(Modifier.fillMaxWidth().testTag(ProductDetailTestTags.MEDIA)) {
        val width = maxWidth
        val bounded = constraints.hasBoundedHeight
        Column {
            // Reserve the rail's measured height before allocating the rest to the wide photograph.
            val imageSize = if (bounded) {
                Modifier.weight(1f, fill = false).heightIn(max = 560.dp)
            } else {
                val fraction = if (density.fontScale >= 1.5f) 0.31f else 0.43f
                val first = state.product?.media?.firstOrNull()?.image ?: media.first()
                val fittedHeight = artworkGalleryHeight(width, first.width, first.height, windowHeight)
                Modifier.height(minOf(fittedHeight, windowHeight * fraction).coerceIn(132.dp, 340.dp))
            }
            val active = media[index]
            val horizontal = (active.width ?: 0) > (active.height ?: Int.MAX_VALUE)
            val safeImage = when {
                navigation == null -> Modifier
                horizontal -> Modifier.padding(top = 48.dp)
                else -> Modifier.padding(horizontal = 52.dp)
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().then(imageSize)
            ) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.fillMaxSize().then(safeImage).focusRequester(focus.photograph).focusable()
                            .clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(focus.photograph) }
                            .testTag(ProductDetailTestTags.MEDIA_OPEN)
                    ) {
                        key(media.map { it.uri }) {
                            ArtworkPager(media, index, requireNotNull(state.product).title, actions.onSelectMedia)
                        }
                    }
                    navigation?.invoke(this, horizontal)
                }
            }
            ProductGalleryRail(media, index, actions.onSelectMedia, focus.expand, onOpen)
        }
    }
}

@Composable
private fun ProductGalleryRail(
    media: List<StorefrontMedia>,
    index: Int,
    onSelect: (Int) -> Unit,
    expand: FocusRequester,
    onOpen: (FocusRequester) -> Unit
) {
    val strip = rememberLazyListState()
    LaunchedEffect(media, index) {
        val visible = strip.layoutInfo.visibleItemsInfo
        if (media.size > 1 && visible.none { it.index == index }) strip.scrollToItem(index)
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (media.size > 1) {
            LazyRow(
                state = strip,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(media, key = { _, item -> item.uri.toASCIIString() }) { page, item ->
                    ProductThumbnail(item, page, media.size, page == index) { onSelect(page) }
                }
            }
            Text(
                stringResource(R.string.product_media_position, index + 1, media.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("artwork-media-count")
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        IconButton(
            onClick = { onOpen(expand) },
            modifier = Modifier.focusRequester(expand).focusProperties { canFocus = true }
                .size(48.dp).testTag(ProductDetailTestTags.MEDIA_EXPAND)
        ) {
            Icon(painterResource(R.drawable.ic_artwork_expand), stringResource(R.string.product_media_expand))
        }
    }
}

@Composable
private fun ProductThumbnail(media: StorefrontMedia, index: Int, count: Int, selected: Boolean, onSelect: () -> Unit) {
    var failed by remember(media.uri) { mutableStateOf(false) }
    val position = stringResource(R.string.product_media_position, index + 1, count)
    val announcement = listOfNotNull(position, media.altText?.takeIf { it.isNotBlank() }).joinToString(", ")
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        Modifier.size(50.dp).selectable(selected, role = Role.Tab, onClick = onSelect)
            .semantics { contentDescription = announcement }.testTag(ProductDetailTestTags.thumbnail(index))
            .border(if (selected) 2.dp else 1.dp, border, shape).padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        if (failed) {
            Text((index + 1).toString(), style = MaterialTheme.typography.labelMedium)
        } else {
            AsyncImage(
                model = media.uri.toASCIIString(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                onError = { failed = true }
            )
        }
    }
}

@Composable
private fun ArtworkPager(media: List<StorefrontMedia>, index: Int, title: String, onSelect: (Int) -> Unit) {
    val pager = rememberPagerState(initialPage = index, pageCount = { media.size })
    val currentIndex by rememberUpdatedState(index)
    val currentOnSelect by rememberUpdatedState(onSelect)
    LaunchedEffect(index) {
        with(pager) { scroll(MutatePriority.PreventUserInput) { updateCurrentPage(index) } }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { if (it != currentIndex) currentOnSelect(it) }
    }
    HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
        ArtworkImage(media[page], title)
    }
}

@Composable
internal fun ArtworkImage(
    media: StorefrontMedia,
    title: String,
    modifier: Modifier = Modifier,
    onDarkBackground: Boolean = false,
    onDimensions: (Int, Int) -> Unit = { _, _ -> }
) {
    var attempt by remember(media.uri) { mutableIntStateOf(0) }
    var loading by remember(media.uri, attempt) { mutableStateOf(true) }
    var failed by remember(media.uri, attempt) { mutableStateOf(false) }
    val painted = if (!loading && !failed) Modifier.testTag("product-image-ready") else Modifier
    Box(modifier.fillMaxSize().then(painted), contentAlignment = Alignment.Center) {
        key(media.uri, attempt) {
            // AsyncImage resolves decode size from its constraints; zoom never requests original size.
            AsyncImage(
                model = media.uri.toASCIIString(),
                contentDescription = media.altText?.takeIf { it.isNotBlank() } ?: title,
                contentScale = ContentScale.Fit,
                onLoading = {
                    loading = true
                    failed = false
                },
                onSuccess = {
                    loading = false
                    failed = false
                    onDimensions(it.result.image.width, it.result.image.height)
                },
                onError = {
                    loading = false
                    failed = true
                },
                modifier = Modifier.fillMaxSize().testTag("artwork-image")
            )
        }
        when {
            failed -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .testTag("artwork-image-error")
            ) {
                Text(
                    stringResource(R.string.artwork_image_failed),
                    color = if (onDarkBackground) Color.White else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(
                    onClick = { attempt++ },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (onDarkBackground) Color.White else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("artwork-image-retry")
                ) {
                    Text(stringResource(R.string.retry))
                }
            }

            loading -> CircularProgressIndicator(
                Modifier.size(32.dp).testTag("artwork-image-loading"),
                color = if (onDarkBackground) Color.White else MaterialTheme.colorScheme.primary,
                strokeWidth = 2.dp
            )
        }
    }
}

@Composable
internal fun ArtworkMediaArrow(
    next: Boolean,
    enabled: Boolean,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        modifier = Modifier.size(
            48.dp
        ).testTag(if (next) ProductDetailTestTags.MEDIA_NEXT else ProductDetailTestTags.MEDIA_PREVIOUS)
    ) {
        Icon(
            painterResource(R.drawable.ic_arrow_back),
            stringResource(if (next) R.string.product_media_next else R.string.product_media_previous),
            Modifier.size(20.dp).rotate(if (next) 180f else 0f)
        )
    }
}
