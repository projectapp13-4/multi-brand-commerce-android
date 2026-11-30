@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.product

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.cart.CartFailureCategory
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.home.localizedText
import com.gurbakir.mobile.ui.PriceBlock

@Composable
internal fun ProductPurchaseBar(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    onChooseOptions: () -> Unit
) {
    val spacing = LocalBrandSpacing.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().testTag(ProductDetailTestTags.PURCHASE_BAR)
    ) {
        Column {
            HorizontalDivider()
            Column(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(
                    WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
                )
                    .padding(horizontal = spacing.generousDp.dp, vertical = spacing.compactDp.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
            ) {
                if (state.purchaseIntent != null) {
                    ValidPurchase(state, actions, onChooseOptions)
                } else if (state.product?.variants?.any { it.availableForSale } == true &&
                    state.displayOptions.isNotEmpty()
                ) {
                    ChoiceButton(state, onChooseOptions)
                } else {
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.product_sold_out),
                            Modifier.weight(1f).testTag(ProductDetailTestTags.PURCHASE_AVAILABILITY),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (state.displayOptions.isNotEmpty()) {
                            TextButton(
                                onClick = onChooseOptions,
                                modifier = Modifier.testTag(ProductDetailTestTags.CHOOSE_OPTIONS)
                            ) {
                                Text(stringResource(R.string.shopper_view_options))
                            }
                        }
                    }
                }
                ProductCartFeedback(state, actions)
            }
        }
    }
}

