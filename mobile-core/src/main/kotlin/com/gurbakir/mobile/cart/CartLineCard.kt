@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.cart

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurbakir.foundation.ui.LocalBrandSpacing
import com.gurbakir.mobile.core.R
import com.gurbakir.mobile.home.localizedText

@Composable
internal fun CartLineCard(line: CartLine, mutating: Boolean, actions: CartActions) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().testTag(CartTestTags.line(line.productId)),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        CartLineIdentity(line, onOpen = { actions.onOpenProduct(line.productId) })
        CartLineControls(line, mutating, actions)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun CartLineIdentity(line: CartLine, onOpen: () -> Unit) {
    val spacing = LocalBrandSpacing.current
    val openLabel = stringResource(R.string.collection_open_product, line.productTitle)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = openLabel, onClick = onOpen),
        horizontalArrangement = Arrangement.spacedBy(spacing.generousDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        line.image?.let { image ->
            AsyncImage(
                model = image.uri.toASCIIString(),
                contentDescription = image.altText,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(76.dp).clip(MaterialTheme.shapes.small)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)
        ) {
            Text(line.productTitle, style = MaterialTheme.typography.titleMedium)
            if (line.variantTitle.isNotBlank() && line.variantTitle != "Default Title") {
                Text(line.variantTitle, style = MaterialTheme.typography.bodyMedium)
            }
            if (line.quantity != 1 || line.unitPrice != line.totalPrice) {
                Text(
                    stringResource(R.string.cart_unit_price, line.unitPrice.localizedText()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(line.totalPrice.localizedText(), style = MaterialTheme.typography.titleMedium)
            CartLineAvailability(line)
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
private fun CartLineControls(line: CartLine, mutating: Boolean, actions: CartActions) {
    val stackControls = shouldStackCartQuantityControls(LocalDensity.current.fontScale)
    val spacing = LocalBrandSpacing.current
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
            if (stackControls) CartQuantityLabel(line)
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.small) {
                Row(
                    modifier = if (stackControls) Modifier.fillMaxWidth() else Modifier,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val buttonModifier = if (stackControls) Modifier.weight(1f) else Modifier
                    CartQuantityButton(
                        icon = R.drawable.ic_quantity_decrease,
                        labelResourceId = R.string.cart_decrease,
                        enabled = !mutating && line.previousQuantity != null,
                        modifier = buttonModifier.testTag(CartTestTags.decrease(line.productId)),
                        onClick = { actions.onDecrease(line) }
                    )
                    if (!stackControls) CartQuantityLabel(line)
                    CartQuantityButton(
                        icon = R.drawable.ic_quantity_increase,
                        labelResourceId = R.string.cart_increase,
                        enabled = !mutating && line.nextQuantity != null,
                        modifier = buttonModifier.testTag(CartTestTags.increase(line.productId)),
                        onClick = { actions.onIncrease(line) }
                    )
                }
            }
        }
        TextButton(
            onClick = { actions.onRemove(line.id) },
            enabled = !mutating && line.canRemove,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.testTag(CartTestTags.remove(line.productId))
        ) {
            Text(stringResource(R.string.cart_remove))
        }
    }
}

@Composable
private fun CartQuantityLabel(line: CartLine) {
    Text(
        stringResource(R.string.cart_quantity, line.quantity),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun CartQuantityButton(
    @DrawableRes icon: Int,
    @StringRes labelResourceId: Int,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        Icon(painterResource(icon), contentDescription = stringResource(labelResourceId))
    }
}

internal fun shouldStackCartQuantityControls(fontScale: Float): Boolean =
    fontScale >= STACK_QUANTITY_CONTROLS_FONT_SCALE

private const val STACK_QUANTITY_CONTROLS_FONT_SCALE = 1.5f
