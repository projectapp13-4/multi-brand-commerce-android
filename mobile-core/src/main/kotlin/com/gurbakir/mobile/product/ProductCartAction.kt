@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurbakir.foundation.ui.LocalBrandProductTypography
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.cart.CartFailureCategory
import com.gurbakir.mobile.core.R
import com.gurbakir.storefront.StorefrontProductOption

@Composable
internal fun ProductPurchaseBar(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    pending: StorefrontProductOption?,
    onChoose: () -> Unit,
    includeNavigationBarInset: Boolean = true
) {
    val spacing = LocalBrandSpacing.current
    val bottomInset = if (includeNavigationBarInset) {
        Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        )
    } else {
        Modifier
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().testTag(ProductDetailTestTags.PURCHASE_BAR)
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier.fillMaxWidth().then(
                    bottomInset
                ).padding(horizontal = spacing.generousDp.dp, vertical = spacing.compactDp.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
            ) {
                ProductCartFeedback(state, actions)
                PurchaseControl(state, actions, pending, onChoose)
            }
        }
    }
}

@Composable
private fun PurchaseControl(
    state: ProductDetailUiState,
    actions: ProductDetailActions,
    pending: StorefrontProductOption?,
    onChoose: () -> Unit
) {
    when {
        state.purchaseIntent != null -> {
            val label = if (state.addingToCart) {
                R.string.product_adding_to_cart
            } else {
                R.string.product_add_to_cart
            }
            PurchaseAction(
                stringResource(label),
                ProductDetailTestTags.ADD_TO_CART,
                !state.addingToCart,
                actions.onAddToCart
            )
        }

        pending != null && state.product?.variants?.any { it.availableForSale } == true -> {
            val prompt = if (state.selectedVariant?.availableForSale == false) {
                stringResource(R.string.product_choose_options)
            } else {
                stringResource(R.string.product_choose_option, pending.name)
            }
            PurchaseAction(prompt, ProductDetailTestTags.NEXT_OPTION, true, onChoose)
        }

        else -> Text(
            stringResource(
                if (state.product?.availableForSale == false) {
                    R.string.product_sold_out
                } else {
                    R.string.product_unavailable
                }
            ),
            style = LocalBrandProductTypography.current.action,
            modifier = Modifier.padding(
                vertical = LocalBrandSpacing.current.normalDp.dp
            ).testTag(ProductDetailTestTags.PURCHASE_AVAILABILITY)
        )
    }
}

@Composable
private fun PurchaseAction(label: String, tag: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag(tag)
    ) {
        Text(label, style = LocalBrandProductTypography.current.action)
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
