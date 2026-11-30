@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.home.localizedText

@Composable
internal fun CartLineCard(line: CartLine, mutating: Boolean, actions: CartActions) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag(CartTestTags.line(line.productId)),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CartLineIdentity(line, onOpen = { actions.onOpenProduct(line.productId) })
        CartQuantityControls(line, mutating, actions)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun CartLineIdentity(line: CartLine, onOpen: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(
            onClickLabel = stringResource(R.string.cart_open_product),
            role = Role.Button,
            onClick = onOpen
        ),
        horizontalArrangement = Arrangement.spacedBy(spacing.normalDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.size(88.dp, 104.dp)) {
            if (line.image == null) {
                Box(contentAlignment = Alignment.Center) { Text(stringResource(R.string.cart_no_image)) }
            } else {
                AsyncImage(
                    model = line.image.uri.toASCIIString(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
        ) {
            Text(line.productTitle, style = MaterialTheme.typography.titleMedium)
            if (line.variantTitle.isNotBlank() && line.variantTitle != "Default Title") {
                Text(line.variantTitle, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                stringResource(R.string.cart_unit_price, line.unitPrice.localizedText()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(line.totalPrice.localizedText(), style = MaterialTheme.typography.titleMedium)
            CartLineAvailability(line)
        }
    }
}

@Composable
private fun CartLineAvailability(line: CartLine) {
    if (!line.availableForSale) {
        Text(stringResource(R.string.cart_line_unavailable), color = MaterialTheme.colorScheme.error)
    } else if (line.currentlyNotInStock) {
        Text(stringResource(R.string.cart_line_backorder))
    }
}

@Composable
private fun CartQuantityControls(line: CartLine, mutating: Boolean, actions: CartActions) {
    val largeText = shouldStackCartQuantityControls(LocalDensity.current.fontScale)
    val remove: @Composable () -> Unit = {
        TextButton(
            onClick = { actions.onRemove(line.id) },
            enabled = !mutating && line.canRemove,
            modifier = Modifier.testTag(CartTestTags.remove(line.productId))
        ) {
            Text(stringResource(R.string.cart_remove))
        }
    }
    if (largeText) {
        Column {
            CartStepper(line, mutating, actions)
            remove()
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartStepper(line, mutating, actions)
            remove()
        }
    }
}

@Composable
private fun CartStepper(line: CartLine, mutating: Boolean, actions: CartActions) {
    Surface(
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            QuantityButton(
                symbol = "−",
                label = stringResource(R.string.cart_decrease),
                enabled = !mutating && line.previousQuantity != null,
                tag = CartTestTags.decrease(line.productId)
            ) { actions.onDecrease(line) }
            val quantityLabel = stringResource(R.string.cart_quantity, line.quantity)
            Text(
                line.quantity.toString(),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = quantityLabel
                    liveRegion = LiveRegionMode.Polite
                }
            )
            QuantityButton(
                symbol = "+",
                label = stringResource(R.string.cart_increase),
                enabled = !mutating && line.nextQuantity != null,
                tag = CartTestTags.increase(line.productId)
            ) { actions.onIncrease(line) }
        }
    }
}

@Composable
private fun QuantityButton(symbol: String, label: String, enabled: Boolean, tag: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.widthIn(min = 52.dp).testTag(tag)
    ) {
        Text(
            symbol,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.clearAndSetSemantics { contentDescription = label }
        )
    }
}

internal fun shouldStackCartQuantityControls(fontScale: Float): Boolean =
    fontScale >= STACK_QUANTITY_CONTROLS_FONT_SCALE

private const val STACK_QUANTITY_CONTROLS_FONT_SCALE = 1.5f
