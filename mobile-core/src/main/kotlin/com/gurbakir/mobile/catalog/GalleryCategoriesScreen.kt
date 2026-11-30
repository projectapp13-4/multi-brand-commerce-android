@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CommercePhoto
import com.gurbakir.mobile.ui.CommerceSkeleton
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import com.gurbakir.storefront.CatalogDiscoveryMediaSource

@Composable
internal fun GalleryCategoriesGrid(
    state: CategoriesUiState,
    padding: PaddingValues,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    policy: CatalogPresentation.Gallery
) {
    BoxWithConstraints(
        Modifier.fillMaxSize().consumeDestinationInsets(padding),
        contentAlignment = Alignment.TopCenter
    ) {
        val fontScale = LocalDensity.current.fontScale
        val sections = (state as? CategoriesUiState.Content)?.let { gallerySections(it.items, policy) }
        val stacked = fontScale >= LARGE_TEXT_FONT_SCALE || (maxWidth < 360.dp && fontScale >= 1.3f)
        LazyVerticalGrid(
            columns = GridCells.Fixed(galleryColumnCount(maxWidth, fontScale)),
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight()
                .testTag(CatalogTestTags.CATEGORIES_GRID),
            contentPadding = padding.withDestinationSpacing(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (state is CategoriesUiState.Content && sections != null) {
                sections.featured?.let { item ->
                    item(key = item.stableId, span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.padding(bottom = 20.dp).testTag(CatalogTestTags.GALLERY_FEATURED)) {
                            GalleryFeatured(item, stacked) { onOpenCollection(item.collection.handle) }
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.padding(bottom = 16.dp)) { GalleryIntroduction(policy.copy) }
                }
                items(sections.covers, key = { it.stableId }) { item ->
                    Box(Modifier.padding(bottom = 20.dp)) {
                        GalleryCover(item) { onOpenCollection(item.collection.handle) }
                    }
                }
                galleryContinuation(sections, policy.copy, onOpenCollection)
                categoryRefreshItems(state, onRetry)
            } else if (state == CategoriesUiState.Loading) {
                repeat(4) {
                    item {
                        Box(Modifier.padding(bottom = 20.dp)) {
                            CommerceSkeleton(Modifier.fillMaxWidth().aspectRatio(.8f))
                        }
                    }
                }
            } else {
                categoryStateItems(state, onRetry, onOpenCollection)
            }
        }
    }
}

@Composable
private fun GalleryIntroduction(copy: CatalogGalleryCopy) {
    // Screen-local editorial scale: retain Newsreader/Karla and system font scaling,
    // without altering the brand's shared P2 typography or other screens.
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(copy.introTitle),
            style = LocalBrandEditorialTypography.current.hero.copy(fontSize = 24.sp, lineHeight = 30.sp),
            modifier = Modifier.testTag(CatalogTestTags.GALLERY_INTRO_TITLE)
        )
        Text(
            stringResource(copy.introBody),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag(CatalogTestTags.GALLERY_INTRO_BODY)
        )
    }
}

@Composable
private fun GalleryFeatured(item: CatalogCategoryItem, stacked: Boolean, onClick: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
        .testTag(CatalogTestTags.category(item.collection.handle))
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GalleryMedia(item, Modifier.fillMaxWidth().heightIn(max = if (stacked) 176.dp else 256.dp).aspectRatio(1.7f))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GalleryLabel(item, LocalBrandEditorialTypography.current.hero)
                Text(
                    stringResource(R.string.discovery_shop_collection),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(24.dp))
        }
    }
}

@Composable
private fun GalleryCover(item: CatalogCategoryItem, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
        Column(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .testTag(CatalogTestTags.category(item.collection.handle)),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GalleryMedia(item, Modifier.fillMaxWidth().aspectRatio(.8f))
            GalleryLabel(item, MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, lineHeight = 20.sp))
        }
    }
}

@Composable
private fun GalleryMedia(item: CatalogCategoryItem, modifier: Modifier) {
    Surface(
        modifier.testTag(CatalogTestTags.categoryMedia(item.collection.handle)),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        CommercePhoto(
            item.collection.media,
            item.collection.media.altText,
            if (item.collection.mediaSource == CatalogDiscoveryMediaSource.COLLECTION) {
                ContentScale.Crop
            } else {
                ContentScale.Fit
            }
        )
    }
}

@Composable
private fun GalleryLabel(item: CatalogCategoryItem, style: androidx.compose.ui.text.TextStyle) {
    Text(item.title, style = style, modifier = Modifier.testTag(CatalogTestTags.categoryLabel(item.collection.handle)))
}

private fun LazyGridScope.galleryContinuation(
    sections: CatalogGallerySections,
    copy: CatalogGalleryCopy,
    onOpen: (String) -> Unit
) {
    if (sections.children.isNotEmpty() || sections.remaining.isNotEmpty() || sections.allProducts != null) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    stringResource(copy.continuationTitle),
                    style = LocalBrandEditorialTypography.current.title.copy(fontSize = 18.sp, lineHeight = 24.sp)
                )
            }
        }
    }
    if (sections.children.isNotEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(copy.childrenTitle),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
    items(
        sections.children + sections.remaining + listOfNotNull(sections.allProducts),
        key = { it.stableId },
        span = { GridItemSpan(maxLineSpan) }
    ) { item ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .clickable(role = Role.Button) { onOpen(item.collection.handle) }
                .testTag(CatalogTestTags.category(item.collection.handle)),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GalleryMedia(item, Modifier.padding(vertical = 6.dp).size(52.dp))
            Box(Modifier.weight(1f)) { GalleryLabel(item, MaterialTheme.typography.bodyLarge) }
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                null,
                Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
