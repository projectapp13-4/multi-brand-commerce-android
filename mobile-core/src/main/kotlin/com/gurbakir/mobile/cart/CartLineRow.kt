@file:Suppress("FunctionNaming")

package com.gurbakir.mobile.cart

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
internal fun CartLineRow(line: CartLine, mutating: Boolean, actions: CartActions) {
    val spacing = LocalBrandSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().testTag(CartTestTags.line(line.productId)),
        verticalArrangement = Arrangement.spacedBy(spacing.normalDp.dp)
    ) {
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.collection_open_product, line.productTitle),
                onClick = { actions.onOpenProduct(line.productId) }
            ),
            horizontalArrangement = Arrangement.spacedBy(spacing.generousDp.dp)
        ) {
            CartLineImage(line)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.compactDp.dp)) {
                Text(line.productTitle, style = MaterialTheme.typography.titleMedium)
                if (line.variantTitle.isNotBlank() && line.variantTitle != "Default Title") {
                    Text(
                        line.variantTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(line.totalPrice.localizedText(), style = MaterialTheme.typography.titleSmall)
                if (line.quantity > 1) {
                    Text(
                        stringResource(R.string.cart_unit_price, line.unitPrice.localizedText()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CartLineAvailability(line)
            }
        }
        CartQuantityAndRemove(line, mutating, actions)
    }
}

@Composable
private fun CartLineImage(line: CartLine) {
    val width = if (useCompactCartThumbnail(LocalDensity.current.fontScale)) 72.dp else 94.dp
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.size(
            width,
            width * CART_IMAGE_HEIGHT_RATIO
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (line.image == null) {
                Icon(painterResource(R.drawable.ic_account_cart), null, tint = MaterialTheme.colorScheme.outline)
            } else {
                AsyncImage(
                    model = line.image.uri.toASCIIString(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun CartLineAvailability(line: CartLine) {
    if (!line.availableForSale) {
        Text(stringResource(R.string.cart_line_unavailable), color = MaterialTheme.colorScheme.error)
    } else if (line.currentlyNotInStock) {
        Text(stringResource(R.string.cart_line_backorder), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun CartQuantityAndRemove(line: CartLine, mutating: Boolean, actions: CartActions) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val quantity = stringResource(R.string.cart_quantity, line.quantity)
        Row(
            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuantityButton(
                R.drawable.ic_quantity_minus,
                stringResource(R.string.cart_decrease),
                !mutating && line.previousQuantity != null,
                CartTestTags.decrease(line.productId)
            ) {
                actions.onDecrease(line)
            }
            Text(
                line.quantity.toString(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 4.dp).clearAndSetSemantics {
                    contentDescription = quantity
                    liveRegion = LiveRegionMode.Polite
                }
            )
            QuantityButton(
                R.drawable.ic_quantity_plus,
                stringResource(R.string.cart_increase),
                !mutating && line.nextQuantity != null,
                CartTestTags.increase(line.productId)
            ) {
                actions.onIncrease(line)
            }
        }
        TextButton(
            onClick = { actions.onRemove(line.id) },
            enabled = !mutating && line.canRemove,
            modifier = Modifier.heightIn(min = 48.dp).testTag(CartTestTags.remove(line.productId))
        ) {
            Text(stringResource(R.string.cart_remove))
        }
    }
}

@Composable
private fun QuantityButton(@DrawableRes icon: Int, label: String, enabled: Boolean, tag: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.widthIn(min = 52.dp).testTag(tag)) {
        Icon(painterResource(icon), label, modifier = Modifier.size(18.dp))
    }
}

internal fun useCompactCartThumbnail(fontScale: Float): Boolean = fontScale >= COMPACT_THUMBNAIL_FONT_SCALE

private const val COMPACT_THUMBNAIL_FONT_SCALE = 1.5f

private const val CART_IMAGE_HEIGHT_RATIO = 1.15f
