@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gurbakir.foundation.ui.LocalBrandEditorialTypography
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.home.HomeMedia
import com.gurbakir.mobile.ui.CartIconAction
import com.gurbakir.mobile.ui.DestinationLevel
import com.gurbakir.mobile.ui.DestinationScaffold
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState

@Composable
internal fun BrowseCatalogDestination(
    presentation: CatalogPresentation,
    onOpenProduct: (String) -> Unit,
    onOpenCart: () -> Unit,
    wishlist: WishlistMembershipUiState?,
    onSetWishlist: ((String, Boolean) -> Unit)?
) {
    val menu: CategoriesViewModel = hiltViewModel()
    val collection: CollectionViewModel = hiltViewModel()
    val categories by menu.state.collectAsStateWithLifecycle()
    val products by collection.state.collectAsStateWithLifecycle()
    BrowseCatalogScreen(
        categories,
        products,
        presentation,
        wishlist,
        actions = CollectionActions(
            onBack = {},
            onRetry = collection::retry,
            onSortSelected = collection::selectSort,
            onProductTypeToggled = collection::toggleProductType,
            onLoadMore = collection::loadNextPage,
            onOpenProduct = onOpenProduct,
            onSetWishlist = onSetWishlist
        ),
        onRetryMenu = menu::retry,
        onSelect = collection::start,
        onOpenCart = onOpenCart
    )
}

@Composable
@Suppress("LongParameterList", "LongMethod")
internal fun BrowseCatalogScreen(
    categories: CategoriesUiState,
    products: CollectionUiState,
    presentation: CatalogPresentation,
    wishlist: WishlistMembershipUiState?,
    actions: CollectionActions,
    onRetryMenu: () -> Unit,
    onSelect: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    var chosenHandle by rememberSaveable { mutableStateOf<String?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val menu = categories as? CategoriesUiState.Content
    val entries = menu?.items.orEmpty()
    val gallery = presentation as? CatalogPresentation.Gallery
    val selected = entries.firstOrNull { it.collection.handle == chosenHandle }
        ?: entries.firstOrNull { it.collection.handle == gallery?.featuredHandle }
        ?: entries.firstOrNull()
    if (menu == null || selected == null) {
        CategoriesScreen(if (menu == null) categories else CategoriesUiState.Empty, onRetryMenu, {}, presentation)
        return
    }
    val handle = selected.collection.handle
    LaunchedEffect(handle) { onSelect(handle) }
    DestinationScaffold(
        title = stringResource(gallery?.copy?.screenTitle ?: R.string.categories_title),
        level = DestinationLevel.PRIMARY,
        modifier = Modifier.testTag(CatalogTestTags.CATEGORIES_ROOT),
        actions = { CartIconAction(onOpenCart) }
    ) { padding ->
        key(handle) {
            CollectionResults(
                state =
                    products.takeIf {
                        it.handle == handle
                    } ?: CollectionUiState(handle = handle, loadingInitial = true),
                padding = padding,
                actions = actions,
                wishlist = wishlist,
                presentation = presentation
            ) {
                Column {
                    val parent = entries.firstOrNull { it.stableId == selected.parentStableId }
                    ActiveCollection(selected, parent?.title, gallery != null) { choosing = true }
                    if (menu.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
                    menu.partialFailure?.let {
                        CatalogError(it, onRetryMenu, CatalogTestTags.CATEGORIES_PARTIAL_ERROR, partial = true)
                    }
                }
            }
        }
    }
    if (choosing) {
        val select: (String) -> Unit = {
            chosenHandle = it
            choosing = false
        }
        ModalBottomSheet(
            onDismissRequest = {
                choosing = false
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Text(
                stringResource(R.string.storefront_choose_collection),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp).semantics { heading() }
            )
            CollectionChoices(entries, selected, gallery != null, select)
        }
    }
}

@Composable
private fun ActiveCollection(item: CatalogCategoryItem, parentTitle: String?, gallery: Boolean, onChoose: () -> Unit) {
    val change = stringResource(R.string.storefront_change_collection)
    Column {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = change, onClick = onChoose)
                .testTag(CatalogTestTags.BROWSE_CHOOSER).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeMedia(
                item.collection.media,
                item.title,
                Modifier.size(64.dp),
                if (gallery) ContentScale.Fit else ContentScale.Crop
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                parentTitle?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    item.title,
                    style = LocalBrandEditorialTypography.current.title,
                    modifier = Modifier.semantics {
                        heading()
                    }
                )
                Text(
                    change,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(painterResource(R.drawable.ic_expand_more), contentDescription = null)
        }
        HorizontalDivider()
    }
}

@Composable
private fun CollectionChoices(
    entries: List<CatalogCategoryItem>,
    selected: CatalogCategoryItem,
    gallery: Boolean,
    onSelect: (String) -> Unit
) {
    val start = entries.indexOf(selected).coerceAtLeast(0)
    LazyColumn(
        state = rememberLazyListState(initialFirstVisibleItemIndex = start),
        modifier = Modifier.fillMaxWidth().selectableGroup().testTag(CatalogTestTags.CATEGORIES_GRID),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
    ) {
        items(entries, key = { it.stableId }) { item ->
            val checked = item.stableId == selected.stableId
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(
                    selected = checked,
                    role = Role.RadioButton,
                    onClick = { onSelect(item.collection.handle) }
                ).testTag(CatalogTestTags.category(item.collection.handle))
                    .padding(start = if (item.depth > 0) 16.dp else 0.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeMedia(
                    item.collection.media,
                    item.title,
                    Modifier.size(48.dp),
                    if (gallery) ContentScale.Fit else ContentScale.Crop
                )
                val labelStyle = if (item.depth == 0) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.bodyLarge
                }
                Text(
                    item.title,
                    Modifier.weight(1f).testTag(CatalogTestTags.categoryLabel(item.collection.handle)),
                    style = labelStyle
                )
                RadioButton(selected = checked, onClick = null)
            }
            HorizontalDivider()
        }
    }
}
