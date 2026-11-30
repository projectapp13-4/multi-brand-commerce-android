@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "MagicNumber")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.ui.DestinationTitleAlignment
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.ui.withDestinationSpacing
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.CollectionCatalogSort

@Composable
fun CollectionScreen(
    state: CollectionUiState,
    actions: CollectionActions,
    wishlist: WishlistMembershipUiState? = null,
    presentation: CatalogPresentation = CatalogPresentation.Standard
) {
    DestinationScaffold(
        title = state.title ?: stringResource(R.string.collection_title_loading),
        level = DestinationLevel.SECONDARY,
        modifier = Modifier.testTag(CatalogTestTags.COLLECTION_ROOT),
        titleAlignment = DestinationTitleAlignment.CENTER,
        onNavigateUp = actions.onBack
    ) { padding ->
        if (presentation is CatalogPresentation.Gallery) {
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                CollectionGrid(
                    state,
                    padding,
                    actions,
                    wishlist,
                    galleryColumns = GridCells.Fixed(
                        galleryProductColumnCount(maxWidth, LocalDensity.current.fontScale)
                    )
                )
            }
        } else {
            CollectionGrid(state = state, contentPadding = padding, actions = actions, wishlist = wishlist)
        }
    }
}

@Composable
private fun CollectionGrid(
    state: CollectionUiState,
    contentPadding: PaddingValues,
    actions: CollectionActions,
    wishlist: WishlistMembershipUiState?,
    galleryColumns: GridCells? = null
) {
    val spacing = LocalBrandSpacing.current
    val gallery = galleryColumns != null
    LazyVerticalGrid(
        columns =
            galleryColumns
                ?: GridCells.Adaptive(minSize = catalogProductTileMinimumWidth(LocalDensity.current.fontScale)),
        modifier =
            (if (gallery) Modifier.widthIn(max = 720.dp) else Modifier).fillMaxSize()
                .consumeDestinationInsets(contentPadding)
                .testTag(CatalogTestTags.COLLECTION_GRID),
        contentPadding = contentPadding.withDestinationSpacing(),
        horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            CollectionControls(state = state, actions = actions, gallery = gallery)
        }
        collectionStateItems(state, actions, wishlist, spacing.normalDp.dp, gallery)
    }
}

private fun LazyGridScope.collectionStateItems(
    state: CollectionUiState,
    actions: CollectionActions,
    wishlist: WishlistMembershipUiState?,
    itemSpacing: Dp,
    gallery: Boolean
) {
    when {
        state.loadingInitial -> item(span = { GridItemSpan(maxLineSpan) }) {
            LinearProgressIndicator(Modifier.fillMaxWidth().testTag(CatalogTestTags.COLLECTION_LOADING))
        }

        state.notFound -> item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(R.string.collection_not_found),
                Modifier.testTag(CatalogTestTags.COLLECTION_NOT_FOUND)
            )
        }

        state.initialFailure != null -> item(span = { GridItemSpan(maxLineSpan) }) {
            CatalogError(state.initialFailure, actions.onRetry, CatalogTestTags.COLLECTION_ERROR)
        }

        state.isEmpty -> item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text =
                    if (state.selectedProductTypes.isEmpty()) {
                        stringResource(R.string.collection_empty)
                    } else {
                        stringResource(R.string.collection_filtered_empty)
                    },
                modifier = Modifier.testTag(CatalogTestTags.COLLECTION_EMPTY)
            )
        }

        else ->
            loadedProductItems(
                state,
                actions,
                wishlist,
                itemSpacing,
                gallery
            )
    }
}

