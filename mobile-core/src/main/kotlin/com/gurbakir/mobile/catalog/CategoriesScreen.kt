@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.home.HomeMedia
import com.gurbakir.mobile.ui.CartIconAction
import com.gurbakir.mobile.ui.CommerceSkeleton
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.LARGE_TEXT_FONT_SCALE
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import com.gurbakir.storefront.CatalogDiscoveryMediaSource

@Composable
fun CategoriesScreen(
    state: CategoriesUiState,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    presentation: CatalogPresentation = CatalogPresentation.Standard,
    onOpenCart: (() -> Unit)? = null
) {
    DestinationScaffold(
        title = stringResource(
            (presentation as? CatalogPresentation.Gallery)?.copy?.screenTitle ?: R.string.categories_title
        ),
        level = DestinationLevel.PRIMARY,
        modifier = Modifier.testTag(CatalogTestTags.CATEGORIES_ROOT),
        actions = { onOpenCart?.let { CartIconAction(it) } }
    ) { padding ->
        if (presentation is CatalogPresentation.Gallery) {
            GalleryCategoriesGrid(state, padding, onRetry, onOpenCollection, presentation)
        } else {
            CategoriesGrid(state, padding, onRetry, onOpenCollection)
        }
    }
}

@Composable
private fun CategoriesGrid(
    state: CategoriesUiState,
    contentPadding: PaddingValues,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit
) {
    val spacing = LocalBrandSpacing.current
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().consumeDestinationInsets(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        val columnCount = categoryColumnCount(maxWidth, LocalDensity.current.fontScale)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier =
                Modifier.widthIn(max = CATEGORY_GRID_MAX_WIDTH)
                    .fillMaxWidth()
                    .testTag(CatalogTestTags.CATEGORIES_GRID)
                    .fillMaxHeight(),
            contentPadding =
                contentPadding.withDestinationSpacing(
                    horizontal = spacing.generousDp.dp,
                    vertical = spacing.normalDp.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(spacing.generousDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
        ) {
            categoryStateItems(state, onRetry, onOpenCollection, singleColumn = columnCount == 1)
        }
    }
}

internal fun LazyGridScope.categoryStateItems(
    state: CategoriesUiState,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    singleColumn: Boolean = false
) {
    when (state) {
        CategoriesUiState.Loading -> {
            item(span = { GridItemSpan(maxLineSpan) }) { CommerceSkeleton(Modifier.fillMaxWidth().height(100.dp)) }
            repeat(CATEGORY_SKELETON_COUNT) {
                item { CommerceSkeleton(Modifier.fillMaxWidth().aspectRatio(CATEGORY_COVER_RATIO)) }
            }
        }

        CategoriesUiState.Empty -> item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.categories_empty), Modifier.testTag(CatalogTestTags.CATEGORIES_EMPTY))
        }

        is CategoriesUiState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
            CatalogError(state.failure, onRetry, CatalogTestTags.CATEGORIES_ERROR)
        }

        is CategoriesUiState.Content -> {
            val childCounts = state.items.mapNotNull { it.parentStableId }.groupingBy { it }.eachCount()
            items(
                state.items,
                key = { it.stableId },
                span = { item ->
                    GridItemSpan(if (item.depth == 0 || item.stableId in childCounts) maxLineSpan else 1)
                }
            ) { item ->
                val childCount = childCounts[item.stableId] ?: 0
                val open = { onOpenCollection(item.collection.handle) }
                if (item.depth == 0 || childCount > 0 || singleColumn) {
                    CategoryEntry(item, childCount, open)
                } else {
                    CategoryCover(item, open)
                }
            }
            categoryRefreshItems(state, onRetry)
        }
    }
}

@Composable
private fun CategoryEntry(item: CatalogCategoryItem, childCount: Int, onClick: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    val largeText = LocalDensity.current.fontScale >= LARGE_TEXT_FONT_SCALE
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(CatalogTestTags.category(item.collection.handle))
            .heightIn(min = 56.dp).padding(end = spacing.normalDp.dp),
        horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryPhoto(item, Modifier.width(if (largeText) 64.dp else 104.dp).aspectRatio(CATEGORY_COVER_RATIO))
        Column(
            Modifier.weight(1f).padding(vertical = spacing.normalDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
        ) {
            Text(
                text = item.title,
                style = LocalBrandEditorialTypography.current.title,
                modifier = Modifier.testTag(CatalogTestTags.categoryLabel(item.collection.handle))
            )
            if (childCount > 0) {
                Text(
                    pluralStringResource(R.plurals.catalog_subcategories, childCount, childCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CategoryCover(item: CatalogCategoryItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
            .testTag(CatalogTestTags.category(item.collection.handle)),
        verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.normalDp.dp)
    ) {
        CategoryPhoto(item, Modifier.fillMaxWidth().aspectRatio(CATEGORY_COVER_RATIO).clip(MaterialTheme.shapes.small))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.testTag(CatalogTestTags.categoryLabel(item.collection.handle))
        )
    }
}

@Composable
private fun CategoryPhoto(item: CatalogCategoryItem, modifier: Modifier) {
    HomeMedia(
        media = item.collection.media,
        fallbackDescription = item.title,
        modifier = modifier.testTag(CatalogTestTags.categoryMedia(item.collection.handle)),
        contentScale = if (item.collection.mediaSource == CatalogDiscoveryMediaSource.COLLECTION) {
            ContentScale.Crop
        } else {
            ContentScale.Fit
        }
    )
}

internal fun categoryColumnCount(availableWidth: Dp, fontScale: Float): Int = when {
    fontScale >= LARGE_TEXT_FONT_SCALE || availableWidth < 320.dp -> 1
    availableWidth >= 840.dp -> CATEGORY_EXPANDED_COLUMNS
    availableWidth >= 600.dp -> CATEGORY_MEDIUM_COLUMNS
    else -> 2
}

private const val CATEGORY_SKELETON_COUNT = 4
private const val CATEGORY_MEDIUM_COLUMNS = 3
private const val CATEGORY_EXPANDED_COLUMNS = 4
private const val CATEGORY_COVER_RATIO = 0.85f
private val CATEGORY_GRID_MAX_WIDTH = 960.dp

internal fun LazyGridScope.categoryRefreshItems(state: CategoriesUiState.Content, onRetry: () -> Unit) {
    if (state.refreshing) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
    state.partialFailure?.let { failure ->
        item(span = { GridItemSpan(maxLineSpan) }) {
            CatalogError(
                failure,
                onRetry,
                CatalogTestTags.CATEGORIES_PARTIAL_ERROR,
                partial = true
            )
        }
    }
}
