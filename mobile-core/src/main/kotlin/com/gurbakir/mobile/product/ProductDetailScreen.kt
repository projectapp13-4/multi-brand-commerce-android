@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@file:Suppress("FunctionNaming", "MagicNumber", "TooManyFunctions")

package com.gurbakir.mobile.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.catalog.CatalogError
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.ui.CartIconAction
import com.gurbakir.mobile.ui.CommerceStatePanel
import com.gurbakir.mobile.ui.PriceBlock
import com.gurbakir.mobile.ui.PriceBlockEmphasis
import com.gurbakir.mobile.ui.consumeDestinationInsets
import com.gurbakir.mobile.wishlist.WishlistMembershipUiState
import com.gurbakir.mobile.wishlist.WishlistProductIconButton
import com.gurbakir.mobile.wishlist.productAction
import com.gurbakir.storefront.StorefrontProductDetail
import com.gurbakir.storefront.StorefrontProductOption

@Composable
fun ProductDetailScreen(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    wishlist: WishlistMembershipUiState? = null,
    presentation: ProductDetailPresentation = ProductDetailPresentation.Standard
) {
    CompositionLocalProvider(LocalProductDetailPresentation provides presentation) {
        BoxWithConstraints {
            val fontScale = LocalDensity.current.fontScale
            val gallery = presentation is ProductDetailPresentation.Gallery
            val wide = (gallery || isExpandedProductLayout(maxWidth)) && isGalleryProductLayout(maxWidth, fontScale)
            val integrated = state.showsProduct && state.displayMedia.isNotEmpty() && !wide && fontScale < 1.5f
            ProductDetailDestination(state, actions, wishlist, wide, integrated)
        }
    }
}

@Composable
private fun ProductDetailDestination(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    wishlist: WishlistMembershipUiState?,
    wide: Boolean,
    integrated: Boolean
) {
    val gallery = LocalProductDetailPresentation.current as? ProductDetailPresentation.Gallery
    val details = rememberLazyListState()
    val mediaFocus = rememberProductGalleryFocus(state, details, wide)
    val choices = rememberProductOptionFlow(state, actions, details, wide)
    val reading by remember(details) {
        derivedStateOf { details.firstVisibleItemIndex > 0 || details.firstVisibleItemScrollOffset > 0 }
    }
    val utilities: @Composable () -> Unit = {
        ProductUtilities(state.product, actions, wishlist)
    }
    ProductPageScaffold(
        title = stringResource(gallery?.titleResource ?: R.string.product_detail_title),
        gallery = gallery != null,
        integrated = integrated,
        reading = reading,
        onBack = actions.onBack,
        utilities = utilities,
        purchase = {
            if (state.product != null && !wide) ProductPurchaseBar(state, actions, choices.pending, choices.goToPending)
        }
    ) { padding ->
        val purchase: @Composable () -> Unit = {
            ProductPurchaseBar(state, actions, choices.pending, choices.goToPending, includeNavigationBarInset = false)
        }
        val photograph: @Composable () -> Unit = {
            ProductGallery(
                state,
                actions,
                focus = mediaFocus,
                navigation = if (integrated) {
                    { horizontal -> if (!reading) ProductStageNavigation(horizontal, actions.onBack, utilities) }
                } else {
                    null
                }
            )
        }
        ProductDetailBody(
            state, actions.copy(onSelectOption = choices.select), padding, wide, details, photograph, purchase,
            activeGroup = choices.expanded,
            onInspect = choices.inspect
        )
    }
    if (state.mediaViewerOpen) {
        ArtworkMediaViewer(state, actions)
    }
}

@Composable
private fun ProductUtilities(
    product: StorefrontProductDetail?,
    actions: ProductDetailActions,
    wishlist: WishlistMembershipUiState?
) {
    product?.let { WishlistProductIconButton(it.id, wishlist.productAction(it.id, actions.onSetWishlist)) }
    CartIconAction(actions.onOpenCart)
}