private fun LazyGridScope.loadedProductItems(
    state: CollectionUiState,
    actions: CollectionActions,
    wishlist: WishlistMembershipUiState?,
    itemSpacing: Dp,
    gallery: Boolean
) {
    items(state.products, key = { it.id }) { product ->
        CatalogProductTile(
            product,
            onClick = { actions.onOpenProduct(product.id) },
            wishlist =
                wishlist.productAction(product.id, actions.onSetWishlist),
            gallery = gallery
        )
    }
    item(span = { GridItemSpan(maxLineSpan) }) {
        Column(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            when {
                state.loadingNext ->
                    LinearProgressIndicator(
                        Modifier.fillMaxWidth().testTag(CatalogTestTags.COLLECTION_NEXT_LOADING)
                    )

                state.nextPageFailure != null ->
                    CatalogError(state.nextPageFailure, actions.onLoadMore, CatalogTestTags.COLLECTION_NEXT_ERROR)

                state.hasNextPage ->
                    Button(
                        onClick = actions.onLoadMore,
                        modifier = Modifier.fillMaxWidth().testTag(CatalogTestTags.COLLECTION_LOAD_MORE)
                    ) {
                        Text(stringResource(R.string.collection_load_more))
                    }
            }
        }
    }
}

@Composable
private fun CollectionControls(state: CollectionUiState, actions: CollectionActions, gallery: Boolean) {
    if (state.loadingInitial || state.notFound || state.initialFailure != null) return
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = pluralStringResource(
                R.plurals.collection_loaded_count_compact,
                state.products.size,
                state.products.size
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically)
                .semantics { liveRegion = LiveRegionMode.Polite }.testTag(CatalogTestTags.COLLECTION_RESULT_COUNT)
        )
        state.productTypeFilter?.let { filter ->
            var expanded by remember { mutableStateOf(false) }
            Box {
                TextButton(
                    onClick = { expanded = true },
                    modifier = Modifier.heightIn(min = 48.dp)
                        .testTag(CatalogTestTags.COLLECTION_FILTER)
                ) {
                    Text(
                        if (state.selectedProductTypes.isEmpty()) {
                            filter.label
                        } else {
                            stringResource(
                                R.string.discovery_filter_count,
                                filter.label,
                                state.selectedProductTypes.size
                            )
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    filter.values.forEach { value ->
                        val active = value.value in state.selectedProductTypes
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.collection_filter_value, value.label, value.count)) },
                            trailingIcon = { Checkbox(checked = active, onCheckedChange = null) },
                            onClick = {
                                expanded = false
                                actions.onProductTypeToggled(value.value)
                            },
                            modifier = Modifier.semantics { selected = active }
                                .testTag(CatalogTestTags.filter(value.value))
                        )
                    }
                }
            }
        }
        CollectionSortAction(state.sort, actions.onSortSelected, gallery)
    }
}

@Composable
private fun CollectionSortAction(
    sort: CollectionCatalogSort,
    onSelect: (CollectionCatalogSort) -> Unit,
    gallery: Boolean
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        val label = stringResource(R.string.collection_sort_label, stringResource(sort.labelResourceId()))
        if (gallery) {
            TextButton(
                onClick = { expanded = true },
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.heightIn(min = 48.dp).testTag(CatalogTestTags.COLLECTION_SORT)
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        } else {
            TextButton(onClick = { expanded = true }, modifier = Modifier.testTag(CatalogTestTags.COLLECTION_SORT)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CollectionCatalogSort.entries.forEach { value ->
                DropdownMenuItem(
                    text = { Text(stringResource(value.labelResourceId())) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

private fun CollectionCatalogSort.labelResourceId(): Int = when (this) {
    CollectionCatalogSort.COLLECTION_DEFAULT -> R.string.collection_sort_featured
    CollectionCatalogSort.BEST_SELLING -> R.string.collection_sort_best_selling
    CollectionCatalogSort.NEWEST -> R.string.collection_sort_newest
    CollectionCatalogSort.PRICE_LOW_TO_HIGH -> R.string.collection_sort_price_low_high
    CollectionCatalogSort.PRICE_HIGH_TO_LOW -> R.string.collection_sort_price_high_low
    CollectionCatalogSort.TITLE_A_TO_Z -> R.string.collection_sort_title_a_z
    CollectionCatalogSort.TITLE_Z_TO_A -> R.string.collection_sort_title_z_a
}