@Composable
private fun ValidPurchase(state: ProductDetailUiState, actions: ProductDetailActions, onChooseOptions: () -> Unit) {
    val summary: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(
                requireNotNull(state.selectedVariant).price.localizedText(),
                style = if (isGalleryProductPresentation()) {
                    LocalBrandProductTypography.current.price
                } else {
                    MaterialTheme.typography.titleMedium
                },
                modifier = Modifier.testTag(ProductDetailTestTags.PURCHASE_PRICE)
            )
            if (state.displayOptions.isNotEmpty()) {
                val editLabel = stringResource(R.string.shopper_edit_options)
                Row(
                    Modifier.clickable(onClickLabel = editLabel, role = Role.Button, onClick = onChooseOptions)
                        .heightIn(min = 48.dp).testTag(ProductDetailTestTags.EDIT_OPTIONS),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.displayOptions.mapNotNull { state.selectedOptions[it.name] }.joinToString(" · "),
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Icon(painterResource(R.drawable.ic_expand_more), contentDescription = editLabel)
                }
            }
        }
    }
    if (LocalDensity.current.fontScale >= LARGE_PURCHASE_TEXT) {
        summary(Modifier.fillMaxWidth())
        AddToCartButton(state, actions.onAddToCart, Modifier.fillMaxWidth())
    } else {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            summary(Modifier.weight(1f))
            AddToCartButton(state, actions.onAddToCart, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ChoiceButton(state: ProductDetailUiState, onChooseOptions: () -> Unit) {
    Button(
        onClick = onChooseOptions,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag(ProductDetailTestTags.CHOOSE_OPTIONS)
    ) {
        Text(state.choicePrompt(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Icon(painterResource(R.drawable.ic_expand_more), null)
    }
}

@Composable
private fun ProductDetailUiState.choicePrompt(): String {
    val next = displayOptions.firstOrNull { it.name !in selectedOptions }
    return if (next != null) {
        stringResource(R.string.product_choose_option, next.name)
    } else {
        stringResource(R.string.product_choose_options)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductChoiceSheet(state: ProductDetailUiState, actions: ProductDetailActions, onClose: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    val title = stringResource(R.string.shopper_product_options)
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.semantics { paneTitle = title }
    ) {
        ProductChoiceHeader(title, onClose)
        LazyColumn(
            Modifier.fillMaxWidth().weight(1f, fill = false).testTag(ProductDetailTestTags.OPTION_LIST),
            contentPadding = PaddingValues(horizontal = spacing.generousDp.dp, vertical = spacing.normalDp.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
        ) {
            item {
                Text(requireNotNull(state.product).title, style = MaterialTheme.typography.titleMedium)
                PriceBlock(
                    minimumPrice = state.minimumPrice,
                    maximumPrice = state.maximumPrice,
                    currentPrice = state.selectedVariant?.price,
                    compareAtPrice = state.selectedVariant?.compareAtPrice,
                    unavailable = state.hasUnavailableSelection,
                    availabilityText = state.availabilityText(),
                    priceTestTag = ProductDetailTestTags.PURCHASE_PRICE
                )
            }
            items(state.displayOptions, key = { it.id }) { option -> ProductOptionGroup(option, state, actions) }
        }
        HorizontalDivider()
        Column(Modifier.fillMaxWidth().padding(horizontal = spacing.generousDp.dp, vertical = spacing.normalDp.dp)) {
            if (state.purchaseIntent != null) {
                AddToCartButton(
                    state,
                    onAdd = {
                        actions.onAddToCart()
                        onClose()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val message = if (state.product?.variants?.none { it.availableForSale } == true) {
                    stringResource(R.string.product_sold_out)
                } else {
                    state.choicePrompt()
                }
                Text(
                    message,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    }.testTag(ProductDetailTestTags.PURCHASE_AVAILABILITY)
                )
            }
        }
    }
}

@Composable
private fun ProductChoiceHeader(title: String, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = LocalBrandSpacing.current.generousDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag(ProductDetailTestTags.CLOSE_OPTIONS)) {
            Icon(painterResource(R.drawable.ic_search_clear), stringResource(R.string.close))
        }
    }
}

@Composable
private fun AddToCartButton(state: ProductDetailUiState, onAdd: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onAdd,
        enabled = state.purchaseIntent != null && !state.addingToCart,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.heightIn(min = MINIMUM_TOUCH_TARGET_SIZE).testTag(ProductDetailTestTags.ADD_TO_CART)
    ) {
        Text(
            if (state.addingToCart) {
                stringResource(R.string.product_adding_to_cart)
            } else {
                stringResource(R.string.product_add_to_cart)
            },
            style = if (isGalleryProductPresentation()) {
                LocalBrandProductTypography.current.action
            } else {
                MaterialTheme.typography.labelLarge
            }
        )
    }
}

@Composable
private fun ProductCartFeedback(state: ProductDetailUiState, actions: ProductDetailActions) {
    val feedback = state.cartFeedbackResource()
    feedback?.let { message ->
        Column(
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(LocalBrandSpacing.current.compactDp.dp)
        ) {
            Text(
                stringResource(message),
                color =
                    if (state.cartFeedback == ProductCartFeedback.ADDED) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                modifier = Modifier.testTag(ProductDetailTestTags.CART_FEEDBACK)
            )
            if (state.cartFeedback == ProductCartFeedback.ADDED || state.cartFeedback == ProductCartFeedback.ADJUSTED) {
                TextButton(
                    onClick = actions.onOpenCart,
                    modifier = Modifier.testTag(ProductDetailTestTags.OPEN_CART)
                ) {
                    Text(stringResource(R.string.cart_open))
                }
            }
        }
    }
}

private fun ProductDetailUiState.cartFeedbackResource(): Int? = when {
    cartFeedback == ProductCartFeedback.ADDED -> R.string.product_added_to_cart

    cartFeedback == ProductCartFeedback.ADJUSTED -> R.string.product_cart_adjusted

    cartFeedback == ProductCartFeedback.RESTRICTED -> R.string.product_cart_restricted

    cartFailure?.category == CartFailureCategory.QUANTITY_OR_AVAILABILITY ->
        R.string.product_cart_quantity_error

    cartFailure?.category == CartFailureCategory.UNAVAILABLE -> R.string.product_cart_unavailable

    cartFailure != null -> R.string.product_cart_error

    else -> null
}

private val MINIMUM_TOUCH_TARGET_SIZE = 48.dp
private const val LARGE_PURCHASE_TEXT = 1.5f