@Composable
@Suppress("LongParameterList") // The shared stream and its wide media and purchase panes use the same route state.
private fun ProductDetailBody(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    padding: PaddingValues,
    wide: Boolean,
    details: LazyListState,
    photograph: @Composable () -> Unit,
    purchase: @Composable () -> Unit,
    activeGroup: String?,
    onInspect: (String?) -> Unit
) {
    val modifier = Modifier.fillMaxSize().padding(padding).consumeDestinationInsets(padding)
    val content: LazyListScope.() -> Unit = {
        when {
            state.loading -> item {
                LinearProgressIndicator(Modifier.fillMaxWidth().testTag(ProductDetailTestTags.LOADING))
            }

            state.notFound -> item { ProductNotFound(actions.onBrowse) }

            state.failure != null -> item { CatalogError(state.failure, actions.onRetry, ProductDetailTestTags.ERROR) }

            state.product != null -> {
                if (!wide) item(key = "photographs") { photograph() }
                item(key = "label") { ProductLabel(state) }
                items(state.displayOptions, key = { it.id }) { option ->
                    ProductOptionGroup(
                        option,
                        state,
                        actions,
                        expanded = option.name == activeGroup,
                        onInspect = onInspect
                    )
                }
                if (state.product.description.isNotBlank()) {
                    item(key = "description") {
                        ProductDescription(state.product)
                    }
                }
            }
        }
    }
    if (wide && state.showsProduct) {
        Row(modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Box(Modifier.weight(1.1f).fillMaxHeight()) { photograph() }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                LazyColumn(
                    state = details,
                    modifier = Modifier.weight(1f).testTag(ProductDetailTestTags.CONTENT),
                    content = content
                )
                purchase()
            }
        }
    } else {
        LazyColumn(state = details, modifier = modifier.testTag(ProductDetailTestTags.CONTENT), content = content)
    }
}

@Composable
private fun ProductLabel(state: ProductDetailUiState) {
    val product = requireNotNull(state.product)
    val spacing = LocalBrandSpacing.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp, vertical = spacing.normalDp.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
    ) {
        Text(
            product.title,
            style = LocalBrandProductTypography.current.title,
            modifier = Modifier.semantics { heading() }.testTag(ProductDetailTestTags.TITLE)
        )
        PriceBlock(
            minimumPrice = state.minimumPrice,
            maximumPrice = state.maximumPrice,
            currentPrice = state.selectedVariant?.price,
            compareAtPrice = state.selectedVariant?.compareAtPrice,
            availabilityText = state.availabilityText(),
            unavailable = state.hasUnavailableSelection,
            emphasis = PriceBlockEmphasis.DETAIL,
            priceTestTag = ProductDetailTestTags.PRICE,
            priceTextStyle = LocalBrandProductTypography.current.price,
            availabilityTestTag = ProductDetailTestTags.AVAILABILITY
        )
        if (state.invalidRequestedVariant) {
            Text(
                stringResource(R.string.product_variant_changed),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(ProductDetailTestTags.INVALID_VARIANT)
            )
        }
    }
}

@Composable
private fun ProductOptionGroup(
    option: StorefrontProductOption,
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    expanded: Boolean,
    onInspect: (String?) -> Unit
) {
    val values = if (expanded) {
        remember(state.product, state.selectedOptions, option) { state.valueStates(option) }
    } else {
        emptyList()
    }
    val canClear = expanded && state.selectedOptions.isNotEmpty() &&
        state.product?.variants?.any { it.availableForSale } == true
    VariantSelector(
        name = option.name,
        selectedValue = state.selectedOptions[option.name],
        values = values,
        expanded = expanded,
        onExpand = { onInspect(if (expanded) "" else option.name) },
        onSelect = { value ->
            actions.onSelectOption(option.name, value)
            onInspect(null)
        },
        onClearSelection = actions.onClearSelection?.takeIf { canClear }?.let { clear ->
            {
                clear()
                onInspect(null)
            }
        },
        clearSelectionEnabled = !state.addingToCart
    )
}

@Composable
private fun ProductNotFound(onBrowse: () -> Unit) {
    CommerceStatePanel(
        title = stringResource(R.string.product_not_found),
        body = stringResource(R.string.product_not_found_body),
        primaryActionLabel = stringResource(R.string.product_browse),
        onPrimaryAction = onBrowse,
        testTag = ProductDetailTestTags.NOT_FOUND
    )
}

@Composable
private fun ProductDescription(product: StorefrontProductDetail) {
    val spacing = LocalBrandSpacing.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp, vertical = spacing.sectionDp.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        Text(
            stringResource(R.string.product_description_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        val description = remember(product.description, product.descriptionHtml) { product.formattedDescription() }
        var expanded by rememberSaveable(product.id) { mutableStateOf(false) }
        var overflow by remember(description) { mutableStateOf(false) }
        Text(
            description,
            style = LocalBrandProductTypography.current.body,
            maxLines = if (expanded) Int.MAX_VALUE else DESCRIPTION_PREVIEW_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { overflow = it.hasVisualOverflow },
            modifier = Modifier.testTag(ProductDetailTestTags.DESCRIPTION)
        )
        if (overflow || expanded) {
            val label = if (expanded) R.string.product_show_less else R.string.product_read_description
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.heightIn(min = 48.dp).testTag(ProductDetailTestTags.DESCRIPTION_MORE)
            ) {
                Text(stringResource(label), style = LocalBrandProductTypography.current.action)
            }
        }
    }
}

internal fun isExpandedProductLayout(availableWidth: Dp): Boolean = availableWidth >= EXPANDED_PRODUCT_WIDTH

private val EXPANDED_PRODUCT_WIDTH = 840.dp

private const val DESCRIPTION_PREVIEW_LINES = 4
